package com.fitlife.fitlife

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class WorkoutsActivity : AppCompatActivity() {
    private lateinit var txtBrand: TextView
    private lateinit var edtSearchWorkout: EditText
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var btnCreateWorkoutEmpty: MaterialButton
    private lateinit var btnFilter: MaterialCardView

    private lateinit var cardFilterPanel: MaterialCardView
    private lateinit var chipBodyPart: TextView
    private lateinit var chipLevel: TextView
    private lateinit var filterScroll: HorizontalScrollView
    private lateinit var layoutActiveFilters: LinearLayout

    private lateinit var filterAllBody: TextView
    private lateinit var filterAbs: TextView
    private lateinit var filterChest: TextView
    private lateinit var filterShoulders: TextView
    private lateinit var filterBack: TextView
    private lateinit var filterArms: TextView
    private lateinit var filterLegs: TextView
    private lateinit var filterPersonal: TextView

    private lateinit var filterAllLevel: TextView
    private lateinit var filterBeginner: TextView
    private lateinit var filterIntermediate: TextView
    private lateinit var filterAdvanced: TextView

    private lateinit var txtWorkoutSectionTitle: TextView
    private lateinit var txtWorkoutCount: TextView
    private lateinit var txtEmptyAllWorkouts: TextView
    private lateinit var txtEmptyPersonal: TextView

    private lateinit var recyclerAllWorkouts: RecyclerView
    private lateinit var recyclerPersonalWorkouts: RecyclerView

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

    private var allWorkouts: List<Workout> = emptyList()

    private var selectedBodyPart: String? = null
    private var selectedLevel: String? = null
    private var searchQuery: String = ""
    private var isFilterVisible = false
    private var personalWorkouts: List<Workout> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        setContentView(R.layout.activity_workouts)
        allWorkouts = BuiltInWorkoutCatalog.load(this)
        initViews()
        setupHeader()
        setupWorkoutsGrid()
        setupPersonalWorkouts()
        setupClickListeners()
        selectBottomTab(BottomTab.WORKOUTS)
        updateFilterUi()
    }

    override fun onStart() {
        super.onStart()
        loadPersonalWorkouts()
    }

    private fun initViews() {
        txtBrand = findViewById(R.id.txtBrand)
        edtSearchWorkout = findViewById(R.id.edtSearchWorkout)
        fabAdd = findViewById(R.id.fabAdd)
        btnCreateWorkoutEmpty = findViewById(R.id.btnCreateWorkoutEmpty)
        btnFilter = findViewById(R.id.btnFilter)

        cardFilterPanel = findViewById(R.id.cardFilterPanel)
        chipBodyPart = findViewById(R.id.chipBodyPart)
        chipLevel = findViewById(R.id.chipLevel)
        filterScroll = findViewById(R.id.filterScroll)
        layoutActiveFilters = findViewById(R.id.layoutActiveFilters)

        filterAllBody = findViewById(R.id.filterAllBody)
        filterAbs = findViewById(R.id.filterAbs)
        filterChest = findViewById(R.id.filterChest)
        filterShoulders = findViewById(R.id.filterShoulders)
        filterBack = findViewById(R.id.filterBack)
        filterArms = findViewById(R.id.filterArms)
        filterLegs = findViewById(R.id.filterLegs)
        filterPersonal = findViewById(R.id.filterPersonal)

        filterAllLevel = findViewById(R.id.filterAllLevel)
        filterBeginner = findViewById(R.id.filterBeginner)
        filterIntermediate = findViewById(R.id.filterIntermediate)
        filterAdvanced = findViewById(R.id.filterAdvanced)

        txtWorkoutSectionTitle = findViewById(R.id.txtWorkoutSectionTitle)
        txtWorkoutCount = findViewById(R.id.txtWorkoutCount)
        txtEmptyAllWorkouts = findViewById(R.id.txtEmptyAllWorkouts)
        txtEmptyPersonal = findViewById(R.id.txtEmptyPersonal)

        recyclerAllWorkouts = findViewById(R.id.recyclerAllWorkouts)
        recyclerPersonalWorkouts = findViewById(R.id.recyclerPersonalWorkouts)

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
        txtBrand.setBrandedSectionTitle(getString(R.string.nav_workouts))
    }

    private fun setupWorkoutsGrid() {
        recyclerAllWorkouts.layoutManager = GridLayoutManager(this, 2)
        recyclerAllWorkouts.setHasFixedSize(true)
        recyclerAllWorkouts.isNestedScrollingEnabled = false
        applyFilters()
    }

    private fun setupPersonalWorkouts() {
        recyclerPersonalWorkouts.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        recyclerPersonalWorkouts.setHasFixedSize(true)
        recyclerPersonalWorkouts.isNestedScrollingEnabled = false
        renderPersonalWorkouts()
    }

    private fun renderPersonalWorkouts() {
        if (personalWorkouts.isEmpty()) {
            txtEmptyPersonal.visibility = View.VISIBLE
            btnCreateWorkoutEmpty.visibility = View.VISIBLE
            recyclerPersonalWorkouts.visibility = View.GONE
        } else {
            txtEmptyPersonal.visibility = View.GONE
            btnCreateWorkoutEmpty.visibility = View.GONE
            recyclerPersonalWorkouts.visibility = View.VISIBLE
            recyclerPersonalWorkouts.adapter = PersonalWorkoutAdapter(personalWorkouts) { workout ->
                openWorkoutDetails(workout)
            }
        }
    }

    private fun loadPersonalWorkouts() {
        val userId = LocalAccountRepository.currentUserId() ?: run {
            personalWorkouts = emptyList()
            MyWorkoutManager.replaceWorkouts(emptyList())
            renderPersonalWorkouts()
            return
        }

        CustomWorkoutRepository.fetchWorkouts(
            userId = userId,
            onSuccess = { workouts ->
                MyWorkoutManager.replaceWorkouts(workouts)
                personalWorkouts = workouts.map {
                    Workout(
                        id = it.id,
                        title = it.title,
                        subtitle = "${it.exerciseCount} exercises • ${it.duration} • ${it.level}",
                        imageRes = imageResForCategory(it.category),
                        bodyPart = it.category,
                        level = it.level,
                        imageUri = it.imageUri,
                        isCustom = true
                    )
                }
                renderPersonalWorkouts()
                applyFilters()
                updateFilterUi()
            },
            onFailure = {
                personalWorkouts = emptyList()
                renderPersonalWorkouts()
                applyFilters()
                updateFilterUi()
                showTopBanner(getString(R.string.personal_workout_load_failed))
            }
        )
    }

    private fun setupClickListeners() {
        fabAdd.setOnClickListener {
            openCreateWorkout()
        }

        btnCreateWorkoutEmpty.setOnClickListener {
            openCreateWorkout()
        }

        labelAdd.setOnClickListener {
            openCreateWorkout()
        }

        btnFilter.setOnClickListener {
            isFilterVisible = !isFilterVisible
            cardFilterPanel.visibility = if (isFilterVisible) View.VISIBLE else View.GONE
        }

        filterAllBody.setOnClickListener { selectedBodyPart = null; applyFilters(); updateFilterUi() }
        filterAbs.setOnClickListener { selectedBodyPart = "Abs"; applyFilters(); updateFilterUi() }
        filterChest.setOnClickListener { selectedBodyPart = "Chest"; applyFilters(); updateFilterUi() }
        filterShoulders.setOnClickListener { selectedBodyPart = "Shoulders"; applyFilters(); updateFilterUi() }
        filterBack.setOnClickListener { selectedBodyPart = "Back"; applyFilters(); updateFilterUi() }
        filterArms.setOnClickListener { selectedBodyPart = "Arms"; applyFilters(); updateFilterUi() }
        filterLegs.setOnClickListener { selectedBodyPart = "Legs"; applyFilters(); updateFilterUi() }
        filterPersonal.setOnClickListener { selectedBodyPart = BODY_PART_PERSONAL; applyFilters(); updateFilterUi() }

        filterAllLevel.setOnClickListener { selectedLevel = null; applyFilters(); updateFilterUi() }
        filterBeginner.setOnClickListener { selectedLevel = "Beginner"; applyFilters(); updateFilterUi() }
        filterIntermediate.setOnClickListener { selectedLevel = "Intermediate"; applyFilters(); updateFilterUi() }
        filterAdvanced.setOnClickListener { selectedLevel = "Advanced"; applyFilters(); updateFilterUi() }

        chipBodyPart.setOnClickListener {
            selectedBodyPart = null
            applyFilters()
            updateFilterUi()
        }

        chipLevel.setOnClickListener {
            selectedLevel = null
            applyFilters()
            updateFilterUi()
        }

        edtSearchWorkout.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim().orEmpty()
                applyFilters()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        navHome.setOnClickListener {
            openScreen(Intent(this, HomeActivity::class.java), finishCurrent = true)
        }

        navWorkouts.setOnClickListener {
            selectBottomTab(BottomTab.WORKOUTS)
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

    private fun applyFilters() {
        val sourceWorkouts = if (selectedBodyPart == BODY_PART_PERSONAL) {
            personalWorkouts
        } else {
            allWorkouts
        }

        val filtered = WorkoutAutomationLogic.filterWorkouts(
            workouts = sourceWorkouts,
            selectedBodyPart = selectedBodyPart,
            selectedLevel = selectedLevel,
            searchQuery = searchQuery
        )

        recyclerAllWorkouts.adapter = AllWorkoutAdapter(filtered) { workout ->
            openWorkoutDetails(workout)
        }
        recyclerAllWorkouts.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
        txtEmptyAllWorkouts.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE

        txtWorkoutCount.text = "${filtered.size} workouts"
        txtWorkoutSectionTitle.text =
            if (selectedBodyPart == BODY_PART_PERSONAL) {
                getString(R.string.my_personal_workouts)
            } else if (selectedBodyPart == null && selectedLevel == null) {
                getString(R.string.all_workouts)
            } else {
                getString(R.string.filtered_workouts)
            }
    }

    private fun openWorkoutDetails(workout: Workout) {
        val intent = Intent(this, WorkoutDetailsActivity::class.java).apply {
            putExtra("workoutId", if (workout.id != 0) workout.id else workout.title.hashCode())
            putExtra("title", workout.title)
            putExtra("subtitle", workout.subtitle)
            putExtra("imageRes", workout.imageRes)
            putExtra("bodyPart", workout.bodyPart)
            putExtra("level", workout.level)
            putExtra("isCustom", workout.isCustom)
        }
        openScreen(intent)
    }

    private fun updateFilterUi() {
        chipBodyPart.visibility = if (selectedBodyPart == null) View.GONE else View.VISIBLE
        chipLevel.visibility = if (selectedLevel == null) View.GONE else View.VISIBLE

        if (selectedBodyPart != null) {
            chipBodyPart.text = "${selectedBodyPart} ×"
        }

        if (selectedLevel != null) {
            chipLevel.text = "${selectedLevel} ×"
        }

        val showChips = selectedBodyPart != null || selectedLevel != null
        filterScroll.visibility = if (showChips) View.VISIBLE else View.GONE

        updateChipStyles()
    }

    private fun imageResForCategory(category: String): Int {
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

    private fun updateChipStyles() {
        styleFilterChip(filterAllBody, selectedBodyPart == null)
        styleFilterChip(filterAbs, selectedBodyPart == "Abs")
        styleFilterChip(filterChest, selectedBodyPart == "Chest")
        styleFilterChip(filterShoulders, selectedBodyPart == "Shoulders")
        styleFilterChip(filterBack, selectedBodyPart == "Back")
        styleFilterChip(filterArms, selectedBodyPart == "Arms")
        styleFilterChip(filterLegs, selectedBodyPart == "Legs")
        styleFilterChip(filterPersonal, selectedBodyPart == BODY_PART_PERSONAL)

        styleFilterChip(filterAllLevel, selectedLevel == null)
        styleFilterChip(filterBeginner, selectedLevel == "Beginner")
        styleFilterChip(filterIntermediate, selectedLevel == "Intermediate")
        styleFilterChip(filterAdvanced, selectedLevel == "Advanced")
    }

    private fun styleFilterChip(view: TextView, selected: Boolean) {
        if (selected) {
            view.setBackgroundResource(R.drawable.bg_hero_badge)
            view.setTextColor(0xFF6F49F6.toInt())
        } else {
            view.setBackgroundResource(R.drawable.bg_hero_chip)
            view.setTextColor(0xFF6E6675.toInt())
        }
    }

    private fun selectBottomTab(tab: BottomTab) {
        val activeColor = 0xFF6F49F6.toInt()
        val inactiveColor = 0xFF8C8C96.toInt()

        setTabState(iconHome, labelHome, tab == BottomTab.HOME, activeColor, inactiveColor)
        setTabState(iconWorkouts, labelWorkouts, tab == BottomTab.WORKOUTS, activeColor, inactiveColor)
        setTabState(iconMyWorkouts, labelMyWorkouts, tab == BottomTab.MY, activeColor, inactiveColor)
        setTabState(iconProfile, labelProfile, tab == BottomTab.PROFILE, activeColor, inactiveColor)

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

    private enum class BottomTab {
        HOME, WORKOUTS, MY, PROFILE
    }

    data class Workout(
        val title: String,
        val subtitle: String,
        val imageRes: Int,
        val bodyPart: String,
        val level: String,
        val id: Int = 0,
        val imageUri: String? = null,
        val isCustom: Boolean = false
    )

    class AllWorkoutAdapter(
        private val items: List<Workout>,
        private val onClick: (Workout) -> Unit
    ) : RecyclerView.Adapter<AllWorkoutAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val txtWorkoutLevel: TextView = view.findViewById(R.id.txtWorkoutLevel)
            val imgWorkout: ImageView = view.findViewById(R.id.imgWorkout)
            val txtWorkoutTitle: TextView = view.findViewById(R.id.txtWorkoutTitle)
            val txtWorkoutSubtitle: TextView = view.findViewById(R.id.txtWorkoutSubtitle)
            val btnWorkoutStart: MaterialButton = view.findViewById(R.id.btnWorkoutStart)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_workout_grid, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.txtWorkoutLevel.text = item.level
            holder.imgWorkout.setImageResource(item.imageRes)
            holder.txtWorkoutTitle.text = item.title
            holder.txtWorkoutSubtitle.text = item.subtitle
            holder.itemView.setOnClickListener { onClick(item) }
            holder.btnWorkoutStart.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }

    companion object {
        private const val BODY_PART_PERSONAL = "My Personal Workouts"
    }

    class PersonalWorkoutAdapter(
        private val items: List<Workout>,
        private val onClick: (Workout) -> Unit
    ) : RecyclerView.Adapter<PersonalWorkoutAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val imgWorkout: ImageView = view.findViewById(R.id.imgWorkout)
            val txtWorkoutLevel: TextView = view.findViewById(R.id.txtWorkoutLevel)
            val txtWorkoutTitle: TextView = view.findViewById(R.id.txtWorkoutTitle)
            val txtWorkoutSubtitle: TextView = view.findViewById(R.id.txtWorkoutSubtitle)
            val btnWorkoutStart: MaterialButton = view.findViewById(R.id.btnWorkoutStart)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_workout_personal, parent, false)

            val params = RecyclerView.LayoutParams(
                (parent.resources.displayMetrics.widthPixels * 0.62f).toInt(),
                RecyclerView.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = 12
            view.layoutParams = params

            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            if (!item.imageUri.isNullOrBlank()) {
                holder.imgWorkout.setImageURI(android.net.Uri.parse(item.imageUri))
            } else {
                holder.imgWorkout.setImageResource(item.imageRes)
            }
            holder.txtWorkoutLevel.text = item.level
            holder.txtWorkoutTitle.text = item.title
            holder.txtWorkoutSubtitle.text = item.subtitle

            holder.itemView.setOnClickListener { onClick(item) }
            holder.btnWorkoutStart.setOnClickListener { onClick(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
