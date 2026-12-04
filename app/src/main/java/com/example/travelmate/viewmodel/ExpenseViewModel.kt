package com.example.travelmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelmate.data.database.TravelMateDatabase
import com.example.travelmate.data.model.Expense
import com.example.travelmate.data.model.TripBudget
import com.example.travelmate.repository.ExpenseRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// Expense screen state
data class ExpenseState(
    val expenses: List<Expense> = emptyList(),
    val budget: Double = 0.0,
    val totalSpent: Double = 0.0,
    val remainingBudget: Double = 0.0,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = false
)

// Expense screen logic
class ExpenseViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Firebase authentication
    private val auth = FirebaseAuth.getInstance()

    // Local database access
    private val database =
        TravelMateDatabase.getDatabase(application)

    // Expense repository
    private val repository = ExpenseRepository(
        database.expenseDao()
    )

    // Mutable screen state
    private val _state = MutableStateFlow(ExpenseState())

    // Read-only screen state
    val state: StateFlow<ExpenseState> = _state.asStateFlow()

    // Active data collectors
    private var expensesJob: Job? = null
    private var budgetJob: Job? = null

    // Selected trip
    private var currentTripId: Int? = null

    // Get authenticated user
    private fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Load trip data
    fun loadTripData(tripId: Int) {

        val userId = currentUserId()

        if (userId == null) {

            expensesJob?.cancel()
            budgetJob?.cancel()

            _state.value = ExpenseState(
                errorMessage = "Please log in to manage expenses."
            )

            return
        }

        if (currentTripId == tripId &&
            expensesJob?.isActive == true
        ) {
            return
        }

        currentTripId = tripId

        expensesJob?.cancel()
        budgetJob?.cancel()

        _state.value = _state.value.copy(
            isLoading = true,
            errorMessage = null
        )

        // Sync cloud data
        viewModelScope.launch {

            try {
                repository.syncExpenses(tripId, userId)
            } catch (e: Exception) {
                // Keep offline data
            }
        }

        // Observe expenses
        expensesJob = viewModelScope.launch {

            repository.getExpenses(tripId, userId)
                .collect { expenses ->

                    val total = expenses.sumOf { it.amount }

                    _state.value = _state.value.copy(
                        expenses = expenses,
                        totalSpent = total,
                        remainingBudget =
                            _state.value.budget - total,
                        isLoading = false
                    )
                }
        }

        // Observe budget
        budgetJob = viewModelScope.launch {

            repository.getBudget(tripId, userId)
                .collect { budget ->

                    val amount = budget?.budgetAmount ?: 0.0

                    _state.value = _state.value.copy(
                        budget = amount,
                        remainingBudget =
                            amount - _state.value.totalSpent
                    )
                }
        }
    }

    // Add or edit expense
    fun saveExpense(
        amountText: String,
        description: String,
        category: String,
        expenseDate: String,
        existingExpense: Expense? = null
    ) {

        val userId = currentUserId()
        val tripId = currentTripId

        if (userId == null || tripId == null) {
            showError("Please log in and select a trip.")
            return
        }

        // Parse expense amount
        val amount = amountText.toDoubleOrNull()

        if (amount == null || !amount.isFinite() || amount <= 0.0) {
            showError("Enter a valid amount greater than zero.")
            return
        }

        // Check description
        if (description.isBlank()) {
            showError("Please enter an expense description.")
            return
        }

        // Check category
        if (category.isBlank()) {
            showError("Please select an expense category.")
            return
        }

        // Validate expense date
        if (!isValidDate(expenseDate)) {
            showError("Enter a valid date in YYYY-MM-DD format.")
            return
        }

        // Verify expense ownership
        if (existingExpense != null &&
            (existingExpense.userId != userId ||
                    existingExpense.tripId != tripId)
        ) {
            showError("You cannot modify this expense.")
            return
        }

        // Create expense record
        val expense = Expense(
            expenseId = existingExpense?.expenseId
                ?: UUID.randomUUID().toString(),
            tripId = tripId,
            userId = userId,
            amount = amount,
            description = description.trim(),
            category = category,
            expenseDate = expenseDate,
            createdAt = existingExpense?.createdAt
                ?: System.currentTimeMillis()
        )

        // Save expense data
        viewModelScope.launch {

            val synced = repository.saveExpense(expense)

            showSuccess(
                if (synced) {
                    "Expense saved successfully."
                } else {
                    "Expense saved locally. Cloud synchronisation is pending."
                }
            )
        }
    }

    // Remove an expense
    fun deleteExpense(expense: Expense) {

        val userId = currentUserId()
        val tripId = currentTripId

        if (userId == null ||
            tripId == null ||
            expense.userId != userId ||
            expense.tripId != tripId
        ) {
            showError("You cannot delete this expense.")
            return
        }

        // Delete expense data
        viewModelScope.launch {

            val synced = repository.deleteExpense(
                expense.expenseId,
                userId
            )

            showSuccess(
                if (synced) {
                    "Expense deleted successfully."
                } else {
                    "Expense deleted locally. Cloud synchronisation is pending."
                }
            )
        }
    }

    // Update trip budget
    fun saveBudget(amountText: String) {

        val userId = currentUserId()
        val tripId = currentTripId

        if (userId == null || tripId == null) {
            showError("Please log in and select a trip.")
            return
        }

        // Parse budget amount
        val amount = amountText.toDoubleOrNull()

        if (amount == null || !amount.isFinite() || amount <= 0.0) {
            showError("Enter a valid budget greater than zero.")
            return
        }

        // Save budget data
        viewModelScope.launch {

            val budget = TripBudget(
                tripId = tripId,
                userId = userId,
                budgetAmount = amount
            )

            val synced = repository.saveBudget(budget)

            showSuccess(
                if (synced) {
                    "Trip budget saved successfully."
                } else {
                    "Budget saved locally. Cloud synchronisation is pending."
                }
            )
        }
    }

    // Check date format
    private fun isValidDate(value: String): Boolean {
        return try {
            val format = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )
            format.isLenient = false

            val date = format.parse(value)

            date != null &&
                    format.format(date) == value

        } catch (e: Exception) {

            false
        }
    }

    // Display error message
    private fun showError(message: String) {
        _state.value = _state.value.copy(
            errorMessage = message,
            successMessage = null
        )
    }

    // Display success message
    private fun showSuccess(message: String) {
        _state.value = _state.value.copy(
            successMessage = message,
            errorMessage = null
        )
    }

    // Clear screen messages
    fun clearMessages() {
        _state.value = _state.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // Clean active collectors
    override fun onCleared() {
        super.onCleared()
        expensesJob?.cancel()
        budgetJob?.cancel()
    }
}