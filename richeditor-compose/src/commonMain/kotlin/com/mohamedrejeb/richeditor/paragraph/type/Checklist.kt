package com.mohamedrejeb.richeditor.paragraph.type

import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.model.DefaultListIndent
import com.mohamedrejeb.richeditor.model.RichSpan
import com.mohamedrejeb.richeditor.model.RichTextConfig
import com.mohamedrejeb.richeditor.paragraph.RichParagraph
import kotlin.random.Random

@OptIn(ExperimentalRichTextApi::class)
internal class Checklist private constructor(
    initialIndent: Int = DefaultListIndent,
    startTextWidth: TextUnit = 0.sp,
    initialIsChecked: Boolean = false,
    initialPrefixAlignment: ListPrefixAlignment = ListPrefixAlignment.End,
    internal val id: String = "checklist-${Random.nextLong().toULong().toString(16)}",
) : ParagraphType, ConfigurableStartTextWidth {

    constructor(
        isChecked: Boolean = false,
    ) : this(
        initialIndent = DefaultListIndent,
        initialIsChecked = isChecked,
    )

    constructor(
        config: RichTextConfig,
        isChecked: Boolean = false,
    ) : this(
        initialIndent = config.unorderedListIndent,
        initialIsChecked = isChecked,
        initialPrefixAlignment = config.listPrefixAlignment,
    )

    override var startTextWidth: TextUnit = startTextWidth
        set(value) {
            field = value
            style = getNewParagraphStyle()
        }

    private var indent = initialIndent
        set(value) {
            field = value
            style = getNewParagraphStyle()
        }

    var isChecked: Boolean = initialIsChecked
        set(value) {
            field = value
            startRichSpan = getNewStartRichSpan()
        }

    private var prefixAlignment = initialPrefixAlignment
        set(value) {
            field = value
            style = getNewParagraphStyle()
        }

    private var style: ParagraphStyle = getNewParagraphStyle()

    override fun getStyle(config: RichTextConfig): ParagraphStyle {
        if (config.unorderedListIndent != indent) {
            indent = config.unorderedListIndent
        }
        if (config.listPrefixAlignment != prefixAlignment) {
            prefixAlignment = config.listPrefixAlignment
        }
        return style
    }

    private fun getNewParagraphStyle(): ParagraphStyle {
        val base = indent.toFloat()
        val prefix = startTextWidth.value
        val textIndent =
            if (prefixAlignment == ListPrefixAlignment.End)
                TextIndent(firstLine = (base - prefix).coerceAtLeast(0f).sp, restLine = base.sp)
            else
                TextIndent(firstLine = base.sp, restLine = (base + prefix).sp)
        return ParagraphStyle(textIndent = textIndent)
    }

    @OptIn(ExperimentalRichTextApi::class)
    override var startRichSpan: RichSpan = getNewStartRichSpan()

    @OptIn(ExperimentalRichTextApi::class)
    private fun getNewStartRichSpan(textRange: TextRange = TextRange(0)): RichSpan {
        val text = if (isChecked) "☑ " else "☐ "
        return RichSpan(
            paragraph = RichParagraph(type = this),
            text = text,
            textRange = TextRange(textRange.min, textRange.min + text.length),
        )
    }

    override fun getNextParagraphType(): ParagraphType =
        Checklist(
            initialIndent = indent,
            startTextWidth = startTextWidth,
            initialIsChecked = false,
            initialPrefixAlignment = prefixAlignment,
            // intentionally no id — each new paragraph gets a fresh stable identity
        )

    override fun copy(): ParagraphType =
        Checklist(
            id = id,
            initialIndent = indent,
            startTextWidth = startTextWidth,
            initialIsChecked = isChecked,
            initialPrefixAlignment = prefixAlignment,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Checklist) return false
        if (isChecked != other.isChecked) return false
        if (indent != other.indent) return false
        if (startTextWidth != other.startTextWidth) return false
        if (prefixAlignment != other.prefixAlignment) return false
        return true
    }

    override fun hashCode(): Int {
        var result = isChecked.hashCode()
        result = 31 * result + indent
        result = 31 * result + startTextWidth.hashCode()
        result = 31 * result + prefixAlignment.hashCode()
        return result
    }
}
