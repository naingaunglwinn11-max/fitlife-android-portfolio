package com.fitlife.fitlife

import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView

private const val BANNER_DURATION_SHORT = 2200L
private const val BANNER_DURATION_LONG = 3200L

class InAppBannerHandle internal constructor(
    private val container: FrameLayout,
    private val bannerView: View,
    private val autoDismissRunnable: Runnable,
    private val onDismissed: (() -> Unit)?
) {
    private val handler = Handler(Looper.getMainLooper())
    private var dismissed = false

    internal fun schedule(durationMs: Long) {
        handler.postDelayed(autoDismissRunnable, durationMs)
    }

    fun dismiss() {
        dismiss(immediate = false)
    }

    internal fun dismiss(immediate: Boolean) {
        if (dismissed) return
        dismissed = true
        handler.removeCallbacks(autoDismissRunnable)

        val finishDismiss = {
            if (bannerView.parent === container) {
                container.removeView(bannerView)
            }
            val taggedHandle = container.getTag(R.id.tag_top_banner_handle)
            if (taggedHandle === this) {
                container.setTag(R.id.tag_top_banner_handle, null)
            }
            onDismissed?.invoke()
        }

        if (immediate) {
            finishDismiss()
            return
        }

        bannerView.animate()
            .translationY(-(bannerView.height + container.dp(24)).toFloat())
            .alpha(0f)
            .setDuration(180L)
            .withEndAction { finishDismiss() }
            .start()
    }
}

fun AppCompatActivity.showTopBanner(
    message: String,
    durationMs: Long = BANNER_DURATION_SHORT,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismissed: (() -> Unit)? = null
): InAppBannerHandle {
    val container = findViewById<FrameLayout>(android.R.id.content)
    (container.getTag(R.id.tag_top_banner_handle) as? InAppBannerHandle)?.dismiss(immediate = true)

    val bannerCard = MaterialCardView(this).apply {
        radius = container.dp(20).toFloat()
        cardElevation = container.dp(10).toFloat()
        setCardBackgroundColor(Color.parseColor("#161A22"))
        strokeWidth = container.dp(1)
        strokeColor = Color.parseColor("#2B3142")
        alpha = 0f
    }

    val bannerContent = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(
            container.dp(18),
            container.dp(16),
            container.dp(18),
            container.dp(16)
        )
    }

    val messageView = TextView(this).apply {
        text = message
        setTextColor(Color.WHITE)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        setTypeface(typeface, Typeface.BOLD)
        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    }
    bannerContent.addView(messageView)

    if (!actionLabel.isNullOrBlank() && onAction != null) {
        val actionView = TextView(this).apply {
            text = actionLabel.uppercase()
            setTextColor(Color.parseColor("#A48CFF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(container.dp(14), 0, 0, 0)
        }
        bannerContent.addView(actionView)
        actionView.setOnClickListener {
            onAction.invoke()
            (container.getTag(R.id.tag_top_banner_handle) as? InAppBannerHandle)?.dismiss()
        }
    }

    bannerCard.addView(
        bannerContent,
        ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    )

    val layoutParams = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.TOP
    ).apply {
        val topInset = ViewCompat.getRootWindowInsets(container)
            ?.getInsets(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
        setMargins(container.dp(16), topInset + container.dp(12), container.dp(16), 0)
    }
    container.addView(bannerCard, layoutParams)

    lateinit var handle: InAppBannerHandle
    val dismissRunnable = Runnable { handle.dismiss() }
    handle = InAppBannerHandle(
        container = container,
        bannerView = bannerCard,
        autoDismissRunnable = dismissRunnable,
        onDismissed = onDismissed
    )
    container.setTag(R.id.tag_top_banner_handle, handle)

    bannerCard.post {
        bannerCard.translationY = -(bannerCard.height + container.dp(24)).toFloat()
        bannerCard.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(220L)
            .start()
        handle.schedule(durationMs)
    }

    return handle
}

fun AppCompatActivity.showTopBanner(
    @StringRes messageResId: Int,
    durationMs: Long = BANNER_DURATION_SHORT,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismissed: (() -> Unit)? = null
): InAppBannerHandle {
    return showTopBanner(
        message = getString(messageResId),
        durationMs = durationMs,
        actionLabel = actionLabel,
        onAction = onAction,
        onDismissed = onDismissed
    )
}

private fun View.dp(value: Int): Int {
    return (value * resources.displayMetrics.density).toInt()
}
