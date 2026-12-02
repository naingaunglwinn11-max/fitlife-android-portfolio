package com.fitlife.fitlife

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.Patterns
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class SignInActivity : AppCompatActivity() {

    private lateinit var btnClose: ImageView
    private lateinit var txtBrand: TextView
    private lateinit var layoutEmail: TextInputLayout
    private lateinit var layoutPassword: TextInputLayout
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnSignIn: MaterialButton
    private lateinit var txtForgotPassword: TextView
    private lateinit var txtSignUp: TextView
    private lateinit var signInHero: View
    private lateinit var signInPanel: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        if (LocalAccountRepository.isSignedIn()) {
            openScreen(Intent(this, HomeActivity::class.java), finishCurrent = true)
            return
        }

        btnClose = findViewById(R.id.btnClose)
        txtBrand = findViewById(R.id.txtBrand)
        signInHero = findViewById(R.id.signInHero)
        signInPanel = findViewById(R.id.signInPanel)
        layoutEmail = findViewById(R.id.layoutEmail)
        layoutPassword = findViewById(R.id.layoutPassword)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnSignIn = findViewById(R.id.btnSignIn)
        txtForgotPassword = findViewById(R.id.txtForgotPassword)
        txtSignUp = findViewById(R.id.txtSignUp)

        styleSignUpText()
        animateIntro()
        markScreenShareAsAllowed()

        btnClose.setOnClickListener {
            closeScreen()
        }

        btnSignIn.setOnClickListener {
            validateAndSignIn()
        }

        txtForgotPassword.setOnClickListener {
            val email = etEmail.text?.toString()?.trim().orEmpty()

            if (email.isEmpty()) {
                layoutEmail.error = getString(R.string.error_enter_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                layoutEmail.error = getString(R.string.error_invalid_email)
                etEmail.requestFocus()
                return@setOnClickListener
            }

            // Demo only.
            showTopBanner(getString(R.string.reset_password_demo))
        }

        txtSignUp.setOnClickListener {
            openScreen(Intent(this, SignUpActivity::class.java))
        }

        etEmail.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                layoutEmail.error = null
            }
        }

        etPassword.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                layoutPassword.error = null
            }
        }
    }

    private fun markScreenShareAsAllowed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            findViewById<View>(android.R.id.content).contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etEmail.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutEmail.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
        }
    }

    private fun styleSignUpText() {
        val fullText = getString(R.string.new_here_sign_up)
        val clickablePart = "Sign Up"
        val start = fullText.indexOf(clickablePart)
        val end = start + clickablePart.length

        val spannable = SpannableString(fullText)

        spannable.setSpan(
            ForegroundColorSpan(Color.parseColor("#4A4A4A")),
            0,
            fullText.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        if (start >= 0) {
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#6F49F6")),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        txtSignUp.text = spannable
    }

    private fun animateIntro() {
        signInHero.translationY = -28f
        signInHero.alpha = 0f
        signInHero.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(520)
            .setInterpolator(DecelerateInterpolator())
            .start()

        signInPanel.translationY = 58f
        signInPanel.alpha = 0f
        signInPanel.animate()
            .translationY(0f)
            .alpha(1f)
            .setStartDelay(120)
            .setDuration(560)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun validateAndSignIn() {
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString()?.trim().orEmpty()

        layoutEmail.error = null
        layoutPassword.error = null

        if (TextUtils.isEmpty(email)) {
            layoutEmail.error = getString(R.string.error_enter_email)
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.error = getString(R.string.error_invalid_email)
            etEmail.requestFocus()
            return
        }

        if (TextUtils.isEmpty(password)) {
            layoutPassword.error = getString(R.string.error_enter_password)
            etPassword.requestFocus()
            return
        }

        if (password.length < 6) {
            layoutPassword.error = getString(R.string.error_short_password)
            etPassword.requestFocus()
            return
        }

        signInLocally(email, password)
    }

    private fun signInLocally(email: String, password: String) {
        btnSignIn.isEnabled = false
        btnSignIn.text = getString(R.string.signing_in)
        layoutEmail.error = null
        layoutPassword.error = null

        btnSignIn.isEnabled = true
        btnSignIn.text = getString(R.string.sign_in)

        if (LocalAccountRepository.signIn(email, password)) {
            showTopBanner(getString(R.string.sign_in_success))
            openScreenAndClearHistory(Intent(this, HomeActivity::class.java))
        } else {
            layoutPassword.error = getString(R.string.error_invalid_credentials)
            etPassword.requestFocus()
        }
    }
}
