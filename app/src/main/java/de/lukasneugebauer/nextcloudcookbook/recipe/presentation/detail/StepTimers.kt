package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.Resources
import android.provider.AlarmClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.recipe.util.findStepTimers
import kotlinx.coroutines.launch
import timber.log.Timber

/** One button per duration written in the step: "Timer 20 min". */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StepTimerButtons(
    stepText: String,
    onTimerClick: (minutes: Int) -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
) {
    val timers = remember(stepText) { findStepTimers(stepText) }
    if (timers.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        timers.forEach { minutes ->
            AssistChip(
                onClick = { onTimerClick(minutes) },
                label = { Text(text = stringResource(id = R.string.recipe_timer, durationLabel(minutes))) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize),
                    )
                },
                colors =
                    if (highlighted) {
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            leadingIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else {
                        AssistChipDefaults.assistChipColors(
                            labelColor = MaterialTheme.colorScheme.primary,
                            leadingIconContentColor = MaterialTheme.colorScheme.primary,
                        )
                    },
                border = if (highlighted) null else AssistChipDefaults.assistChipBorder(enabled = true),
            )
        }
    }
}

/** "20 min", "1 h" or "1 h 15". */
@Composable
internal fun durationLabel(minutes: Int): String = durationLabel(LocalResources.current, minutes)

private fun durationLabel(
    resources: Resources,
    minutes: Int,
): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> resources.getString(R.string.recipe_duration, rest)
        rest == 0 -> resources.getString(R.string.duration_hours, hours)
        else -> resources.getString(R.string.duration_hours_minutes, hours, rest)
    }
}

/**
 * Starts a timer in the phone's Clock app, without leaving the recipe, and says so in a message.
 * The timer rings even if Sudo Sandwich is closed.
 */
@Composable
internal fun rememberTimerStarter(
    snackbarHostState: SnackbarHostState,
    recipeName: String,
): (minutes: Int) -> Unit {
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    return { minutes ->
        val intent =
            Intent(AlarmClock.ACTION_SET_TIMER)
                .putExtra(AlarmClock.EXTRA_LENGTH, minutes * 60)
                .putExtra(AlarmClock.EXTRA_MESSAGE, recipeName)
                .putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        val message =
            try {
                context.startActivity(intent)
                resources.getString(R.string.recipe_timer_started, durationLabel(resources, minutes))
            } catch (e: ActivityNotFoundException) {
                Timber.w(e, "No clock app for timers")
                resources.getString(R.string.recipe_timer_no_clock)
            } catch (e: SecurityException) {
                Timber.w(e, "Timer refused")
                resources.getString(R.string.recipe_timer_no_clock)
            }
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }
}
