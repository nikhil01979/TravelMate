package com.example.travelmate.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.travelmate.data.model.Expense
import com.example.travelmate.data.model.TripBudget
import kotlinx.coroutines.flow.Flow

// Expenses DAO
@Dao
interface ExpenseDao {

    // Observe expenses belonging to a trip and user
    @Query("""
        SELECT * FROM expenses
        WHERE tripId = :tripId
        AND userId = :userId
        ORDER BY expenseDate DESC, createdAt DESC
    """)
    fun getExpenses(
        tripId: Int,
        userId: String
    ): Flow<List<Expense>>

    // Insert or update an expense
    @Upsert
    suspend fun saveExpense(expense: Expense)

    // Delete an expense belonging to the specified user
    @Query("""
        DELETE FROM expenses
        WHERE expenseId = :expenseId
        AND userId = :userId
    """)
    suspend fun deleteExpense(
        expenseId: String,
        userId: String
    )

    // Retrieve one trip budget
    @Query("""
        SELECT * FROM trip_budgets
        WHERE tripId = :tripId
        AND userId = :userId
        LIMIT 1
    """)
    fun getBudget(
        tripId: Int,
        userId: String
    ): Flow<TripBudget?>

    // Insert or update a trip budget
    @Upsert
    suspend fun saveBudget(budget: TripBudget)

    // Delete a trip budget
    @Query("""
        DELETE FROM trip_budgets
        WHERE tripId = :tripId
        AND userId = :userId
    """)
    suspend fun deleteBudget(
        tripId: Int,
        userId: String
    )
}