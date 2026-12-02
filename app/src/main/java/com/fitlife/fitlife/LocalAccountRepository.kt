package com.fitlife.fitlife

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

data class LocalUser(
    val uid: String,
    val email: String
)

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val height: String,
    val weight: String,
    val gender: String,
    val birthday: String,
    val createdAt: Long
)

object LocalAccountRepository {
    private const val PREFS = "fitlife_local_session"
    private const val KEY_SESSION_UID = "session_uid"

    private val prefs by lazy {
        FitLifeApp.appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }
    private val userDao by lazy { FitLifeDatabase.instance.userDao() }

    val currentUser: LocalUser?
        get() {
            val uid = prefs.getString(KEY_SESSION_UID, null) ?: return null
            val user = userDao.findById(uid) ?: return null
            return LocalUser(uid = user.uid, email = user.email)
        }

    fun currentUserId(): String? = currentUser?.uid

    fun isSignedIn(): Boolean = currentUser != null

    fun createAccount(
        name: String,
        email: String,
        password: String,
        height: String,
        weight: String,
        gender: String,
        birthday: String
    ): Result<UserProfile> {
        return runCatching {
            val normalizedEmail = email.trim().lowercase()
            if (userDao.findByEmail(normalizedEmail) != null) {
                throw IllegalStateException("An account with this email already exists.")
            }

            val user = UserEntity(
                uid = "local_${System.currentTimeMillis()}",
                email = normalizedEmail,
                passwordHash = hash(password),
                name = name,
                height = height,
                weight = weight,
                gender = gender,
                birthday = birthday,
                createdAt = System.currentTimeMillis()
            )

            userDao.insert(user)
            prefs.edit().putString(KEY_SESSION_UID, user.uid).apply()
            user.toProfile()
        }
    }

    fun signIn(email: String, password: String): Boolean {
        val user = userDao.findByEmail(email.trim().lowercase()) ?: return false
        if (user.passwordHash != hash(password)) return false
        prefs.edit().putString(KEY_SESSION_UID, user.uid).apply()
        return true
    }

    fun signOut() {
        prefs.edit().remove(KEY_SESSION_UID).apply()
    }

    fun currentProfile(): UserProfile? {
        val uid = prefs.getString(KEY_SESSION_UID, null) ?: return null
        return userDao.findById(uid)?.toProfile()
    }

    fun updateProfile(
        name: String,
        height: String,
        weight: String,
        gender: String,
        birthday: String
    ): Result<UserProfile> {
        return runCatching {
            val uid = prefs.getString(KEY_SESSION_UID, null)
                ?: throw IllegalStateException("No local user is signed in.")
            val existing = userDao.findById(uid)
                ?: throw IllegalStateException("No local user is signed in.")
            val updated = existing.copy(
                name = name,
                height = height,
                weight = weight,
                gender = gender,
                birthday = birthday
            )
            userDao.update(updated)
            updated.toProfile()
        }
    }

    fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return runCatching {
            val uid = prefs.getString(KEY_SESSION_UID, null)
                ?: throw IllegalStateException("No local user is signed in.")
            val existing = userDao.findById(uid)
                ?: throw IllegalStateException("No local user is signed in.")
            if (existing.passwordHash != hash(currentPassword)) {
                throw IllegalArgumentException("Current password is incorrect.")
            }
            userDao.update(existing.copy(passwordHash = hash(newPassword)))
        }
    }

    fun exportCurrentUserJson(): Result<String> {
        return runCatching {
            val uid = prefs.getString(KEY_SESSION_UID, null)
                ?: throw IllegalStateException("No local user is signed in.")
            val db = FitLifeDatabase.instance
            val user = userDao.findById(uid)
                ?: throw IllegalStateException("No local user is signed in.")
            JSONObject()
                .put("user", JSONObject()
                    .put("uid", user.uid)
                    .put("email", user.email)
                    .put("name", user.name)
                    .put("height", user.height)
                    .put("weight", user.weight)
                    .put("gender", user.gender)
                    .put("birthday", user.birthday)
                    .put("createdAt", user.createdAt))
                .put("customWorkouts", JSONArray(db.customWorkoutDao().fetchForUser(uid).map { it.workoutJson }))
                .put("plannedWorkouts", JSONArray(db.plannedWorkoutDao().fetchForUser(uid).map { it.plannedWorkoutJson }))
                .put("expenses", JSONArray(db.expenseDao().fetchForUser(uid).map {
                    JSONObject().put("id", it.id).put("title", it.title).put("amount", it.amount)
                }))
                .put("checklist", JSONArray(db.checklistStateDao().fetchForUser(uid).map {
                    JSONObject().put("label", it.label).put("isChecked", it.isChecked)
                }))
                .toString(2)
        }
    }

    fun deleteCurrentAccount(): Result<Unit> {
        return runCatching {
            val uid = prefs.getString(KEY_SESSION_UID, null)
                ?: throw IllegalStateException("No local user is signed in.")
            val db = FitLifeDatabase.instance
            db.customWorkoutDao().deleteForUser(uid)
            db.plannedWorkoutDao().deleteForUser(uid)
            db.expenseDao().deleteForUser(uid)
            db.checklistStateDao().deleteForUser(uid)
            userDao.deleteById(uid)
            prefs.edit().remove(KEY_SESSION_UID).apply()
        }
    }

    private fun UserEntity.toProfile(): UserProfile {
        return UserProfile(
            uid = uid,
            name = name,
            email = email,
            height = height,
            weight = weight,
            gender = gender,
            birthday = birthday,
            createdAt = createdAt
        )
    }

    private fun hash(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
