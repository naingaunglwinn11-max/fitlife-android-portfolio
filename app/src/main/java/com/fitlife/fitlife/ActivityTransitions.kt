package com.fitlife.fitlife

import android.app.Activity
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity

fun Activity.openScreen(intent: Intent, finishCurrent: Boolean = false) {
    startActivity(intent)
    applyOpenTransition()
    if (finishCurrent) {
        finish()
    }
}

fun Activity.openScreenAndClearHistory(intent: Intent) {
    startActivity(intent)
    applyOpenTransition()
    finishAffinity()
}

fun Activity.closeScreen() {
    finish()
    applyCloseTransition()
}

fun AppCompatActivity.redirectToLandingIfSignedOut(): Boolean {
    if (LocalAccountRepository.isSignedIn()) return false
    val intent = Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    openScreen(intent)
    return true
}

private fun Activity.applyOpenTransition() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_OPEN,
            R.anim.page_enter,
            R.anim.page_exit
        )
    } else {
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.page_enter, R.anim.page_exit)
    }
}

private fun Activity.applyCloseTransition() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        overrideActivityTransition(
            Activity.OVERRIDE_TRANSITION_CLOSE,
            R.anim.page_pop_enter,
            R.anim.page_pop_exit
        )
    } else {
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.page_pop_enter, R.anim.page_pop_exit)
    }
}
