package com.fitlife.fitlife

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class ProfileActivity : AppCompatActivity() {
    private lateinit var txtBrand: TextView
    private lateinit var txtProfileName: TextView
    private lateinit var txtProfileEmail: TextView
    private lateinit var txtProfileInitial: TextView
    private lateinit var btnEditProfile: MaterialButton
    private lateinit var txtHeightValue: TextView
    private lateinit var txtWeightValue: TextView
    private lateinit var txtGenderValue: TextView
    private lateinit var txtBirthdayValue: TextView
    private lateinit var rowHistory: LinearLayout
    private lateinit var rowExpenses: LinearLayout
    private lateinit var rowFaq: LinearLayout
    private lateinit var rowSupport: LinearLayout
    private lateinit var rowAbout: LinearLayout
    private lateinit var rowLogout: LinearLayout
    private lateinit var rowChangePassword: LinearLayout
    private lateinit var rowExportData: LinearLayout
    private lateinit var rowDeleteAccount: LinearLayout

    private lateinit var navHome: LinearLayout
    private lateinit var navWorkouts: LinearLayout
    private lateinit var navMyWorkouts: LinearLayout
    private lateinit var navProfile: LinearLayout
    private lateinit var iconHome: ImageView
    private lateinit var iconWorkouts: ImageView
    private lateinit var iconMyWorkouts: ImageView
    private lateinit var iconProfile: ImageView
    private lateinit var labelHome: TextView
    private lateinit var labelWorkouts: TextView
    private lateinit var labelMyWorkouts: TextView
    private lateinit var labelProfile: TextView
    private lateinit var labelAdd: TextView
    private lateinit var fabAdd: FloatingActionButton
    private var currentProfileName: String = ""
    private var currentProfileEmail: String = ""
    private var currentHeight: String = ""
    private var currentWeight: String = ""
    private var currentGender: String = ""
    private var currentBirthday: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        setContentView(R.layout.activity_profile)

        initViews()
        setupBottomNav()
        setupProfileActions()
        selectBottomTab()
        loadProfile()
    }

    private fun initViews() {
        txtBrand = findViewById(R.id.txtBrand)
        txtProfileName = findViewById(R.id.txtProfileName)
        txtProfileEmail = findViewById(R.id.txtProfileEmail)
        txtProfileInitial = findViewById(R.id.txtProfileInitial)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        txtHeightValue = findViewById(R.id.txtHeightValue)
        txtWeightValue = findViewById(R.id.txtWeightValue)
        txtGenderValue = findViewById(R.id.txtGenderValue)
        txtBirthdayValue = findViewById(R.id.txtBirthdayValue)
        rowHistory = findViewById(R.id.rowHistory)
        rowExpenses = findViewById(R.id.rowExpenses)
        rowFaq = findViewById(R.id.rowFaq)
        rowSupport = findViewById(R.id.rowSupport)
        rowAbout = findViewById(R.id.rowAbout)
        rowLogout = findViewById(R.id.rowLogout)
        rowChangePassword = findViewById(R.id.rowChangePassword)
        rowExportData = findViewById(R.id.rowExportData)
        rowDeleteAccount = findViewById(R.id.rowDeleteAccount)

        navHome = findViewById(R.id.nav_home)
        navWorkouts = findViewById(R.id.nav_workouts)
        navMyWorkouts = findViewById(R.id.nav_my_workouts)
        navProfile = findViewById(R.id.nav_profile)
        iconHome = findViewById(R.id.iconHome)
        iconWorkouts = findViewById(R.id.iconWorkouts)
        iconMyWorkouts = findViewById(R.id.iconMyWorkouts)
        iconProfile = findViewById(R.id.iconProfile)
        labelHome = findViewById(R.id.labelHome)
        labelWorkouts = findViewById(R.id.labelWorkouts)
        labelMyWorkouts = findViewById(R.id.labelMyWorkouts)
        labelProfile = findViewById(R.id.labelProfile)
        labelAdd = findViewById(R.id.labelAdd)
        fabAdd = findViewById(R.id.fabAdd)

        txtBrand.setBrandedSectionTitle(getString(R.string.nav_profile))
    }

    private fun setupProfileActions() {
        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }
        rowHistory.setOnClickListener {
            openScreen(Intent(this, WorkoutHistoryActivity::class.java))
        }
        rowExpenses.setOnClickListener {
            openScreen(Intent(this, ExpenseTrackerActivity::class.java))
        }
        rowFaq.setOnClickListener {
            showInfoDialog(
                getString(R.string.profile_faq),
                getString(R.string.profile_faq_message)
            )
        }
        rowSupport.setOnClickListener {
            showInfoDialog(
                getString(R.string.profile_help_support),
                getString(R.string.profile_support_message)
            )
        }
        rowAbout.setOnClickListener {
            showInfoDialog(
                getString(R.string.profile_about_fitlife),
                getString(R.string.profile_about_message)
            )
        }
        rowChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
        rowExportData.setOnClickListener {
            exportLocalData()
        }
        rowDeleteAccount.setOnClickListener {
            showDeleteAccountDialog()
        }
        rowLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun loadProfile() {
        val profile = LocalAccountRepository.currentProfile()
        if (profile == null) {
            showTopBanner(getString(R.string.create_workout_error_sign_in))
            closeScreen()
            return
        }

        currentProfileName = profile.name
        currentProfileEmail = profile.email
        currentHeight = profile.height
        currentWeight = profile.weight
        currentGender = profile.gender
        currentBirthday = profile.birthday
        renderProfile()
    }

    private fun renderProfile() {
        txtProfileName.text = currentProfileName.ifBlank { getString(R.string.profile_name_fallback) }
        txtProfileEmail.text = currentProfileEmail
        txtProfileInitial.text = currentProfileName.firstOrNull()?.uppercase() ?: "F"
        txtHeightValue.text = currentHeight.ifBlank { getString(R.string.profile_not_set) }
        txtWeightValue.text = currentWeight.ifBlank { getString(R.string.profile_not_set) }
        txtGenderValue.text = currentGender.ifBlank { getString(R.string.profile_not_set) }
        txtBirthdayValue.text = currentBirthday.ifBlank { getString(R.string.profile_not_set) }
    }

    private fun showEditProfileDialog() {
        val profile = LocalAccountRepository.currentProfile() ?: return
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null)
        val etEditName = dialogView.findViewById<TextInputEditText>(R.id.etEditName)
        val etEditHeight = dialogView.findViewById<TextInputEditText>(R.id.etEditHeight)
        val etEditWeight = dialogView.findViewById<TextInputEditText>(R.id.etEditWeight)
        val etEditGender = dialogView.findViewById<TextInputEditText>(R.id.etEditGender)
        val etEditBirthday = dialogView.findViewById<TextInputEditText>(R.id.etEditBirthday)
        val layoutEditName = dialogView.findViewById<TextInputLayout>(R.id.layoutEditName)
        val layoutEditHeight = dialogView.findViewById<TextInputLayout>(R.id.layoutEditHeight)
        val layoutEditWeight = dialogView.findViewById<TextInputLayout>(R.id.layoutEditWeight)
        val layoutEditBirthday = dialogView.findViewById<TextInputLayout>(R.id.layoutEditBirthday)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnEditProfileCancel)
        val btnDone = dialogView.findViewById<MaterialButton>(R.id.btnEditProfileDone)

        etEditName.setText(currentProfileName)
        etEditHeight.setText(currentHeight)
        etEditWeight.setText(currentWeight)
        etEditGender.setText(currentGender)
        etEditBirthday.setText(currentBirthday)

        etEditName.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) layoutEditName.error = null
        }

        etEditHeight.setOnClickListener {
            showHeightPickerDialog(etEditHeight)
        }

        etEditWeight.setOnClickListener {
            showWeightPickerDialog(etEditWeight)
        }

        layoutEditHeight.setEndIconOnClickListener {
            showHeightPickerDialog(etEditHeight)
        }

        layoutEditWeight.setEndIconOnClickListener {
            showWeightPickerDialog(etEditWeight)
        }

        etEditBirthday.setOnClickListener {
            showBirthdayPicker(etEditBirthday)
        }

        layoutEditBirthday.setEndIconOnClickListener {
            showBirthdayPicker(etEditBirthday)
        }

        AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                    dialog.window?.setLayout(
                        (resources.displayMetrics.widthPixels * 0.92f).toInt(),
                        android.view.WindowManager.LayoutParams.WRAP_CONTENT
                    )
                }

                btnCancel.setOnClickListener {
                    dialog.dismiss()
                }

                btnDone.setOnClickListener {
                    val updatedName = etEditName.text?.toString()?.trim().orEmpty()
                    val updatedHeight = etEditHeight.text?.toString()?.trim().orEmpty()
                    val updatedWeight = etEditWeight.text?.toString()?.trim().orEmpty()
                    val updatedGender = etEditGender.text?.toString()?.trim().orEmpty()
                    val updatedBirthday = etEditBirthday.text?.toString()?.trim().orEmpty()

                    if (updatedName.isBlank()) {
                        layoutEditName.error = getString(R.string.error_enter_name)
                        etEditName.requestFocus()
                        return@setOnClickListener
                    }

                    LocalAccountRepository.updateProfile(
                        name = updatedName,
                        height = updatedHeight,
                        weight = updatedWeight,
                        gender = updatedGender,
                        birthday = updatedBirthday
                    )
                        .onSuccess {
                            currentProfileName = updatedName
                            currentProfileEmail = profile.email
                            currentHeight = updatedHeight
                            currentWeight = updatedWeight
                            currentGender = updatedGender
                            currentBirthday = updatedBirthday
                            renderProfile()
                            showTopBanner(getString(R.string.profile_update_success))
                            dialog.dismiss()
                        }
                        .onFailure {
                            showTopBanner(getString(R.string.profile_update_failed))
                        }
                }

                dialog.show()
            }
    }

    private fun showBirthdayPicker(target: TextInputEditText) {
        val calendar = Calendar.getInstance()
        val parser = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        target.text?.toString()?.takeIf { it.isNotBlank() }?.let { currentText ->
            runCatching { parser.parse(currentText) }.getOrNull()?.let { parsed ->
                calendar.time = parsed
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                target.setText(parser.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showHeightPickerDialog(target: TextInputEditText) {
        var currentHeightCm = parseHeightToCm(target.text?.toString().orEmpty())
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_measurement_picker, null)
        val numberPicker = dialogView.findViewById<NumberPicker>(R.id.numberPicker)
        val unitPicker = dialogView.findViewById<NumberPicker>(R.id.unitPicker)
        val feetPicker = dialogView.findViewById<NumberPicker>(R.id.feetPicker)
        val inchesPicker = dialogView.findViewById<NumberPicker>(R.id.inchesPicker)

        setupPicker(unitPicker)
        unitPicker.minValue = 0
        unitPicker.maxValue = 1
        unitPicker.displayedValues = arrayOf("cm", "ft")
        unitPicker.value = if (target.text?.contains("cm") == true || target.text.isNullOrBlank()) 0 else 1

        fun showCmPicker() {
            numberPicker.visibility = View.VISIBLE
            feetPicker.visibility = View.GONE
            inchesPicker.visibility = View.GONE
            setupPicker(numberPicker)
            numberPicker.minValue = 100
            numberPicker.maxValue = 220
            numberPicker.value = currentHeightCm.coerceIn(100, 220)
            numberPicker.setOnValueChangedListener { _, _, newVal ->
                currentHeightCm = newVal
            }
        }

        fun showFtInPicker() {
            numberPicker.visibility = View.GONE
            feetPicker.visibility = View.VISIBLE
            inchesPicker.visibility = View.VISIBLE

            val totalInches = (currentHeightCm / 2.54).roundToInt()
            val feet = (totalInches / 12).coerceIn(4, 7)
            val inches = (totalInches % 12).coerceIn(0, 11)

            setupPicker(feetPicker)
            setupPicker(inchesPicker)
            feetPicker.minValue = 4
            feetPicker.maxValue = 7
            feetPicker.value = feet
            inchesPicker.minValue = 0
            inchesPicker.maxValue = 11
            inchesPicker.value = inches

            val update = {
                val total = feetPicker.value * 12 + inchesPicker.value
                currentHeightCm = (total * 2.54).roundToInt()
            }
            feetPicker.setOnValueChangedListener { _, _, _ -> update() }
            inchesPicker.setOnValueChangedListener { _, _, _ -> update() }
        }

        if (unitPicker.value == 0) showCmPicker() else showFtInPicker()
        unitPicker.setOnValueChangedListener { _, _, newVal ->
            if (newVal == 0) showCmPicker() else showFtInPicker()
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.select_height)
            .setView(dialogView)
            .setNegativeButton(R.string.profile_cancel, null)
            .setPositiveButton(R.string.profile_done) { _, _ ->
                if (unitPicker.displayedValues[unitPicker.value] == "cm") {
                    target.setText("$currentHeightCm cm")
                } else {
                    val totalInches = (currentHeightCm / 2.54).roundToInt()
                    target.setText("${totalInches / 12}' ${totalInches % 12}\"")
                }
            }
            .show()
    }

    private fun showWeightPickerDialog(target: TextInputEditText) {
        var currentWeightKg = parseWeightToKg(target.text?.toString().orEmpty())
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_measurement_picker, null)
        val numberPicker = dialogView.findViewById<NumberPicker>(R.id.numberPicker)
        val unitPicker = dialogView.findViewById<NumberPicker>(R.id.unitPicker)
        val feetPicker = dialogView.findViewById<NumberPicker>(R.id.feetPicker)
        val inchesPicker = dialogView.findViewById<NumberPicker>(R.id.inchesPicker)

        feetPicker.visibility = View.GONE
        inchesPicker.visibility = View.GONE
        numberPicker.visibility = View.VISIBLE

        setupPicker(unitPicker)
        setupPicker(numberPicker)
        unitPicker.minValue = 0
        unitPicker.maxValue = 1
        unitPicker.displayedValues = arrayOf("kg", "lb")
        unitPicker.value = if (target.text?.contains("lb") == true) 1 else 0
        numberPicker.minValue = 30
        numberPicker.maxValue = 200
        numberPicker.value = if (unitPicker.value == 0) {
            currentWeightKg.coerceIn(30, 200)
        } else {
            (currentWeightKg * 2.20462).roundToInt().coerceIn(30, 200)
        }

        numberPicker.setOnValueChangedListener { _, _, newVal ->
            currentWeightKg = if (unitPicker.displayedValues[unitPicker.value] == "kg") {
                newVal
            } else {
                (newVal / 2.20462).roundToInt()
            }
        }

        unitPicker.setOnValueChangedListener { _, oldVal, newVal ->
            val oldUnit = unitPicker.displayedValues[oldVal]
            val newUnit = unitPicker.displayedValues[newVal]
            numberPicker.value = if (oldUnit == "kg" && newUnit == "lb") {
                (currentWeightKg * 2.20462).roundToInt().coerceIn(30, 200)
            } else {
                currentWeightKg.coerceIn(30, 200)
            }
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.select_weight)
            .setView(dialogView)
            .setNegativeButton(R.string.profile_cancel, null)
            .setPositiveButton(R.string.profile_done) { _, _ ->
                if (unitPicker.displayedValues[unitPicker.value] == "kg") {
                    target.setText("$currentWeightKg kg")
                } else {
                    target.setText("${(currentWeightKg * 2.20462).roundToInt()} lb")
                }
            }
            .show()
    }

    private fun setupPicker(picker: NumberPicker) {
        picker.descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
        picker.wrapSelectorWheel = true
    }

    private fun parseHeightToCm(value: String): Int {
        val text = value.trim()
        return when {
            text.endsWith("cm") -> text.removeSuffix("cm").trim().toIntOrNull()?.coerceIn(100, 220) ?: 170
            text.contains("'") -> {
                val feet = text.substringBefore("'").trim().toIntOrNull() ?: 5
                val inches = text.substringAfter("'").substringBefore("\"").trim().toIntOrNull() ?: 7
                ((feet * 12 + inches) * 2.54).roundToInt().coerceIn(100, 220)
            }
            else -> 170
        }
    }

    private fun parseWeightToKg(value: String): Int {
        val text = value.trim()
        return when {
            text.endsWith("kg") -> text.removeSuffix("kg").trim().toIntOrNull()?.coerceIn(30, 200) ?: 70
            text.endsWith("lb") -> ((text.removeSuffix("lb").trim().toDoubleOrNull() ?: 154.0) / 2.20462)
                .roundToInt()
                .coerceIn(30, 200)
            else -> 70
        }
    }

    private fun setupBottomNav() {
        navHome.setOnClickListener {
            openScreen(Intent(this, HomeActivity::class.java), finishCurrent = true)
        }
        navWorkouts.setOnClickListener {
            openScreen(Intent(this, WorkoutsActivity::class.java), finishCurrent = true)
        }
        navMyWorkouts.setOnClickListener {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }
        navProfile.setOnClickListener {
            selectBottomTab()
        }
        fabAdd.setOnClickListener {
            openScreen(Intent(this, CreateWorkoutActivity::class.java))
        }
        labelAdd.setOnClickListener {
            openScreen(Intent(this, CreateWorkoutActivity::class.java))
        }
    }

    private fun selectBottomTab() {
        val activeColor = 0xFF6F49F6.toInt()
        val inactiveColor = 0xFF8C8C96.toInt()
        setTabState(iconHome, labelHome, false, activeColor, inactiveColor)
        setTabState(iconWorkouts, labelWorkouts, false, activeColor, inactiveColor)
        setTabState(iconMyWorkouts, labelMyWorkouts, false, activeColor, inactiveColor)
        setTabState(iconProfile, labelProfile, true, activeColor, inactiveColor)
        labelAdd.setTextColor(activeColor)
    }

    private fun setTabState(
        icon: ImageView,
        label: TextView,
        isSelected: Boolean,
        activeColor: Int,
        inactiveColor: Int
    ) {
        val color = if (isSelected) activeColor else inactiveColor
        icon.setColorFilter(color)
        label.setTextColor(color)
    }

    private fun showInfoDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(R.string.done, null)
            .show()
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null)
        val layoutCurrent = dialogView.findViewById<TextInputLayout>(R.id.layoutCurrentPassword)
        val layoutNew = dialogView.findViewById<TextInputLayout>(R.id.layoutNewPassword)
        val layoutConfirm = dialogView.findViewById<TextInputLayout>(R.id.layoutConfirmPassword)
        val current = dialogView.findViewById<TextInputEditText>(R.id.etCurrentPassword)
        val newPassword = dialogView.findViewById<TextInputEditText>(R.id.etNewPassword)
        val confirm = dialogView.findViewById<TextInputEditText>(R.id.etConfirmPassword)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnChangePasswordCancel)
        val btnDone = dialogView.findViewById<MaterialButton>(R.id.btnChangePasswordDone)

        AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.window?.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                    dialog.window?.setLayout(
                        (resources.displayMetrics.widthPixels * 0.92f).toInt(),
                        android.view.WindowManager.LayoutParams.WRAP_CONTENT
                    )
                }

                listOf(
                    current to layoutCurrent,
                    newPassword to layoutNew,
                    confirm to layoutConfirm
                ).forEach { (field, layout) ->
                    field.setOnFocusChangeListener { _, hasFocus ->
                        if (hasFocus) layout.error = null
                    }
                }

                btnCancel.setOnClickListener {
                    dialog.dismiss()
                }

                btnDone.setOnClickListener {
                    val currentValue = current.text?.toString().orEmpty()
                    val newValue = newPassword.text?.toString().orEmpty()
                    val confirmValue = confirm.text?.toString().orEmpty()

                    layoutCurrent.error = null
                    layoutNew.error = null
                    layoutConfirm.error = null

                    when {
                        currentValue.isBlank() -> {
                            layoutCurrent.error = getString(R.string.profile_password_current)
                            current.requestFocus()
                        }
                        newValue.length < 6 -> {
                            layoutNew.error = getString(R.string.error_short_password)
                            newPassword.requestFocus()
                        }
                        newValue == currentValue -> {
                            layoutNew.error = getString(R.string.profile_password_same_error)
                            newPassword.requestFocus()
                        }
                        newValue != confirmValue -> {
                            layoutConfirm.error = getString(R.string.error_password_not_match)
                            confirm.requestFocus()
                        }
                        else -> {
                            btnDone.isEnabled = false
                            LocalAccountRepository.changePassword(currentValue, newValue)
                                .onSuccess {
                                    showTopBanner(getString(R.string.profile_password_changed))
                                    dialog.dismiss()
                                }
                                .onFailure {
                                    btnDone.isEnabled = true
                                    layoutCurrent.error = getString(R.string.profile_password_current_error)
                                    current.requestFocus()
                                }
                        }
                    }
                }

                dialog.show()
            }
    }

    private fun exportLocalData() {
        LocalAccountRepository.exportCurrentUserJson()
            .onSuccess { json ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("FitLife local data", json))
                showTopBanner(getString(R.string.profile_export_copied))
            }
            .onFailure {
                showTopBanner(getString(R.string.profile_export_failed))
            }
    }

    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.profile_delete_account)
            .setMessage(R.string.profile_delete_confirm)
            .setNegativeButton(R.string.back, null)
            .setPositiveButton(R.string.profile_delete_account) { _, _ ->
                LocalAccountRepository.deleteCurrentAccount()
                    .onSuccess {
                        openScreenAndClearHistory(Intent(this, MainActivity::class.java))
                    }
                    .onFailure {
                        showTopBanner(getString(R.string.profile_delete_failed))
                    }
            }
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.profile_logout)
            .setMessage(R.string.profile_logout_confirm)
            .setNegativeButton(R.string.back, null)
            .setPositiveButton(R.string.profile_logout) { _, _ ->
                LocalAccountRepository.signOut()
                val intent = Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                openScreen(intent)
            }
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
