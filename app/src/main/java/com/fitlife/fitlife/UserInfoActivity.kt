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
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlin.math.roundToInt

class UserInfoActivity : AppCompatActivity() {

    private lateinit var etHeight: TextInputEditText
    private lateinit var etWeight: TextInputEditText
    private lateinit var btnNext: MaterialButton
    private lateinit var btnBack: ImageView

    private lateinit var layoutHeight: TextInputLayout
    private lateinit var layoutWeight: TextInputLayout

    private lateinit var bottomPicker: LinearLayout
    private lateinit var numberPicker: NumberPicker
    private lateinit var unitPicker: NumberPicker
    private lateinit var feetPicker: NumberPicker
    private lateinit var inchesPicker: NumberPicker
    private lateinit var btnClose: ImageView
    private lateinit var btnDone: TextView
    private lateinit var txtTitle: TextView
    private lateinit var txtPageHeader: TextView

    private var isHeightPicker = true

    private var currentHeightCm = 170
    private var currentWeightKg = 70
    private var hasSelectedHeight = false
    private var hasSelectedWeight = false

    private var signupName: String = ""
    private var signupEmail: String = ""
    private var signupPassword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_info)

        signupName = intent.getStringExtra("signup_name").orEmpty()
        signupEmail = intent.getStringExtra("signup_email").orEmpty()
        signupPassword = intent.getStringExtra("signup_password").orEmpty()

        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        btnNext = findViewById(R.id.btnNext)
        btnBack = findViewById(R.id.btnBack)

        layoutHeight = findViewById(R.id.layoutHeight)
        layoutWeight = findViewById(R.id.layoutWeight)

        bottomPicker = findViewById(R.id.bottomPicker)
        numberPicker = findViewById(R.id.numberPicker)
        unitPicker = findViewById(R.id.unitPicker)
        feetPicker = findViewById(R.id.feetPicker)
        inchesPicker = findViewById(R.id.inchesPicker)

        btnClose = findViewById(R.id.btnClose)
        btnDone = findViewById(R.id.btnDone)
        txtTitle = findViewById(R.id.txtTitle)
        txtPageHeader = findViewById(R.id.txtPageHeader)

        txtPageHeader.setBrandWordmark()
        etHeight.keyListener = null
        etWeight.keyListener = null
        etHeight.showSoftInputOnFocus = false
        etWeight.showSoftInputOnFocus = false

        btnBack.setOnClickListener {
            closeScreen()
        }

        etHeight.setOnClickListener {
            activateHeightField()
            showPicker(true)
        }

        etWeight.setOnClickListener {
            activateWeightField()
            showPicker(false)
        }

        layoutHeight.setEndIconOnClickListener {
            activateHeightField()
            showPicker(true)
        }

        layoutWeight.setEndIconOnClickListener {
            activateWeightField()
            showPicker(false)
        }

        btnClose.setOnClickListener {
            clearFieldFocus()
            hidePicker()
        }

        btnDone.setOnClickListener {
            if (isHeightPicker) {
                applyHeight()
            } else {
                applyWeight()
            }
            clearFieldFocus()
            hidePicker()
        }

        btnNext.setOnClickListener { validateAndProceed() }

        etHeight.setText("")
        etWeight.setText("")
        clearFieldFocus()
        styleAllVisiblePickers()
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

    private fun activateHeightField() {
        layoutHeight.boxStrokeColor = Color.parseColor("#6F49F6")
        layoutWeight.boxStrokeColor = Color.parseColor("#CFCFCF")
        etWeight.clearFocus()
    }

    private fun activateWeightField() {
        layoutWeight.boxStrokeColor = Color.parseColor("#6F49F6")
        layoutHeight.boxStrokeColor = Color.parseColor("#CFCFCF")
        etHeight.clearFocus()
    }

    private fun clearFieldFocus() {
        etHeight.clearFocus()
        etWeight.clearFocus()
        layoutHeight.boxStrokeColor = Color.parseColor("#CFCFCF")
        layoutWeight.boxStrokeColor = Color.parseColor("#CFCFCF")
    }

    private fun showPicker(isHeight: Boolean) {
        isHeightPicker = isHeight

        bottomPicker.visibility = View.VISIBLE
        bottomPicker.translationY = bottomPicker.height.takeIf { it > 0 }?.toFloat() ?: 400f
        bottomPicker.animate().translationY(0f).setDuration(250).start()

        if (isHeight) {
            txtTitle.text = getString(R.string.select_height)
            btnDone.text = getString(R.string.next)
            setupHeightPicker()
        } else {
            txtTitle.text = getString(R.string.select_weight)
            btnDone.text = getString(R.string.next)
            setupWeightPicker()
        }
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

    private fun setupHeightPicker() {
        resetPicker(unitPicker)
        unitPicker.visibility = View.VISIBLE
        unitPicker.minValue = 0
        unitPicker.maxValue = 1
        unitPicker.displayedValues = arrayOf("cm", "ft")
        unitPicker.value = 0

        showCmPicker(currentHeightCm)
        styleAllVisiblePickers()

        unitPicker.setOnValueChangedListener { _, _, newVal ->
            if (newVal == 0) {
                showCmPicker(currentHeightCm)
            } else {
                showFtInPicker(currentHeightCm)
            }
            styleAllVisiblePickers()
        }
    }

    private fun showCmPicker(cm: Int) {
        numberPicker.visibility = View.VISIBLE
        feetPicker.visibility = View.GONE
        inchesPicker.visibility = View.GONE

        resetPicker(numberPicker)
        numberPicker.minValue = 100
        numberPicker.maxValue = 220
        numberPicker.value = cm.coerceIn(100, 220)

        numberPicker.setOnValueChangedListener { _, _, newVal ->
            currentHeightCm = newVal
        }

        styleAllVisiblePickers()
    }

    private fun showFtInPicker(cm: Int) {
        numberPicker.visibility = View.GONE
        feetPicker.visibility = View.VISIBLE
        inchesPicker.visibility = View.VISIBLE

        val totalInches = (cm / 2.54).roundToInt()
        val feet = (totalInches / 12).coerceIn(4, 7)
        val inches = (totalInches % 12).coerceIn(0, 11)

        resetPicker(feetPicker)
        resetPicker(inchesPicker)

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

        styleAllVisiblePickers()
    }

    private fun applyHeight() {
        hasSelectedHeight = true
        val unit = unitPicker.displayedValues[unitPicker.value]
        if (unit == "cm") {
            updateHeightText()
        } else {
            val totalInches = (currentHeightCm / 2.54).roundToInt()
            val ft = totalInches / 12
            val inch = totalInches % 12
            etHeight.setText("$ft' $inch\"")
        }
    }

    private fun updateHeightText() {
        etHeight.setText("$currentHeightCm cm")
    }

    private fun setupWeightPicker() {
        feetPicker.visibility = View.GONE
        inchesPicker.visibility = View.GONE
        numberPicker.visibility = View.VISIBLE
        unitPicker.visibility = View.VISIBLE

        resetPicker(unitPicker)
        unitPicker.minValue = 0
        unitPicker.maxValue = 1
        unitPicker.displayedValues = arrayOf("kg", "lb")
        unitPicker.value = 0

        resetPicker(numberPicker)
        numberPicker.minValue = 30
        numberPicker.maxValue = 200
        numberPicker.value = currentWeightKg.coerceIn(30, 200)

        numberPicker.setOnValueChangedListener { _, _, newVal ->
            if (unitPicker.displayedValues[unitPicker.value] == "kg") {
                currentWeightKg = newVal
            } else {
                currentWeightKg = (newVal / 2.20462).roundToInt()
            }
        }

        styleAllVisiblePickers()

        unitPicker.setOnValueChangedListener { _, oldVal, newVal ->
            val oldUnit = unitPicker.displayedValues[oldVal]
            val newUnit = unitPicker.displayedValues[newVal]

            if (oldUnit == "kg" && newUnit == "lb") {
                val lb = (currentWeightKg * 2.20462).roundToInt().coerceIn(30, 200)
                numberPicker.value = lb
            } else if (oldUnit == "lb" && newUnit == "kg") {
                val kg = currentWeightKg.coerceIn(30, 200)
                numberPicker.value = kg
            }

            styleAllVisiblePickers()
        }
    }

    private fun applyWeight() {
        hasSelectedWeight = true
        val unit = unitPicker.displayedValues[unitPicker.value]
        if (unit == "kg") {
            updateWeightText()
        } else {
            val lb = (currentWeightKg * 2.20462).roundToInt()
            etWeight.setText("$lb lb")
        }
    }

    private fun updateWeightText() {
        etWeight.setText("$currentWeightKg kg")
    }

    private fun validateAndProceed() {
        val heightText = etHeight.text?.toString()?.trim().orEmpty()
        val weightText = etWeight.text?.toString()?.trim().orEmpty()

        if (!hasSelectedHeight || TextUtils.isEmpty(heightText)) {
            layoutHeight.error = getString(R.string.error_enter_height)
            return
        }

        if (!hasSelectedWeight || TextUtils.isEmpty(weightText)) {
            layoutWeight.error = getString(R.string.error_enter_weight)
            return
        }

        val intent = Intent(this, UserDetailsActivity::class.java).apply {
            putExtra("signup_name", signupName)
            putExtra("signup_email", signupEmail)
            putExtra("signup_password", signupPassword)
            putExtra("user_height", heightText)
            putExtra("user_weight", weightText)
        }
        openScreen(intent)
    }

    private fun styleAllVisiblePickers() {
        removeDivider(numberPicker)
        removeDivider(unitPicker)
        removeDivider(feetPicker)
        removeDivider(inchesPicker)

        stylePicker(numberPicker)
        stylePicker(unitPicker)
        stylePicker(feetPicker)
        stylePicker(inchesPicker)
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
