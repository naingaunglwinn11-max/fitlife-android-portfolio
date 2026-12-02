package com.fitlife.fitlife

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

fun startLoadingOverlayAnimation(
    icon: View,
    firstBar: View,
    secondBar: View,
    thirdBar: View
): List<ObjectAnimator> {
    val pulse = ObjectAnimator.ofFloat(icon, View.SCALE_X, 1f, 1.08f, 1f).apply {
        duration = 950
        repeatCount = ValueAnimator.INFINITE
        interpolator = AccelerateDecelerateInterpolator()
    }
    val pulseY = ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1f, 1.08f, 1f).apply {
        duration = 950
        repeatCount = ValueAnimator.INFINITE
        interpolator = AccelerateDecelerateInterpolator()
    }
    val shimmerOne = createLoadingBarAnimator(firstBar, 0L)
    val shimmerTwo = createLoadingBarAnimator(secondBar, 140L)
    val shimmerThree = createLoadingBarAnimator(thirdBar, 280L)

    listOf(pulse, pulseY, shimmerOne, shimmerTwo, shimmerThree).forEach { it.start() }
    return listOf(pulse, pulseY, shimmerOne, shimmerTwo, shimmerThree)
}

private fun createLoadingBarAnimator(view: View, delay: Long): ObjectAnimator {
    return ObjectAnimator.ofFloat(view, View.ALPHA, 0.4f, 1f, 0.4f).apply {
        duration = 900
        startDelay = delay
        repeatCount = ValueAnimator.INFINITE
        interpolator = AccelerateDecelerateInterpolator()
    }
}

fun stopLoadingOverlayAnimation(animators: List<ObjectAnimator>) {
    animators.forEach { it.cancel() }
}
