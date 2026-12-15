package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colintheshots.twain.MarkdownText
import de.lukasneugebauer.nextcloudcookbook.R
import de.lukasneugebauer.nextcloudcookbook.core.presentation.ui.theme.NextcloudCookbookTheme
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Instruction
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Tool

@Composable
internal fun Tools(tools: List<Tool>) {
    SectionTitle(text = stringResource(R.string.recipe_tools))
    Column(
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(bottom = dimensionResource(id = R.dimen.padding_l)),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tools.forEach { tool ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier =
                        Modifier
                            .padding(top = 9.dp, end = 12.dp)
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                )
                with(LocalDensity.current) {
                    MarkdownText(
                        markdown = tool.value,
                        modifier = Modifier.weight(1f),
                        fontSize = LocalTextStyle.current.fontSize * this.fontScale,
                        style = LocalTextStyle.current.copy(color = LocalContentColor.current),
                    )
                }
            }
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier =
            Modifier
                .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                .padding(bottom = dimensionResource(id = R.dimen.padding_m))
                .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
internal fun Instructions(
    instructions: List<Instruction>,
    onCookingModeClick: (() -> Unit)? = null,
    onTimerClick: ((minutes: Int) -> Unit)? = null,
) {
    // Touching a number marks the step as done (and touching it again un-marks it).
    val enabledStates = remember(instructions) { instructions.map { mutableStateOf(false) } }
    SectionTitle(text = stringResource(R.string.recipe_instructions))
    if (onCookingModeClick != null) {
        Button(
            onClick = onCookingModeClick,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(id = R.dimen.padding_m))
                    .padding(bottom = dimensionResource(id = R.dimen.padding_m))
                    .heightIn(min = 52.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize),
            )
            Text(
                text = stringResource(id = R.string.recipe_cooking_mode),
                modifier = Modifier.padding(start = ButtonDefaults.IconSpacing),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
    val stepWord = stringResource(R.string.recipe_form_step)
    // The round number grows with the phone's text size, so big numbers are never cut.
    val badgeSize = 30.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    instructions.forEachIndexed { index, instruction ->
        val done = enabledStates[index].value
        val stepLabel = "$stepWord ${index + 1}"
        Row(
            modifier =
                Modifier
                    .padding(
                        start = dimensionResource(id = R.dimen.padding_s),
                        end = dimensionResource(id = R.dimen.padding_m),
                        bottom = dimensionResource(id = R.dimen.padding_m),
                    ),
        ) {
            Box(
                modifier =
                    Modifier
                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        .toggleable(
                            value = done,
                            role = Role.Checkbox,
                            onValueChange = { enabledStates[index].value = it },
                        ).semantics { contentDescription = stepLabel },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(badgeSize)
                            .background(
                                color =
                                    if (done) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                shape = CircleShape,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${index + 1}",
                        color =
                            if (done) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        // The reading voice already says "Step n": the number itself is not read twice.
                        modifier = Modifier.clearAndSetSemantics {},
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Column(
                modifier =
                    Modifier
                        .padding(start = 4.dp, top = 12.dp)
                        .fillMaxWidth(),
            ) {
                StepText(text = instruction.value, done = done)
                if (onTimerClick != null) {
                    StepTimerButtons(
                        stepText = instruction.value,
                        onTimerClick = onTimerClick,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepText(
    text: String,
    done: Boolean,
) {
    with(LocalDensity.current) {
        MarkdownText(
            markdown = text,
            modifier = Modifier.fillMaxWidth(),
            fontSize = LocalTextStyle.current.fontSize * this.fontScale,
            style =
                LocalTextStyle.current.copy(
                    color =
                        if (done) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            LocalContentColor.current
                        },
                ),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun InstructionsPreview() {
    val loremIpsum =
        """Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam
                |nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam
                |voluptua. At vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd
                |gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet. Lorem ipsum
                |dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt
                |ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos et accusam
                |et justo duo dolores et ea rebum. Stet clita kasd gubergren, no sea takimata
                |sanctus est Lorem ipsum dolor sit amet.
        """.trimMargin()
    val loremIpsumList = loremIpsum.split(" ")
    val instructions =
        List(5) {
            val stringArray = loremIpsumList.take((it + 1) * (it + 1))
            Instruction(id = it, value = stringArray.joinToString(" "))
        }
    NextcloudCookbookTheme {
        Column {
            Instructions(instructions = instructions)
        }
    }
}
