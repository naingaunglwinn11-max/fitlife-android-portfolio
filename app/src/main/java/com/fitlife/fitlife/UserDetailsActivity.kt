package com.fitlife.fitlife

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UserDetailsActivity : AppCompatActivity() {

    private lateinit var etGender: TextInputEditText
    private lateinit var etBirthday: TextInputEditText
    private lateinit var btnNext: MaterialButton
    private lateinit var btnBack: ImageView

    private lateinit var layoutGender: TextInputLayout
    private lateinit var layoutBirthday: TextInputLayout

    private lateinit var bottomPicker: LinearLayout
    private lateinit var dayPicker: NumberPicker
    private lateinit var monthPicker: NumberPicker
    private lateinit var yearPicker: NumberPicker
    private lateinit var btnClose: ImageView
    private lateinit var btnDone: TextView
    private lateinit var txtTitle: TextView
    private lateinit var txtPageHeader: TextView

    private var signupName: String = ""
    private var signupEmail: String = ""
    private var signupPassword: String = ""
    private var userHeight: String = ""
    private var userWeight: String = ""

    private var selectedGender = "Male"
    private var hasSelectedGender = false
    private var hasSelectedBirthday = false
    private val selectedDate: Calendar = Calendar.getInstance().apply {
        set(1996, Calendar.MARCH, 29)
    }

    private val monthNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_details)

        signupName = intent.getStringExtra("signup_name").orEmpty()
        signupEmail = intent.getStringExtra("signup_email").orEmpty()
        signupPassword = intent.getStringExtra("signup_password").orEmpty()
        userHeight = intent.getStringExtra("user_height").orEmpty()
        userWeight = intent.getStringExtra("user_weight").orEmpty()

        etGender = findViewById(R.id.etGender)
        etBirthday = findViewById(R.id.etBirthday)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)

        layoutGender = findViewById(R.id.layoutGender)
        layoutBirthday = findViewById(R.id.layoutBirthday)

        bottomPicker = findViewById(R.id.bottomPicker)
        dayPicker = findViewById(R.id.dayPicker)
        monthPicker = findViewById(R.id.monthPicker)
        yearPicker = findViewById(R.id.yearPicker)

        btnClose = findViewById(R.id.btnClose)
        btnDone = findViewById(R.id.btnDone)
        txtTitle = findViewById(R.id.txtTitle)
        txtPageHeader = findViewById(R.id.txtPageHeader)

        txtPageHeader.setBrandWordmark()
        etGender.keyListener = null
        etBirthday.keyListener = null
        etGender.showSoftInputOnFocus = false
        etBirthday.showSoftInputOnFocus = false

        btnBack.setOnClickListener {
            closeScreen()
        }

        etGender.setOnClickListener {
            activateGenderField()
            showGenderMenu(it)
        }

        etBirthday.setOnClickListener {
            activateBirthdayField()
            showBirthdayPicker()
        }

        layoutGender.setEndIconOnClickListener {
            activateGenderField()
            showGenderMenu(it)
        }

        layoutBirthday.setEndIconOnClickListener {
            activateBirthdayField()
            showBirthdayPicker()
        }

        btnClose.setOnClickListener {
            clearFieldFocus()
            hidePicker()
        }

        btnDone.setOnClickListener {
            applyBirthday()
            clearFieldFocus()
            hidePicker()
        }

        btnNext.setOnClickListener { validateAndFinishSignUp() }

        etGender.setText("")
        etBirthday.setText("")
        clearFieldFocus()
        styleAllPickers()
        animateSetupIntro()
    }

    private fun animateSetupIntro() {
        listOf<View>(
            findViewById(R.id.headerLayout),
            findViewById(R.id.topContent),
            btnNext
        ).forEachIndexed { index, view ->
            view.translationY = if (index == 0) -18f else 28f
            view.alpha = 0f
            view.animate()
                .translationY(0f)
                .alpha(1f)
                .setStartDelay(index * 90L)
                .setDuration(420)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun activateGenderField() {
        layoutGender.boxStrokeColor = Color.parseColor("#6F49F6")
        layoutBirthday.boxStrokeColor = Color.parseColor("#CFCFCF")
        etBirthday.clearFocus()
    }

    private fun activateBirthdayField() {
        layoutBirthday.boxStrokeColor = Color.parseColor("#6F49F6")
        layoutGender.boxStrokeColor = Color.parseColor("#CFCFCF")
        etGender.clearFocus()
    }

    private fun clearFieldFocus() {
        etGender.clearFocus()
        etBirthday.clearFocus()
        layoutGender.boxStrokeColor = Color.parseColor("#CFCFCF")
        layoutBirthday.boxStrokeColor = Color.parseColor("#CFCFCF")
    }

    private fun showGenderMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add("Male")
        popup.menu.add("Female")
        popup.menu.add("Other")

        popup.setOnMenuItemClickListener {
            selectedGender = it.title.toString()
            etGender.setText(selectedGender)
            hasSelectedGender = true
            clearFieldFocus()
            true
        }

        popup.setOnDismissListener {
            clearFieldFocus()
        }

        popup.show()
    }

    private fun showBirthdayPicker() {
        txtTitle.text = getString(R.string.birthday)
        btnDone.text = getString(R.string.next)

        setupBirthdayPicker()

        bottomPicker.visibility = View.VISIBLE
        bottomPicker.translationY = bottomPicker.height.takeIf { it > 0 }?.toFloat() ?: 400f
        bottomPicker.animate().translationY(0f).setDuration(250).start()
    }

    private fun hidePicker() {
        bottomPicker.animate()
            .translationY(bottomPicker.height.takeIf { it > 0 }?.toFloat() ?: 400f)
            .setDuration(250)
            .withEndAction {
                bottomPicker.visibility = View.GONE
            }
            .start()
    }

    private fun setupBirthdayPicker() {
        resetPicker(dayPicker)
        resetPicker(monthPicker)
        resetPicker(yearPicker)

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        yearPicker.minValue = 1950
        yearPicker.maxValue = currentYear
        yearPicker.value = selectedDate.get(Calendar.YEAR)

        monthPicker.minValue = 0
        monthPicker.maxValue = 11
        monthPicker.displayedValues = monthNames
        monthPicker.value = selectedDate.get(Calendar.MONTH)

        updateDayPicker(
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        )

        yearPicker.setOnValueChangedListener { _, _, newYear ->
            updateDayPicker(newYear, monthPicker.value, dayPicker.value)
        }

        monthPicker.setOnValueChangedListener { _, _, newMonth ->
            updateDayPicker(yearPicker.value, newMonth, dayPicker.value)
        }

        styleAllPickers()
    }

    private fun updateDayPicker(year: Int, month: Int, currentDay: Int) {
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)

        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val safeDay = currentDay.coerceIn(1, maxDay)

        resetPicker(dayPicker)
        dayPicker.minValue = 1
        dayPicker.maxValue = maxDay
        dayPicker.value = safeDay

        selectedDate.set(year, month, safeDay)
    }

    private fun applyBirthday() {
        selectedDate.set(yearPicker.value, monthPicker.value, dayPicker.value)
        hasSelectedBirthday = true
        updateBirthdayText()
    }

    private fun updateBirthdayText() {
        val formatter = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
        etBirthday.setText(formatter.format(selectedDate.time))
    }

    private fun validateAndFinishSignUp() {
        val genderText = etGender.text?.toString()?.trim().orEmpty()
        val birthdayText = etBirthday.text?.toString()?.trim().orEmpty()

        if (!hasSelectedGender || TextUtils.isEmpty(genderText)) {
            layoutGender.error = getString(R.string.select_gender)
            return
        }

        if (!hasSelectedBirthday || TextUtils.isEmpty(birthdayText)) {
            layoutBirthday.error = getString(R.string.select_birthday)
            return
        }

        if (signupName.isEmpty() || signupEmail.isEmpty() || signupPassword.isEmpty()) {
            showTopBanner(getString(R.string.error_missing_signup_information), durationMs = 3200L)
            return
        }

        if (userHeight.isEmpty() || userWeight.isEmpty()) {
            showTopBanner(getString(R.string.error_missing_user_info), durationMs = 3200L)
            return
        }

        createLocalAccountAndSaveAllData(
            name = signupName,
            email = signupEmail,
            password = signupPassword,
            height = userHeight,
            weight = userWeight,
            gender = genderText,
            birthday = birthdayText
        )
    }

    private fun createLocalAccountAndSaveAllData(
        name: String,
        email: String,
        password: String,
        height: String,
        weight: String,
        gender: String,
        birthday: String
    ) {
        btnNext.isEnabled = false

        LocalAccountRepository.createAccount(
            name = name,
            email = email,
            password = password,
            height = height,
            weight = weight,
            gender = gender,
            birthday = birthday
        ).onSuccess {
            btnNext.isEnabled = true
            showTopBanner(getString(R.string.signup_successful))
            openScreenAndClearHistory(Intent(this, HomeActivity::class.java))
        }.onFailure { error ->
            btnNext.isEnabled = true
            showTopBanner(
                error.localizedMessage ?: getString(R.string.error_failed_to_save_user_profile),
                durationMs = 3200L
            )
        }
    }

    private fun styleAllPickers() {
        removeDivider(dayPicker)
        removeDivider(monthPicker)
        removeDivider(yearPicker)

        stylePicker(dayPicker)
        stylePicker(monthPicker)
        stylePicker(yearPicker)
    }

    private fun stylePicker(np: NumberPicker) {
        try {
            np.descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
            np.wrapSelectorWheel = true
            np.setBackgroundColor(Color.TRANSPARENT)

            for (i in 0 until np.childCount) {
                val child = np.getChildAt(i)
                if (child is EditText) {
                    child.textAlignment = View.TEXT_ALIGNMENT_CENTER
                    child.gravity = Gravity.CENTER
                    child.setTextColor(Color.parseColor("#222222"))
                    child.textSize = 18f
                    child.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    child.isFocusable = false
                    child.isClickable = false
                    child.setBackgroundColor(Color.TRANSPARENT)
                    child.setPadding(0, 0, 0, 0)
                }
            }
        } catch (_: Exception) {
        }
    }

    @Suppress("SoonBlockedPrivateApi")
    private fun removeDivider(np: NumberPicker) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                np.selectionDividerHeight = 0
            }

            val dividerField = NumberPicker::class.java.getDeclaredField("mSelectionDivider")
            dividerField.isAccessible = true
            dividerField.set(np, ColorDrawable(Color.parseColor("#FFFFFF")))

            val heightField = NumberPicker::class.java.getDeclaredField("mSelectionDividerHeight")
            heightField.isAccessible = true
            heightField.set(np, 0)
        } catch (_: Exception) {
        }
    }

    private fun resetPicker(np: NumberPicker) {
        try {
            np.setOnValueChangedListener(null)
            np.displayedValues = null
        } catch (_: Exception) {
        }
    }
}
