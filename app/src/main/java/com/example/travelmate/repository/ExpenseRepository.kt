package com.example.travelmate.repository

import com.example.travelmate.data.dao.ExpenseDao
import com.example.travelmate.data.model.Expense
import com.example.travelmate.data.model.TripBudget
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

// Expense data handling
class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    // Expense cloud path
    private fun expensesCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("expenses")

    // Budget cloud path
    private fun budgetsCollection(userId: String) =
        firestore.collection("users")
            .document(userId)
            .collection("tripBudgets")

    // Observe local expenses
    fun getExpenses(
        tripId: Int,
        userId: String
    ): Flow<List<Expense>> {

        return expenseDao.getExpenses(tripId, userId)
    }

    // Observe trip budget
    fun getBudget(
        tripId: Int,
        userId: String
    ): Flow<TripBudget?> {

        return expenseDao.getBudget(tripId, userId)
    }

    // Save expense locally
    suspend fun saveExpense(
        expense: Expense
    ): Boolean {

        expenseDao.saveExpense(expense)

        return try {

            // Upload expense data
            expensesCollection(expense.userId)
                .document(expense.expenseId)
                .set(
                    mapOf(
                        "expenseId" to expense.expenseId,
                        "tripId" to expense.tripId,
                        "userId" to expense.userId,
                        "amount" to expense.amount,
                        "description" to expense.description,
                        "category" to expense.category,
                        "expenseDate" to expense.expenseDate,
                        "createdAt" to expense.createdAt
                    )
                )
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Delete expense record
    suspend fun deleteExpense(
        expenseId: String,
        userId: String
    ): Boolean {

        expenseDao.deleteExpense(expenseId, userId)

        return try {

            // Remove cloud record
            expensesCollection(userId)
                .document(expenseId)
                .delete()
                .await()
            true

        } catch (e: Exception) {

            false
        }
    }

    // Save trip budget
    suspend fun saveBudget(
        budget: TripBudget
    ): Boolean {

        expenseDao.saveBudget(budget)

        return try {

            // Upload budget data
            budgetsCollection(budget.userId)
                .document(budget.tripId.toString())
                .set(
                    mapOf(
                        "tripId" to budget.tripId,
                        "userId" to budget.userId,
                        "budgetAmount" to budget.budgetAmount,
                        "updatedAt" to budget.updatedAt
                    )
                )
                .await()

            true

        } catch (e: Exception) {

            false
        }
    }

    // Sync cloud expenses
    suspend fun syncExpenses(
        tripId: Int,
        userId: String
    ) {

        // Fetch expense records
        val snapshot = expensesCollection(userId)
            .whereEqualTo("tripId", tripId)
            .get()
            .await()

        snapshot.documents.forEach { document ->

            // Map expense fields
            val expense = Expense(
                expenseId = document.getString("expenseId")
                    ?: document.id,
                tripId = (document.getLong("tripId") ?: return@forEach).toInt(),
                userId = document.getString("userId") ?: return@forEach,
                amount = document.getDouble("amount") ?: return@forEach,
                description = document.getString("description") ?: "",
                category = document.getString("category") ?: "Other",
                expenseDate = document.getString("expenseDate") ?: "",
                createdAt = document.getLong("createdAt") ?: 0L
            )

            // Check expense owner
            if (expense.userId == userId) {
                expenseDao.saveExpense(expense)
            }
        }

        // Fetch trip budget
        val budgetDocument = budgetsCollection(userId)
            .document(tripId.toString())
            .get()
            .await()

        if (budgetDocument.exists()) {

            // Map budget fields
            val budget = TripBudget(
                tripId = (budgetDocument.getLong("tripId")
                    ?: return).toInt(),
                userId = budgetDocument.getString("userId")
                    ?: return,
                budgetAmount = budgetDocument.getDouble("budgetAmount")
                    ?: return,
                updatedAt = budgetDocument.getLong("updatedAt") ?: 0L
            )

            // Check budget owner
            if (budget.userId == userId) {
                expenseDao.saveBudget(budget)
            }
        }
    }
}