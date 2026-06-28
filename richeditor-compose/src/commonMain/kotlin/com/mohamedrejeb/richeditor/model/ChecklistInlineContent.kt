package com.mohamedrejeb.richeditor.model

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.mohamedrejeb.richeditor.paragraph.type.Checklist
import androidx.compose.material3.Checkbox

internal fun createChecklistInlineContent(
    type: Checklist,
    richTextState: RichTextState,
): InlineTextContent {
    val isChecked = type.isChecked
    val id = type.id
    return InlineTextContent(
        placeholder = Placeholder(
            width = 1.em,
            height = 1.em,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
        ),
        children = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { richTextState.toggleChecklistById(id) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        },
    )
}
