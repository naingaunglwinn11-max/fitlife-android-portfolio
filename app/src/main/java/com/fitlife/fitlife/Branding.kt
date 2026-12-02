package com.fitlife.fitlife

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.widget.TextView

private const val BRAND_FIT = "Fit"
private const val BRAND_LIFE = "Life"

fun TextView.setBrandWordmark() {
    val fitColor = 0xFF161A22.toInt()
    val lifeColor = 0xFF6F49F6.toInt()
    text = SpannableStringBuilder().apply {
        append(BRAND_FIT)
        setSpan(ForegroundColorSpan(fitColor), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        val lifeStart = length
        append(BRAND_LIFE)
        setSpan(ForegroundColorSpan(lifeColor), lifeStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), lifeStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    letterSpacing = -0.01f
    includeFontPadding = false
}

fun TextView.setBrandedSectionTitle(section: String) {
    val fitColor = 0xFF161A22.toInt()
    val lifeColor = 0xFF6F49F6.toInt()
    val sectionColor = 0xFF6E6675.toInt()
    text = SpannableStringBuilder().apply {
        append(BRAND_FIT)
        setSpan(ForegroundColorSpan(fitColor), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        val lifeStart = length
        append(BRAND_LIFE)
        setSpan(ForegroundColorSpan(lifeColor), lifeStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), lifeStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        val sectionStart = length
        append("  ")
        append(section)
        setSpan(ForegroundColorSpan(sectionColor), sectionStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(RelativeSizeSpan(0.72f), sectionStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        setSpan(StyleSpan(Typeface.BOLD), sectionStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
    letterSpacing = -0.01f
    includeFontPadding = false
}
