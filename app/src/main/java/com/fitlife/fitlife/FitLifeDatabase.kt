package com.fitlife.fitlife

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val passwordHash: String,
    val name: String,
    val height: String,
    val weight: String,
    val gender: String,
    val birthday: String,
    val createdAt: Long
)

@Entity(tableName = "custom_workouts", primaryKeys = ["userId", "workoutId"])
data class CustomWorkoutEntity(
    val userId: String,
    val workoutId: Int,
    val workoutJson: String
)

@Entity(tableName = "planned_workouts", primaryKeys = ["userId", "planId"])
data class PlannedWorkoutEntity(
    val userId: String,
    val planId: String,
    val scheduledDay: String,
    val reminderTime: String,
    val plannedWorkoutJson: String
)

@Entity(tableName = "expenses", primaryKeys = ["userId", "id"])
data class ExpenseEntity(
    val userId: String,
    val id: String,
    val title: String,
    val amount: Double
)

@Entity(tableName = "checklist_state", primaryKeys = ["userId", "label"])
data class ChecklistStateEntity(
    val userId: String,
    val label: String,
    val isChecked: Boolean
)

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun update(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun findById(uid: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun fetchAll(): List<UserEntity>

    @Query("DELETE FROM users WHERE uid = :uid")
    fun deleteById(uid: String)
}

@Dao
interface CustomWorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(entity: CustomWorkoutEntity)

    @Query("DELETE FROM custom_workouts WHERE userId = :userId AND workoutId = :workoutId")
    fun delete(userId: String, workoutId: Int)

    @Query("DELETE FROM custom_workouts WHERE userId = :userId")
    fun deleteForUser(userId: String)

    @Query("SELECT * FROM custom_workouts WHERE userId = :userId ORDER BY workoutId DESC")
    fun fetchForUser(userId: String): List<CustomWorkoutEntity>

    @Query("SELECT * FROM custom_workouts ORDER BY userId ASC, workoutId DESC")
    fun fetchAll(): List<CustomWorkoutEntity>
}

@Dao
interface PlannedWorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(entity: PlannedWorkoutEntity)

    @Query("DELETE FROM planned_workouts WHERE userId = :userId AND planId = :planId")
    fun delete(userId: String, planId: String)

    @Query("DELETE FROM planned_workouts WHERE userId = :userId")
    fun deleteForUser(userId: String)

    @Query("SELECT * FROM planned_workouts WHERE userId = :userId")
    fun fetchForUser(userId: String): List<PlannedWorkoutEntity>

    @Query("SELECT * FROM planned_workouts ORDER BY userId ASC, scheduledDay ASC, reminderTime ASC")
    fun fetchAll(): List<PlannedWorkoutEntity>

}

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(entity: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE userId = :userId AND id = :id")
    fun delete(userId: String, id: String)

    @Query("DELETE FROM expenses WHERE userId = :userId")
    fun deleteForUser(userId: String)

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY id DESC")
    fun fetchForUser(userId: String): List<ExpenseEntity>

    @Query("SELECT * FROM expenses ORDER BY userId ASC, id DESC")
    fun fetchAll(): List<ExpenseEntity>

}

@Dao
interface ChecklistStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun save(entity: ChecklistStateEntity)

    @Query("DELETE FROM checklist_state WHERE userId = :userId AND label = :label")
    fun delete(userId: String, label: String)

    @Query("DELETE FROM checklist_state WHERE userId = :userId")
    fun deleteForUser(userId: String)

    @Query("SELECT * FROM checklist_state WHERE userId = :userId")
    fun fetchForUser(userId: String): List<ChecklistStateEntity>

    @Query("SELECT * FROM checklist_state ORDER BY userId ASC, label ASC")
    fun fetchAll(): List<ChecklistStateEntity>

}

@Database(
    entities = [
        UserEntity::class,
        CustomWorkoutEntity::class,
        PlannedWorkoutEntity::class,
        ExpenseEntity::class,
        ChecklistStateEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitLifeDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun customWorkoutDao(): CustomWorkoutDao
    abstract fun plannedWorkoutDao(): PlannedWorkoutDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun checklistStateDao(): ChecklistStateDao

    companion object {
        val instance: FitLifeDatabase by lazy {
            Room.databaseBuilder(
                FitLifeApp.appContext,
                FitLifeDatabase::class.java,
                "fitlife.db"
            )
                .fallbackToDestructiveMigration()
                .allowMainThreadQueries()
                .build()
        }
    }
}
