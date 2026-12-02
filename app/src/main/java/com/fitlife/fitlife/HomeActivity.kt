package com.fitlife.fitlife

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.animation.ObjectAnimator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HomeActivity : AppCompatActivity() {
    companion object {
        private const val UI_PREFS = "fitlife_ui_prefs"
        private const val KEY_HAS_SEEN_INITIAL_LOADING = "has_seen_initial_loading"
    }

    private lateinit var uiPrefs: SharedPreferences
    private lateinit var txtBrand: TextView
    private lateinit var txtHomeDate: TextView
    private lateinit var txtHomeSubheadline: TextView
    private lateinit var cardHeroWorkout: MaterialCardView
    private lateinit var loadingOverlay: View
    private lateinit var loadingIcon: View
    private lateinit var loadingBarOne: View
    private lateinit var loadingBarTwo: View
    private lateinit var loadingBarThree: View
    private lateinit var imgHeroWorkout: ImageView
    private lateinit var txtHeroBadge: TextView
    private lateinit var txtHeroTitle: TextView
    private lateinit var txtHeroSubtitle: TextView
    private lateinit var txtHeroDescription: TextView
    private lateinit var txtSessionsValue: TextView
    private lateinit var txtFocusValue: TextView
    private lateinit var txtHomeProgressValue: TextView
    private lateinit var txtHomeProgressDetail: TextView
    private lateinit var txtHomeBudgetValue: TextView
    private lateinit var txtHomeBudgetDetail: TextView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnHeroExplore: MaterialButton
    private lateinit var btnResumeWorkout: MaterialButton
    private lateinit var cardQuickCreate: MaterialCardView
    private lateinit var cardQuickWeek: MaterialCardView
    private lateinit var cardHomeGuide: MaterialCardView
    private lateinit var cardHomeReminder: MaterialCardView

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
    private var hasResolvedHomeSnapshot = false
    private var loadingAnimators: List<ObjectAnimator> = emptyList()
    private var heroSecondaryAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        uiPrefs = getSharedPreferences(UI_PREFS, MODE_PRIVATE)
        setContentView(R.layout.activity_home)

        initViews()
        setupHeader()
        setupClickListeners()
        selectTab(Tab.HOME)
    }

    override fun onStart() {
        super.onStart()
        loadHomeSnapshot()
    }

    private fun initViews() {
        txtBrand = findViewById(R.id.txtBrand)
        txtHomeDate = findViewById(R.id.txtHomeDate)
        txtHomeSubheadline = findViewById(R.id.txtHomeSubheadline)
        cardHeroWorkout = findViewById(R.id.cardHeroWorkout)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        loadingIcon = findViewById(R.id.loadingIconShell)
        loadingBarOne = findViewById(R.id.loadingBarOne)
        loadingBarTwo = findViewById(R.id.loadingBarTwo)
        loadingBarThree = findViewById(R.id.loadingBarThree)
        imgHeroWorkout = findViewById(R.id.imgHeroWorkout)
        txtHeroBadge = findViewById(R.id.txtHeroBadge)
        txtHeroTitle = findViewById(R.id.txtHeroTitle)
        txtHeroSubtitle = findViewById(R.id.txtHeroSubtitle)
        txtHeroDescription = findViewById(R.id.txtHeroDescription)
        txtSessionsValue = findViewById(R.id.txtSessionsValue)
        txtFocusValue = findViewById(R.id.txtFocusValue)
        txtHomeProgressValue = findViewById(R.id.txtHomeProgressValue)
        txtHomeProgressDetail = findViewById(R.id.txtHomeProgressDetail)
        txtHomeBudgetValue = findViewById(R.id.txtHomeBudgetValue)
        txtHomeBudgetDetail = findViewById(R.id.txtHomeBudgetDetail)
        fabAdd = findViewById(R.id.fabAdd)
        btnHeroExplore = findViewById(R.id.btnHeroExplore)
        btnResumeWorkout = findViewById(R.id.btnResumeWorkout)
        cardQuickCreate = findViewById(R.id.cardQuickCreate)
        cardQuickWeek = findViewById(R.id.cardQuickWeek)
        cardHomeGuide = findViewById(R.id.cardHomeGuide)
        cardHomeReminder = findViewById(R.id.cardHomeReminder)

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
    }

    private fun setupHeader() {
        txtBrand.setBrandWordmark()
        val todayText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Calendar.getInstance().time)
        txtHomeDate.text = todayText
        if (!LocalAccountRepository.isSignedIn()) {
            showDefaultHomeSnapshot()
        } else {
            txtSessionsValue.text = "..."
            txtFocusValue.text = "..."
            txtHomeProgressValue.text = "..."
            txtHomeProgressDetail.text = getString(R.string.home_dashboard_completion_empty)
            txtHomeBudgetValue.text = "..."
            txtHomeBudgetDetail.text = getString(R.string.home_dashboard_budget_empty)
            txtHomeSubheadline.text = getString(R.string.home_subheadline)
            showLoadingHeroState()
            cardHeroWorkout.alpha = 1f
        }
    }

    private fun setupClickListeners() {
        fabAdd.setOnClickListener {
            openCreateWorkout()
        }

        labelAdd.setOnClickListener {
            openCreateWorkout()
        }

        btnHeroExplore.setOnClickListener {
            openScreen(Intent(this, WorkoutsActivity::class.java), finishCurrent = true)
        }

        btnResumeWorkout.setOnClickListener {
            heroSecondaryAction?.invoke()
        }

        cardQuickCreate.setOnClickListener {
            openCreateWorkout()
        }

        cardQuickWeek.setOnClickListener {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }

        cardHomeGuide.setOnClickListener {
            openScreen(Intent(this, WorkoutsActivity::class.java), finishCurrent = true)
        }

        cardHomeReminder.setOnClickListener {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }

        navHome.setOnClickListener {
            selectTab(Tab.HOME)
        }

        navWorkouts.setOnClickListener {
            openScreen(Intent(this, WorkoutsActivity::class.java), finishCurrent = true)
        }

        navMyWorkouts.setOnClickListener {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }

        navProfile.setOnClickListener {
            openScreen(Intent(this, ProfileActivity::class.java), finishCurrent = true)
        }
    }

    private fun openCreateWorkout() {
        openScreen(Intent(this, CreateWorkoutActivity::class.java))
    }

    private fun loadHomeSnapshot() {
        hasResolvedHomeSnapshot = false
        val userId = LocalAccountRepository.currentUserId() ?: run {
            hideLoading()
            showDefaultHomeSnapshot()
            return
        }
        val shouldShowInitialLoading = !uiPrefs.getBoolean(KEY_HAS_SEEN_INITIAL_LOADING, false)
        if (shouldShowInitialLoading) {
            showLoading()
        } else {
            hideLoading()
        }
        PlannedWorkoutRepository.fetchPlannedWorkouts(
            userId = userId,
            onSuccess = { plannedWorkouts ->
                applyPlannedWorkoutSummary(plannedWorkouts)
                applyDashboardProgress(plannedWorkouts)

                CustomWorkoutRepository.fetchWorkouts(
                    userId = userId,
                    onSuccess = { customWorkouts ->
                        txtFocusValue.text = resources.getQuantityString(
                            R.plurals.home_custom_workouts_count,
                            customWorkouts.size,
                            customWorkouts.size
                        )
                        completeInitialLoadingIfNeeded(shouldShowInitialLoading)
                    },
                    onFailure = {
                        txtFocusValue.text = resources.getQuantityString(
                            R.plurals.home_custom_workouts_count,
                            0,
                            0
                        )
                        completeInitialLoadingIfNeeded(shouldShowInitialLoading)
                    }
                )
                ExpenseRepository.fetchExpenses(
                    userId = userId,
                    onSuccess = { expenses ->
                        applyDashboardBudget(expenses)
                    },
                    onFailure = {
                        applyDashboardBudget(emptyList())
                    }
                )
            },
            onFailure = {
                showDefaultHomeSnapshot()
                completeInitialLoadingIfNeeded(shouldShowInitialLoading)
            }
        )
    }

    private fun applyPlannedWorkoutSummary(plannedWorkouts: List<PlannedWorkout>) {
        txtSessionsValue.text = resources.getQuantityString(
            R.plurals.home_sessions_count,
            plannedWorkouts.size,
            plannedWorkouts.size
        )
        txtHomeSubheadline.text = if (plannedWorkouts.isEmpty()) {
            getString(R.string.home_subheadline_empty)
        } else {
            getString(R.string.home_subheadline_planned, plannedWorkouts.size)
        }

        val nextWorkout = plannedWorkouts.firstOrNull()
        if (nextWorkout == null) {
            showEmptyPlanHero()
            return
        }

        txtHeroBadge.text = getString(R.string.home_hero_next_badge)
        txtHeroTitle.text = nextWorkout.workout.title
        txtHeroSubtitle.text = if (nextWorkout.reminderTime.isNotBlank()) {
            getString(
                R.string.home_hero_next_subtitle_with_time,
                nextWorkout.scheduledDay,
                nextWorkout.reminderTime
            )
        } else {
            getString(R.string.home_hero_next_subtitle_without_time, nextWorkout.scheduledDay)
        }
        txtHeroDescription.text = nextWorkout.workout.description.ifBlank {
            getString(R.string.home_hero_fallback_description)
        }
        if (!nextWorkout.workout.imageUri.isNullOrBlank()) {
            imgHeroWorkout.setImageURI(Uri.parse(nextWorkout.workout.imageUri))
        } else {
            imgHeroWorkout.setImageResource(defaultImageForCategory(nextWorkout.workout.category))
        }
        btnHeroExplore.text = getString(R.string.home_explore_button)
        btnResumeWorkout.text = getString(R.string.home_my_week_button)
        heroSecondaryAction = {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }
        revealResolvedHero()
    }

    private fun showDefaultHomeSnapshot() {
        txtSessionsValue.text = getString(R.string.home_stat_sessions_value)
        txtFocusValue.text = resources.getQuantityString(
            R.plurals.home_custom_workouts_count,
            0,
            0
        )
        txtHomeProgressValue.text = "0%"
        txtHomeProgressDetail.text = getString(R.string.home_dashboard_completion_empty)
        txtHomeBudgetValue.text = getString(R.string.home_dashboard_budget_empty)
        txtHomeBudgetDetail.text = getString(R.string.home_dashboard_budget_detail, 0)
        txtHomeSubheadline.text = getString(R.string.home_subheadline)
        showDefaultHero()
        revealResolvedHero()
    }

    private fun applyDashboardProgress(plannedWorkouts: List<PlannedWorkout>) {
        val completed = plannedWorkouts.count { it.completedAt != null }
        val total = plannedWorkouts.size
        val percent = if (total == 0) 0 else ((completed.toDouble() / total.toDouble()) * 100).toInt()
        txtHomeProgressValue.text = "$percent%"
        txtHomeProgressDetail.text = if (total == 0) {
            getString(R.string.home_dashboard_completion_empty)
        } else {
            getString(R.string.home_dashboard_completion_format, completed, total)
        }
    }

    private fun applyDashboardBudget(expenses: List<ExpenseEntry>) {
        val total = expenses.sumOf { it.amount }
        txtHomeBudgetValue.text = if (expenses.isEmpty()) {
            getString(R.string.home_dashboard_budget_empty)
        } else {
            NumberFormat.getCurrencyInstance().format(total)
        }
        txtHomeBudgetDetail.text = getString(R.string.home_dashboard_budget_detail, expenses.size)
    }

    private fun showDefaultHero() {
        txtHeroBadge.text = getString(R.string.home_hero_badge)
        txtHeroTitle.text = getString(R.string.home_hero_title)
        txtHeroSubtitle.text = getString(R.string.home_hero_subtitle)
        txtHeroDescription.text = getString(R.string.home_hero_description)
        imgHeroWorkout.setImageResource(R.drawable.shoulder_workout_new)
        btnHeroExplore.text = getString(R.string.home_explore_button)
        btnResumeWorkout.text = getString(R.string.home_my_week_button)
        heroSecondaryAction = {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }
    }

    private fun showLoadingHeroState() {
        txtHeroBadge.text = getString(R.string.home_hero_loading_badge)
        txtHeroTitle.text = getString(R.string.home_hero_loading_title)
        txtHeroSubtitle.text = getString(R.string.home_hero_loading_subtitle)
        txtHeroDescription.text = getString(R.string.home_hero_loading_description)
        imgHeroWorkout.setImageResource(R.drawable.shoulder_workout_new)
        btnHeroExplore.text = getString(R.string.home_explore_button)
        btnResumeWorkout.text = getString(R.string.home_my_week_button)
        heroSecondaryAction = {
            openScreen(Intent(this, MyWorkoutsActivity::class.java), finishCurrent = true)
        }
    }

    private fun showEmptyPlanHero() {
        txtHeroBadge.text = getString(R.string.home_hero_empty_badge)
        txtHeroTitle.text = getString(R.string.home_hero_empty_title)
        txtHeroSubtitle.text = getString(R.string.home_hero_empty_subtitle)
        txtHeroDescription.text = getString(R.string.home_hero_empty_description)
        imgHeroWorkout.setImageResource(R.drawable.hero_img)
        btnHeroExplore.text = getString(R.string.home_explore_button)
        btnResumeWorkout.text = getString(R.string.home_hero_empty_secondary_button)
        heroSecondaryAction = {
            openCreateWorkout()
        }
        revealResolvedHero()
    }

    private fun revealResolvedHero() {
        if (hasResolvedHomeSnapshot) return
        hasResolvedHomeSnapshot = true
        cardHeroWorkout.animate()
            .alpha(1f)
            .setDuration(180)
            .start()
    }

    private fun completeInitialLoadingIfNeeded(shouldShowInitialLoading: Boolean) {
        if (shouldShowInitialLoading) {
            uiPrefs.edit().putBoolean(KEY_HAS_SEEN_INITIAL_LOADING, true).apply()
        }
        hideLoading()
    }

    private fun showLoading() {
        if (loadingOverlay.visibility == View.VISIBLE) return
        loadingOverlay.visibility = View.VISIBLE
        loadingAnimators = startLoadingOverlayAnimation(
            icon = loadingIcon,
            firstBar = loadingBarOne,
            secondBar = loadingBarTwo,
            thirdBar = loadingBarThree
        )
    }

    private fun hideLoading() {
        if (loadingOverlay.visibility != View.VISIBLE) return
        stopLoadingOverlayAnimation(loadingAnimators)
        loadingAnimators = emptyList()
        loadingOverlay.visibility = View.GONE
    }

    private fun defaultImageForCategory(category: String): Int {
        return when (category) {
            "Abs" -> R.drawable.abs_workout_new
            "Chest" -> R.drawable.chest_workout_new
            "Shoulders" -> R.drawable.shoulder_workout_new
            "Back" -> R.drawable.back_workout_new
            "Arms" -> R.drawable.arms_workout_new
            "Legs" -> R.drawable.legs_workout_new
            else -> R.drawable.hero_img
        }
    }

    private fun openWorkoutDetails(title: String, subtitle: String, imageRes: Int) {
        val intent = Intent(this, WorkoutDetailsActivity::class.java).apply {
            putExtra("title", title)
            putExtra("subtitle", subtitle)
            putExtra("imageRes", imageRes)
            putExtra("bodyPart", getBodyPartFromTitle(title))
            putExtra("level", getLevelFromSubtitle(subtitle))
            putExtra("isCustom", false)
        }
        openScreen(intent)
    }

    private fun getBodyPartFromTitle(title: String): String {
        return when (title.lowercase()) {
            "abs", "abs focus" -> "Abs"
            "shoulder" -> "Shoulders"
            "chest" -> "Chest"
            "legs", "leg power" -> "Legs"
            else -> "Workout"
        }
    }

    private fun getLevelFromSubtitle(subtitle: String): String {
        return when {
            subtitle.contains("Beginner", ignoreCase = true) -> "Beginner"
            subtitle.contains("Intermediate", ignoreCase = true) -> "Intermediate"
            subtitle.contains("Advanced", ignoreCase = true) -> "Advanced"
            else -> "Beginner"
        }
    }

    private fun selectTab(tab: Tab) {
        val activeColor = 0xFF6F49F6.toInt()
        val inactiveColor = 0xFF8C8C96.toInt()

        setTabState(
            icon = iconHome,
            label = labelHome,
            isSelected = tab == Tab.HOME,
            activeColor = activeColor,
            inactiveColor = inactiveColor
        )

        setTabState(
            icon = iconWorkouts,
            label = labelWorkouts,
            isSelected = tab == Tab.WORKOUTS,
            activeColor = activeColor,
            inactiveColor = inactiveColor
        )

        setTabState(
            icon = iconMyWorkouts,
            label = labelMyWorkouts,
            isSelected = tab == Tab.MY_WORKOUTS,
            activeColor = activeColor,
            inactiveColor = inactiveColor
        )

        setTabState(
            icon = iconProfile,
            label = labelProfile,
            isSelected = tab == Tab.PROFILE,
            activeColor = activeColor,
            inactiveColor = inactiveColor
        )

        labelAdd.setTextColor(activeColor)
        labelAdd.alpha = 1.0f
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
        label.alpha = if (isSelected) 1.0f else 0.9f
    }

    private enum class Tab {
        HOME,
        WORKOUTS,
        MY_WORKOUTS,
        PROFILE
    }

}
