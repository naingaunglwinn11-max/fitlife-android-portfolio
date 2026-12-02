package com.fitlife.fitlife

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private val loopingAnimators = mutableListOf<ObjectAnimator>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val contentContainer = findViewById<View>(R.id.contentContainer)
        val brandRow = findViewById<View>(R.id.brandRow)
        val txtBrand = findViewById<TextView>(R.id.txtBrand)
        val title = findViewById<TextView>(R.id.titleText)
        val subtitle = findViewById<TextView>(R.id.subtitleText)
        val previewPanel = findViewById<View>(R.id.previewPanel)
        val backgroundBrand = findViewById<View>(R.id.imgBackgroundBrand)
        val btnGetStarted = findViewById<TextView>(R.id.btnGetStarted)
        val txtSignInLink = findViewById<TextView>(R.id.txtSignInLink)

        txtSignInLink.text = getString(R.string.sign_in)

        listOf(previewPanel, brandRow).forEach { adminEntryView ->
            adminEntryView.setOnLongClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                openScreen(Intent(this, AdminActivity::class.java))
                true
            }
        }

        txtSignInLink.setOnClickListener {
            openScreen(Intent(this, SignInActivity::class.java))
        }

        btnGetStarted.setOnClickListener { view ->
            view.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(80)
                .withEndAction {
                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(80)
                        .withEndAction {
                            openScreen(Intent(this, SignUpActivity::class.java))
                        }
                        .start()
                }
                .start()
        }

        animateIntro(backgroundBrand, brandRow, contentContainer, title, subtitle, previewPanel, btnGetStarted, txtSignInLink)
    }

    private fun styleSignInText(textView: TextView) {
        val fullText = getString(R.string.sign_in_text)
        val actionText = getString(R.string.sign_in)
        val actionStart = fullText.indexOf(actionText)
        textView.text = SpannableString(fullText).apply {
            if (actionStart >= 0) {
                val actionEnd = actionStart + actionText.length
                setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(textView.context, R.color.fitlife_primary_pressed)),
                    actionStart,
                    actionEnd,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                setSpan(StyleSpan(Typeface.BOLD), actionStart, actionEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun animateIntro(
        backgroundBrand: View,
        brandRow: View,
        contentContainer: View,
        title: TextView,
        subtitle: TextView,
        previewPanel: View,
        button: View,
        signIn: TextView
    ) {
        backgroundBrand.alpha = 0f
        backgroundBrand.scaleX = 0.94f
        backgroundBrand.scaleY = 0.94f
        backgroundBrand.animate()
            .alpha(0.055f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(900)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                startLoopingMotion(backgroundBrand, previewPanel, button)
            }
            .start()

        brandRow.translationY = -18f
        brandRow.alpha = 0f
        brandRow.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(420)
            .setInterpolator(DecelerateInterpolator())
            .start()

        contentContainer.translationY = 72f
        contentContainer.alpha = 0f
        contentContainer.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(540)
            .setStartDelay(60)
            .setInterpolator(DecelerateInterpolator())
            .start()

        val textViews = listOf(title, subtitle)
        val delays = listOf(150L, 280L)

        textViews.forEachIndexed { index, view ->
            view.translationY = 20f
            view.alpha = 0f
            view.animate()
                .translationY(0f)
                .alpha(1f)
                .setStartDelay(delays[index])
                .setDuration(450)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        previewPanel.translationY = 26f
        previewPanel.alpha = 0f
        previewPanel.scaleX = 0.82f
        previewPanel.scaleY = 0.82f
        previewPanel.animate()
            .translationY(0f)
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(220)
            .setDuration(560)
            .setInterpolator(DecelerateInterpolator())
            .start()

        button.translationY = 28f
        button.alpha = 0f
        button.animate()
            .translationY(0f)
            .alpha(1f)
            .setStartDelay(470)
            .setDuration(420)
            .setInterpolator(DecelerateInterpolator())
            .start()

        signIn.translationY = 16f
        signIn.alpha = 0f
        signIn.animate()
            .translationY(0f)
            .alpha(1f)
            .setStartDelay(560)
            .setDuration(360)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun startLoopingMotion(backgroundBrand: View, previewPanel: View, button: View) {
        if (loopingAnimators.isNotEmpty()) return

        loopingAnimators += ObjectAnimator.ofFloat(backgroundBrand, View.TRANSLATION_Y, -dp(28).toFloat(), -dp(16).toFloat()).apply {
            duration = 3600
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        loopingAnimators += ObjectAnimator.ofFloat(backgroundBrand, View.ROTATION, -1.5f, 1.5f).apply {
            duration = 5200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        loopingAnimators += ObjectAnimator.ofFloat(previewPanel, View.SCALE_X, 1f, 1.035f).apply {
            duration = 2200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        loopingAnimators += ObjectAnimator.ofFloat(previewPanel, View.SCALE_Y, 1f, 1.035f).apply {
            duration = 2200
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        loopingAnimators += ObjectAnimator.ofFloat(button, View.SCALE_X, 1f, 1.012f).apply {
            startDelay = 900
            duration = 1700
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }

        loopingAnimators += ObjectAnimator.ofFloat(button, View.SCALE_Y, 1f, 1.012f).apply {
            startDelay = 900
            duration = 1700
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    override fun onDestroy() {
        loopingAnimators.forEach { it.cancel() }
        loopingAnimators.clear()
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
