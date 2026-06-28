package com.mohamedrejeb.richeditor.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.paragraph.type.Checklist
import kotlin.math.absoluteValue

@OptIn(ExperimentalRichTextApi::class)
@Composable
internal fun ChecklistCheckboxOverlay(
    state: RichTextState,
    topPaddingPx: Float,
    startPaddingPx: Float,
) {
    val density = LocalDensity.current
    val textLayout = state.textLayoutResult ?: return
    val textLength = textLayout.layoutInput.text.length

    state.richParagraphList.forEach { paragraph ->
        val type = paragraph.type as? Checklist ?: return@forEach
        val startRange = type.startRichSpan.textRange
        if (startRange.min >= textLength) return@forEach

        val line = textLayout.getLineForOffset(startRange.min)
        val topPx = textLayout.getLineTop(line)
        val bottomPx = textLayout.getLineBottom(line)
        val leftPx = textLayout.getHorizontalPosition(startRange.min, usePrimaryDirection = true)
        // Use the end of the full placeholder span (both the marker and its trailing space)
        // so the box covers the entire reserved area rather than just the marker glyph.
        val rightPx = textLayout.getHorizontalPosition(
            startRange.max.coerceAtMost(textLength),
            usePrimaryDirection = true,
        )

        key(type.id) {
            with(density) {
                Box(
                    modifier = Modifier
                        .absoluteOffset(
                            x = (leftPx + startPaddingPx).toDp(),
                            y = (topPx + topPaddingPx).toDp(),
                        )
                        .size(
                            width = (rightPx - leftPx).absoluteValue.toDp(),
                            height = (bottomPx - topPx).toDp(),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Do not apply fillMaxSize here: it collapses the Checkbox when the
                    // parent size constraint is smaller than the Checkbox's internal
                    // minimum interactive size, making the indicator invisible.
                    Checkbox(
                        checked = type.isChecked,
                        onCheckedChange = { state.toggleChecklistById(type.id) },
                    )
                }
            }
        }
    }
}
