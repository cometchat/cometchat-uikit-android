package com.cometchat.uikit.kotlin.presentation.shared.messagebubble.aiassistantbubble

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.style.ReplacementSpan
import androidx.annotation.ColorInt
import androidx.annotation.Dimension

/**
 * Custom inline code span that renders inline `code` with a rounded
 * background rectangle, always left to right, matching the Java reference implementation.
 */
public class CustomInlineCodeSpan(
    @Dimension private val textSize: Int,
    @ColorInt private val bgColor: Int,
    @ColorInt private val textColor: Int,
    private val cornerRadius: Float
) : ReplacementSpan() {

    private val marginLeft = 10f
    private val marginRight = 10f
    private val paddingHorizontal = 2f

    override fun getSize(
        paint: Paint,
        text: CharSequence,
        start: Int,
        end: Int,
        fm: Paint.FontMetricsInt?
    ): Int {
        val textWidth = paint.measureText(text, start, end)
        return Math.round(marginLeft + marginRight + textWidth + paddingHorizontal * 2)
    }

    override fun draw(
        canvas: Canvas,
        text: CharSequence,
        start: Int,
        end: Int,
        x: Float,
        top: Int,
        y: Int,
        bottom: Int,
        paint: Paint
    ) {
        val textWidth = paint.measureText(text, start, end)
        val fontMetrics = paint.fontMetrics

        val rectTop = y + fontMetrics.ascent - 2
        val rectBottom = y + fontMetrics.descent + 2
        val rectLeft = x + marginLeft
        val rectRight = rectLeft + textWidth + paddingHorizontal * 2

        // Draw background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            alpha = 40
        }
        canvas.drawRoundRect(
            RectF(rectLeft, rectTop, rectRight, rectBottom),
            cornerRadius, cornerRadius, bgPaint
        )

        // Draw text
        paint.color = textColor
        paint.textSize = textSize.toFloat()
        // Code always reads left to right, even when it starts with an Arabic string. The span is
        // one replacement object to the paragraph's bidi pass, so it is already isolated from the
        // sentence around it. A leading LRM (zero width) makes its own text an LTR paragraph,
        // while Arabic words inside it still read right to left.
        val code = LEFT_TO_RIGHT_MARK + text.subSequence(start, end)
        canvas.drawText(code, 0, code.length, rectLeft + paddingHorizontal, y.toFloat(), paint)
    }
}

private const val LEFT_TO_RIGHT_MARK = "\u200E"
