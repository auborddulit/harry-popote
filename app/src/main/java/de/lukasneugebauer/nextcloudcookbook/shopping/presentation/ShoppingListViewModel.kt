package de.lukasneugebauer.nextcloudcookbook.shopping.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import de.lukasneugebauer.nextcloudcookbook.shopping.data.NextcloudTasksClient
import de.lukasneugebauer.nextcloudcookbook.shopping.data.ShoppingListStore
import de.lukasneugebauer.nextcloudcookbook.shopping.data.TaskList
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingItem
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingListBuilder
import de.lukasneugebauer.nextcloudcookbook.shopping.domain.ShoppingRecipe
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

data class ShoppingListUiState(
    val recipes: List<ShoppingRecipe> = emptyList(),
    val toBuy: List<ShoppingItem> = emptyList(),
    val inBasket: List<ShoppingItem> = emptyList(),
) {
    val isEmpty: Boolean get() = recipes.isEmpty()
}

/** The window "In which list of tasks?" shown before sending to Nextcloud Tasks. */
sealed interface SendDialogState {
    object Hidden : SendDialogState

    object Loading : SendDialogState

    data class Choosing(
        val lists: List<TaskList>,
    ) : SendDialogState

    object Sending : SendDialogState

    object Failed : SendDialogState
}

sealed interface ShoppingListEvent {
    data class Sent(
        val count: Int,
        val listName: String,
        val webAppUrl: String,
    ) : ShoppingListEvent

    object SendFailed : ShoppingListEvent
}

@HiltViewModel
class ShoppingListViewModel
    @Inject
    constructor(
        private val store: ShoppingListStore,
        private val tasksClient: NextcloudTasksClient,
    ) : ViewModel() {
        val uiState: StateFlow<ShoppingListUiState> =
            store.contentFlow
                .map { content ->
                    val items = ShoppingListBuilder(Locale.getDefault()).build(content.recipes)
                    val (inBasket, toBuy) = items.partition { content.checkedKeys.contains(it.key) }
                    ShoppingListUiState(recipes = content.recipes, toBuy = toBuy, inBasket = inBasket)
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), ShoppingListUiState())

        private val _sendDialog = MutableStateFlow<SendDialogState>(SendDialogState.Hidden)
        val sendDialog: StateFlow<SendDialogState> = _sendDialog.asStateFlow()

        private val _events = Channel<ShoppingListEvent>(Channel.BUFFERED)
        val events: Flow<ShoppingListEvent> = _events.receiveAsFlow()

        fun setChecked(
            item: ShoppingItem,
            checked: Boolean,
        ) = store.setChecked(item.key, checked)

        fun setYield(
            recipeId: String,
            chosenYield: Int,
        ) = store.setYield(recipeId, chosenYield)

        fun removeRecipe(recipeId: String) = store.removeRecipe(recipeId)

        fun clear() = store.clear()

        /** Opens the window and asks Nextcloud for the lists of tasks. */
        fun openSendDialog() {
            _sendDialog.value = SendDialogState.Loading
            viewModelScope.launch {
                _sendDialog.value =
                    try {
                        SendDialogState.Choosing(tasksClient.getTaskLists())
                    } catch (e: Exception) {
                        Timber.e(e)
                        SendDialogState.Failed
                    }
            }
        }

        fun closeSendDialog() {
            _sendDialog.value = SendDialogState.Hidden
        }

        /**
         * Sends the lines to [list], or to a new list called [newListName] when [list] is null.
         * The lines in the basket are left out when [withoutBasket] is true.
         */
        fun send(
            list: TaskList?,
            newListName: String,
            withoutBasket: Boolean,
        ) {
            val state = uiState.value
            val items = if (withoutBasket) state.toBuy else state.toBuy + state.inBasket
            if (items.isEmpty()) return
            _sendDialog.value = SendDialogState.Sending
            viewModelScope.launch {
                val event =
                    try {
                        val target = list ?: tasksClient.createTaskList(newListName)
                        tasksClient.addTasks(target, items)
                        ShoppingListEvent.Sent(
                            count = items.size,
                            listName = target.name,
                            webAppUrl = tasksClient.webAppUrl(),
                        )
                    } catch (e: Exception) {
                        Timber.e(e)
                        ShoppingListEvent.SendFailed
                    }
                _sendDialog.value = SendDialogState.Hidden
                _events.send(event)
            }
        }

        private companion object {
            const val STOP_TIMEOUT = 5_000L
        }
    }
