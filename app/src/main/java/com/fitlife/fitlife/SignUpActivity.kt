package com.fitlife.fitlife

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.util.Patterns
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class SignUpActivity : AppCompatActivity() {

    private lateinit var layoutName: TextInputLayout
    private lateinit var layoutEmail: TextInputLayout
    private lateinit var layoutPassword: TextInputLayout
    private lateinit var layoutConfirmPassword: TextInputLayout

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText

    private lateinit var btnSignUp: MaterialButton
    private lateinit var btnBack: ImageView
    private lateinit var txtSignIn: TextView
    private lateinit var cbTerms: CheckBox
    private lateinit var txtTerms: TextView
    private lateinit var txtBrand: TextView
    private lateinit var signUpHero: View
    private lateinit var signUpPanel: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        layoutName = findViewById(R.id.layoutName)
        layoutEmail = findViewById(R.id.layoutEmail)
        layoutPassword = findViewById(R.id.layoutPassword)
        layoutConfirmPassword = findViewById(R.id.layoutConfirmPassword)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        btnSignUp = findViewById(R.id.btnSignUp)
        btnBack = findViewById(R.id.btnBack)
        txtSignIn = findViewById(R.id.txtSignIn)
        cbTerms = findViewById(R.id.cbTerms)
        txtTerms = findViewById(R.id.txtTerms)
        txtBrand = findViewById(R.id.txtBrand)
        signUpHero = findViewById(R.id.signUpHero)
        signUpPanel = findViewById(R.id.signUpPanel)

        styleTermsText(isError = false)
        styleSignInText()
        animateIntro()
        markScreenShareAsAllowed()

        cbTerms.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                styleTermsText(isError = false)
                setCheckboxError(false)
            }
        }

        btnBack.setOnClickListener {
            closeScreen()
        }

        txtSignIn.setOnClickListener {
            openScreen(Intent(this, SignInActivity::class.java))
        }

        btnSignUp.setOnClickListener {
            validateAndProceed()
        }
    }

    private fun markScreenShareAsAllowed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            findViewById<View>(android.R.id.content).contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etName.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etEmail.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            etConfirmPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutName.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutEmail.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
            layoutConfirmPassword.contentSensitivity = View.CONTENT_SENSITIVITY_NOT_SENSITIVE
        }
    }

    private fun styleTermsText(isError: Boolean) {
        val fullText = getString(R.string.terms_text)
        val clickablePart = getString(R.string.terms_clickable)
        val start = fullText.indexOf(clickablePart)
        val end = start + clickablePart.length

        val spannable = SpannableString(fullText)

        if (isError) {
            spannable.setSpan(
                ForegroundColorSpan(Color.RED),
                0,
                fullText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        } else {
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

                spannable.setSpan(object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        showTopBanner(getString(R.string.open_terms_message))
                    }
                }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }

        txtTerms.text = spannable
        txtTerms.movementMethod = LinkMovementMethod.getInstance()
        txtTerms.highlightColor = Color.TRANSPARENT
    }

    private fun styleSignInText() {
        val fullText = getString(R.string.already_have_account_sign_in)
        val clickablePart = "Sign In"
        val start = fullText.indexOf(clickablePart)
        val end = start + clickablePart.length

        val spannable = SpannableString(fullText)

        if (start >= 0) {
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#4A4A4A")),
                0,
                start,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#6F49F6")),
                start,
                end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        } else {
            spannable.setSpan(
                ForegroundColorSpan(Color.parseColor("#4A4A4A")),
                0,
                fullText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        txtSignIn.text = spannable
    }

    private fun animateIntro() {
        signUpHero.translationY = -28f
        signUpHero.alpha = 0f
        signUpHero.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(520)
            .setInterpolator(DecelerateInterpolator())
            .start()

        signUpPanel.translationY = 58f
        signUpPanel.alpha = 0f
        signUpPanel.animate()
            .translationY(0f)
            .alpha(1f)
            .setStartDelay(120)
            .setDuration(560)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun setCheckboxError(isError: Boolean) {
        val color = if (isError) Color.RED else Color.parseColor("#6F49F6")
        cbTerms.buttonTintList = ColorStateList.valueOf(color)
    }

    private fun shakeView(view: View) {
        view.animate()
            .translationX(20f)
            .setDuration(50)
            .withEndAction {
                view.animate()
                    .translationX(-20f)
                    .setDuration(50)
                    .withEndAction {
                        view.animate()
                            .translationX(10f)
                            .setDuration(50)
                            .withEndAction {
                                view.animate()
                                    .translationX(0f)
                                    .setDuration(50)
                                    .start()
                            }
                            .start()
                    }
                    .start()
            }
            .start()
    }

    private fun validateAndProceed() {
        val name = etName.text?.toString()?.trim().orEmpty()
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString().orEmpty()
        val confirmPassword = etConfirmPassword.text?.toString().orEmpty()

        clearErrors()

        if (name.isEmpty()) {
            layoutName.error = getString(R.string.error_enter_name)
            etName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            layoutEmail.error = getString(R.string.error_enter_email)
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.error = getString(R.string.error_invalid_email)
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            layoutPassword.error = getString(R.string.error_enter_password)
            etPassword.requestFocus()
            return
        }

        if (!isValidPassword(password)) {
            layoutPassword.error = getString(R.string.error_invalid_password)
            etPassword.requestFocus()
            return
        }

        if (confirmPassword.isEmpty()) {
            layoutConfirmPassword.error = getString(R.string.error_confirm_password)
            etConfirmPassword.requestFocus()
            return
        }

        if (password != confirmPassword) {
            layoutConfirmPassword.error = getString(R.string.error_password_not_match)
            etConfirmPassword.requestFocus()
            return
        }

        if (!cbTerms.isChecked) {
            styleTermsText(isError = true)
            setCheckboxError(true)
            shakeView(txtTerms)
            return
        }

        val intent = Intent(this, UserInfoActivity::class.java).apply {
            putExtra("signup_name", name)
            putExtra("signup_email", email)
            putExtra("signup_password", password)
        }
        openScreen(intent)
    }

    private fun clearErrors() {
        layoutName.error = null
        layoutEmail.error = null
        layoutPassword.error = null
        layoutConfirmPassword.error = null
    }

    private fun isValidPassword(password: String): Boolean {
        val passwordRegex =
            Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&^#()_+\\-={}\\[\\]:;\"'<>,./]).{8,}$")
        return passwordRegex.matches(password)
    }
}
