package com.fitlife.fitlife

data class ExpenseEntry(
    val id: String,
    val title: String,
    val amount: Double
)

object ExpenseRepository {
    private val dao by lazy { FitLifeDatabase.instance.expenseDao() }

    fun fetchExpenses(
        userId: String,
        onSuccess: (List<ExpenseEntry>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.fetchForUser(userId).map {
                ExpenseEntry(
                    id = it.id,
                    title = it.title,
                    amount = it.amount
                )
            }
        }.onSuccess { onSuccess(it) }
            .onFailure { onFailure(it as Exception) }
    }

    fun saveExpense(
        userId: String,
        entry: ExpenseEntry,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.save(
                ExpenseEntity(
                    userId = userId,
                    id = entry.id,
                    title = entry.title,
                    amount = entry.amount
                )
            )
        }.onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }

    fun deleteExpense(
        userId: String,
        expenseId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching { dao.delete(userId, expenseId) }
            .onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }
}
