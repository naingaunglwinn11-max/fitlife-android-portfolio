package com.fitlife.fitlife

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class ExpenseTrackerActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var txtBrand: TextView
    private lateinit var txtBudgetSubtitle: TextView
    private lateinit var txtExpenseTotal: TextView
    private lateinit var txtExpenseCount: TextView
    private lateinit var txtExpenseEmpty: TextView
    private lateinit var btnAddExpense: MaterialButton
    private lateinit var btnQuickGym: MaterialButton
    private lateinit var btnQuickSupplements: MaterialButton
    private lateinit var btnQuickGear: MaterialButton
    private lateinit var recyclerExpenses: RecyclerView
    private lateinit var expenseAdapter: ExpenseAdapter

    private val expenseEntries = mutableListOf<ExpenseEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        setContentView(R.layout.activity_expense_tracker)

        initViews()
        setupRecycler()
        setupActions()
    }

    override fun onStart() {
        super.onStart()
        loadExpenses()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        txtBrand = findViewById(R.id.txtBrand)
        txtBudgetSubtitle = findViewById(R.id.txtBudgetSubtitle)
        txtExpenseTotal = findViewById(R.id.txtExpenseTotal)
        txtExpenseCount = findViewById(R.id.txtExpenseCount)
        txtExpenseEmpty = findViewById(R.id.txtExpenseEmpty)
        btnAddExpense = findViewById(R.id.btnAddExpense)
        btnQuickGym = findViewById(R.id.btnQuickGym)
        btnQuickSupplements = findViewById(R.id.btnQuickSupplements)
        btnQuickGear = findViewById(R.id.btnQuickGear)
        recyclerExpenses = findViewById(R.id.recyclerExpenses)

        txtBrand.setBrandedSectionTitle(getString(R.string.profile_budget))
    }

    private fun setupRecycler() {
        expenseAdapter = ExpenseAdapter(
            items = expenseEntries,
            onDelete = { entry -> deleteExpense(entry) }
        )
        recyclerExpenses.layoutManager = LinearLayoutManager(this)
        recyclerExpenses.adapter = expenseAdapter
    }

    private fun setupActions() {
        btnBack.setOnClickListener {
            closeScreen()
        }
        btnAddExpense.setOnClickListener {
            showAddExpenseDialog()
        }
        btnQuickGym.setOnClickListener {
            showAddExpenseDialog(getString(R.string.profile_budget_quick_gym_entry))
        }
        btnQuickSupplements.setOnClickListener {
            showAddExpenseDialog(getString(R.string.profile_budget_quick_supplements_entry))
        }
        btnQuickGear.setOnClickListener {
            showAddExpenseDialog(getString(R.string.profile_budget_quick_gear_entry))
        }
    }

    private fun loadExpenses() {
        val userId = LocalAccountRepository.currentUserId() ?: run {
            expenseEntries.clear()
            expenseAdapter.notifyDataSetChanged()
            updateExpenseSummary()
            return
        }

        ExpenseRepository.fetchExpenses(
            userId = userId,
            onSuccess = { items ->
                expenseEntries.clear()
                expenseEntries.addAll(items)
                expenseAdapter.notifyDataSetChanged()
                updateExpenseSummary()
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_expense_load_failed))
            }
        )
    }

    private fun updateExpenseSummary() {
        txtBudgetSubtitle.text = if (expenseEntries.isEmpty()) {
            getString(R.string.profile_budget_subtitle)
        } else {
            val largest = expenseEntries.maxByOrNull { it.amount }
            if (largest == null) {
                getString(R.string.profile_budget_subtitle)
            } else {
                getString(
                    R.string.profile_budget_hint_format,
                    largest.title.lowercase(Locale.getDefault()),
                    NumberFormat.getCurrencyInstance().format(largest.amount)
                )
            }
        }

        txtExpenseCount.text = resources.getQuantityString(
            R.plurals.profile_budget_entry_count,
            expenseEntries.size,
            expenseEntries.size
        )

        if (expenseEntries.isEmpty()) {
            txtExpenseEmpty.visibility = android.view.View.VISIBLE
            recyclerExpenses.visibility = android.view.View.GONE
            txtExpenseTotal.text = getString(R.string.my_workouts_expense_total_empty)
            return
        }

        val total = expenseEntries.sumOf { it.amount }
        val currency = NumberFormat.getCurrencyInstance().format(total)
        txtExpenseTotal.text = getString(R.string.my_workouts_expense_total_format, currency)
        txtExpenseEmpty.visibility = android.view.View.GONE
        recyclerExpenses.visibility = android.view.View.VISIBLE
    }

    private fun showAddExpenseDialog(prefillTitle: String = "") {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_expense, null)
        val titleInput = dialogView.findViewById<android.widget.EditText>(R.id.inputExpenseTitle)
        val amountInput = dialogView.findViewById<android.widget.EditText>(R.id.inputExpenseAmount)
        titleInput.setText(prefillTitle)
        titleInput.setSelection(titleInput.text.length)

        AlertDialog.Builder(this)
            .setTitle(R.string.profile_budget_add_custom)
            .setView(dialogView)
            .setPositiveButton(R.string.done) { _, _ ->
                val title = titleInput.text.toString().trim()
                val amount = amountInput.text.toString().trim().toDoubleOrNull()
                when {
                    title.isBlank() -> showBanner(getString(R.string.my_workouts_expense_title_required))
                    amount == null || amount <= 0.0 -> showBanner(getString(R.string.my_workouts_expense_amount_required))
                    else -> saveExpense(title, amount)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun saveExpense(title: String, amount: Double) {
        val userId = LocalAccountRepository.currentUserId() ?: return
        val entry = ExpenseEntry(
            id = System.currentTimeMillis().toString(),
            title = title,
            amount = amount
        )

        ExpenseRepository.saveExpense(
            userId = userId,
            entry = entry,
            onSuccess = {
                expenseEntries.add(0, entry)
                expenseAdapter.notifyItemInserted(0)
                updateExpenseSummary()
                showBanner(getString(R.string.my_workouts_expense_saved))
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_expense_save_failed))
            }
        )
    }

    private fun deleteExpense(entry: ExpenseEntry) {
        val userId = LocalAccountRepository.currentUserId() ?: return
        ExpenseRepository.deleteExpense(
            userId = userId,
            expenseId = entry.id,
            onSuccess = {
                val index = expenseEntries.indexOfFirst { it.id == entry.id }
                if (index != -1) {
                    expenseEntries.removeAt(index)
                    expenseAdapter.notifyItemRemoved(index)
                }
                updateExpenseSummary()
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_expense_delete_failed))
            }
        )
    }

    private fun showBanner(message: String) {
        showTopBanner(message, durationMs = 3200L)
    }

    private class ExpenseAdapter(
        private val items: MutableList<ExpenseEntry>,
        private val onDelete: (ExpenseEntry) -> Unit
    ) : RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

        class ExpenseViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
            val title: TextView = itemView.findViewById(R.id.txtExpenseTitle)
            val amount: TextView = itemView.findViewById(R.id.txtExpenseAmount)
            val delete: ImageView = itemView.findViewById(R.id.btnDeleteExpense)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ExpenseViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_expense_entry, parent, false)
            return ExpenseViewHolder(view)
        }

        override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
            val item = items[position]
            holder.title.text = item.title
            holder.amount.text = NumberFormat.getCurrencyInstance().format(item.amount)
            holder.delete.setOnClickListener { onDelete(item) }
        }

        override fun getItemCount(): Int = items.size
    }
}
