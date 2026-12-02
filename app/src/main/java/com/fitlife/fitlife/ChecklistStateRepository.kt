package com.fitlife.fitlife

object ChecklistStateRepository {
    private val dao by lazy { FitLifeDatabase.instance.checklistStateDao() }

    fun fetchState(
        userId: String,
        onSuccess: (Map<String, Boolean>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.fetchForUser(userId).associate { it.label to it.isChecked }
        }.onSuccess { onSuccess(it) }
            .onFailure { onFailure(it as Exception) }
    }

    fun saveItemState(
        userId: String,
        label: String,
        isChecked: Boolean,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.save(
                ChecklistStateEntity(
                    userId = userId,
                    label = label,
                    isChecked = isChecked
                )
            )
        }.onFailure { onFailure(it as Exception) }
    }
}
