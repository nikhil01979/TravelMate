package com.example.travelmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelmate.data.model.Expense
import com.example.travelmate.data.model.Trip
import com.example.travelmate.viewmodel.ExpenseViewModel
import java.util.Locale

// App colors
private val ExpenseNavy = Color(0xFF062B68)
private val ExpenseOrange = Color(0xFFFF7900)
private val ExpenseGray = Color(0xFF718096)

// Expense Categories
private val expenseCategories = listOf(
    "Food",
    "Transport",
    "Accommodation",
    "Shopping",
    "Entertainment",
    "Sightseeing",
    "Other"
)

// Main expense management screen
@Composable
fun ExpenseScreen(
    trips: List<Trip>,
    onBackClick: () -> Unit,
    expenseViewModel: ExpenseViewModel = viewModel()
) {

    // Observe expense screen state
    val state by expenseViewModel.state.collectAsStateWithLifecycle()

    // Track selected trip
    var selectedTripId by remember {
        mutableStateOf<Int?>(null)
    }

    // Track expense dialog
    var showExpenseDialog by remember {
        mutableStateOf(false)
    }

    // Track budget dialog
    var showBudgetDialog by remember {
        mutableStateOf(false)
    }

    // Track edited expense
    var editingExpense by remember {
        mutableStateOf<Expense?>(null)
    }

    // Find selected trip
    val selectedTrip = trips.firstOrNull {
        it.tripId == selectedTripId
    }

    // Select the first available trip
    LaunchedEffect(trips) {
        if (selectedTripId == null && trips.isNotEmpty()) {
            selectedTripId = trips.first().tripId
        }
    }

    // Load expenses for the selected trip
    LaunchedEffect(selectedTripId) {
        selectedTripId?.let {
            expenseViewModel.loadTripData(it)
        }
    }

    // Main screen container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White,
                        Color(0xFFF0F7FF)
                    )
                )
            )
    ) {

        // Arrange screen content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // Return to previous screen
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = ExpenseNavy
                    )
                }

                // Display screen title
                Text(
                    "Expense Management",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )
            }

            Spacer(Modifier.height(12.dp))

            // Trip selection
            Text(
                "Select Travel Plan",
                fontWeight = FontWeight.SemiBold,
                color = ExpenseNavy
            )

            // Handle empty trip list
            if (trips.isEmpty()) {

                Text(
                    "Create a travel plan before managing expenses.",
                    color = ExpenseGray,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

            } else {

                // Track dropdown visibility
                var expanded by remember {
                    mutableStateOf(false)
                }

                // Display trip selector
                Box {

                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            selectedTrip?.tripName ?: "Select a trip"
                        )
                    }

                    // Show available trips
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {

                        trips.forEach { trip ->

                            // Select a trip
                            DropdownMenuItem(
                                text = {
                                    Text(trip.tripName)
                                },
                                onClick = {
                                    selectedTripId = trip.tripId
                                    expanded = false
                                    expenseViewModel.clearMessages()
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Budget summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF0F7FF)
                    ),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {

                    // Arrange budget details
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        // Display budget heading
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = ExpenseNavy
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                "Trip Budget Summary",
                                fontWeight = FontWeight.Bold,
                                color = ExpenseNavy
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Show total budget
                        SummaryRow(
                            "Total Budget",
                            state.budget
                        )

                        // Show total spending
                        SummaryRow(
                            "Total Spent",
                            state.totalSpent
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        // Calculate remaining budget
                        Text(
                            "Remaining Budget: ${formatAmount(state.remainingBudget)}",
                            fontWeight = FontWeight.Bold,
                            color = if (state.remainingBudget < 0) {
                                Color.Red
                            } else {
                                ExpenseNavy
                            }
                        )

                        Spacer(Modifier.height(12.dp))

                        // Open budget settings
                        Button(
                            onClick = {
                                showBudgetDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ExpenseNavy
                            )
                        ) {
                            Text("Set / Update Budget")
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Expense heading and add button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Travel Expenses",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ExpenseNavy
                    )

                    // Open expense form
                    Button(
                        onClick = {
                            editingExpense = null
                            showExpenseDialog = true
                            expenseViewModel.clearMessages()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExpenseOrange
                        )
                    ) {
                        Text("Add Expense")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Category summary
                Text(
                    "Category-wise Summary",
                    fontWeight = FontWeight.SemiBold,
                    color = ExpenseNavy
                )

                // Calculate category totals
                val categoryTotals = state.expenses
                    .groupBy { it.category }
                    .mapValues { entry ->
                        entry.value.sumOf { it.amount }
                    }

                // Handle empty categories
                if (categoryTotals.isEmpty()) {

                    Text(
                        "No category expenses recorded.",
                        color = ExpenseGray,
                        style = MaterialTheme.typography.bodySmall
                    )

                } else {

                    // Display category totals
                    categoryTotals.forEach { (category, total) ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(category)

                            Text(
                                formatAmount(total),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                HorizontalDivider()

                Spacer(Modifier.height(8.dp))

                // Expense history
                Text(
                    "Expense History",
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )

                // Show loading indicator
                if (state.isLoading) {

                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    )
                }

                // Display expense records
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // Handle empty expense list
                    if (state.expenses.isEmpty()) {

                        item {
                            Text(
                                "No expenses added yet.",
                                color = ExpenseGray,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Display individual expenses
                    items(
                        items = state.expenses,
                        key = { it.expenseId }
                    ) { expense ->

                        ExpenseCard(
                            expense = expense,
                            onEdit = {
                                editingExpense = expense
                                showExpenseDialog = true
                                expenseViewModel.clearMessages()
                            },
                            onDelete = {
                                expenseViewModel.deleteExpense(expense)
                            }
                        )
                    }
                }
            }

            // Feedback messages
            state.errorMessage?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }

            // Display success feedback
            state.successMessage?.let {
                Text(
                    it,
                    color = Color(0xFF16803C),
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }
    }

    // Add or edit expense dialog
    if (showExpenseDialog) {

        ExpenseDialog(
            existingExpense = editingExpense,
            onDismiss = {
                showExpenseDialog = false
                editingExpense = null
            },
            onSave = { amount, description, category, date ->

                // Save expense details
                expenseViewModel.saveExpense(
                    amount,
                    description,
                    category,
                    date,
                    editingExpense
                )

                showExpenseDialog = false
                editingExpense = null
            }
        )
    }

    // Budget dialog
    if (showBudgetDialog) {

        BudgetDialog(
            currentBudget = state.budget,
            onDismiss = {
                showBudgetDialog = false
            },
            onSave = { amount ->

                // Save updated budget
                expenseViewModel.saveBudget(amount)
                showBudgetDialog = false
            }
        )
    }
}

// Budget and spending summary row
@Composable
private fun SummaryRow(
    label: String,
    amount: Double
) {

    // Arrange summary values
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(label)

        // Display formatted amount
        Text(
            formatAmount(amount),
            fontWeight = FontWeight.SemiBold
        )
    }
}

// Individual expense card
@Composable
private fun ExpenseCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    // Display expense card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        // Arrange expense details
        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            // Show expense summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    expense.description,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )

                Text(
                    formatAmount(expense.amount),
                    fontWeight = FontWeight.Bold,
                    color = ExpenseOrange
                )
            }

            Spacer(Modifier.height(5.dp))

            // Display expense category
            Text(
                "Category: ${expense.category}",
                color = ExpenseGray
            )

            // Display expense date
            Text(
                "Date: ${expense.expenseDate}",
                color = ExpenseGray
            )

            // Provide expense actions
            Row {

                // Edit expense details
                TextButton(onClick = onEdit) {

                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null
                    )

                    Text("Edit")
                }

                // Delete expense record
                TextButton(onClick = onDelete) {

                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color.Red
                    )

                    Text(
                        "Delete",
                        color = Color.Red
                    )
                }
            }
        }
    }
}

// Add or edit expense dialog
@Composable
private fun ExpenseDialog(
    existingExpense: Expense?,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String
    ) -> Unit
) {

    // Initialise expense amount
    var amount by remember(existingExpense) {
        mutableStateOf(
            existingExpense?.amount?.toString() ?: ""
        )
    }

    // Initialise description
    var description by remember(existingExpense) {
        mutableStateOf(existingExpense?.description ?: "")
    }

    // Initialise category
    var category by remember(existingExpense) {
        mutableStateOf(existingExpense?.category ?: "Food")
    }

    // Initialise expense date
    var date by remember(existingExpense) {
        mutableStateOf(existingExpense?.expenseDate ?: "")
    }

    // Track dropdown visibility
    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    // Display expense dialog
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existingExpense == null) {
                    "Add Expense"
                } else {
                    "Edit Expense"
                }
            )
        },
        text = {

            // Arrange input fields
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Enter expense amount
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    placeholder = { Text("Enter amount") },
                    singleLine = true
                )

                // Enter expense description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    singleLine = true
                )

                // Select expense category
                Box {

                    OutlinedButton(
                        onClick = {
                            categoryExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Category: $category")
                    }

                    // Show category options
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {

                        expenseCategories.forEach { item ->

                            // Select category item
                            DropdownMenuItem(
                                text = {
                                    Text(item)
                                },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Enter expense date
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = {
                        Text("Date (YYYY-MM-DD)")
                    },
                    singleLine = true
                )
            }
        },
        confirmButton = {

            // Save expense details
            Button(
                onClick = {
                    onSave(
                        amount,
                        description,
                        category,
                        date
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {

            // Cancel dialog
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Trip budget dialog
@Composable
private fun BudgetDialog(
    currentBudget: Double,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {

    // Initialise budget value
    var amount by remember(currentBudget) {
        mutableStateOf(
            if (currentBudget > 0) {
                currentBudget.toString()
            } else {
                ""
            }
        )
    }

    // Display budget dialog
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Set Trip Budget")
        },
        text = {

            // Budget input field
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = {
                    Text("Budget Amount")
                },
                placeholder = {
                    Text("Enter trip budget")
                },
                singleLine = true
            )
        },
        confirmButton = {

            // Save entered budget
            Button(
                onClick = {
                    onSave(amount)
                }
            ) {
                Text("Save Budget")
            }
        },
        dismissButton = {

            // Close budget dialog
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Format monetary values
private fun formatAmount(amount: Double): String {

    return String.format(
        Locale.getDefault(),
        "%.2f",
        amount
    )
}

// Expense Screen Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "TravelMate Expense Management Preview"
)
@Composable
fun ExpenseScreenPreview() {

    // Apply app theme
    MaterialTheme {
        ExpensePreviewContent()
    }
}

// Preview-only content
@Composable
private fun ExpensePreviewContent() {

    // Sample expense data
    val sampleExpenses = listOf(
        Expense(
            expenseId = "expense_1",
            tripId = 1,
            userId = "preview_user",
            amount = 850.0,
            description = "Restaurant lunch",
            category = "Food",
            expenseDate = "2026-12-01"
        ),
        Expense(
            expenseId = "expense_2",
            tripId = 1,
            userId = "preview_user",
            amount = 450.0,
            description = "Local taxi",
            category = "Transport",
            expenseDate = "2026-12-01"
        ),
        Expense(
            expenseId = "expense_3",
            tripId = 1,
            userId = "preview_user",
            amount = 2500.0,
            description = "Hotel booking",
            category = "Accommodation",
            expenseDate = "2026-12-02"
        )
    )

    // Sample budget values
    val sampleBudget = 10000.0
    val sampleTotalSpent = sampleExpenses.sumOf { it.amount }
    val sampleRemaining = sampleBudget - sampleTotalSpent

    // Calculate category totals
    val categoryTotals = sampleExpenses
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { it.amount }
        }

    // Main preview container
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White,
                        Color(0xFFF0F7FF)
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // Preview header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = {}) {

                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = ExpenseNavy
                    )
                }

                Text(
                    "Expense Management",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )
            }

            Spacer(Modifier.height(12.dp))

            // Sample trip selection
            Text(
                "Select Travel Plan",
                fontWeight = FontWeight.SemiBold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(6.dp))

            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Paris Holiday")
            }

            Spacer(Modifier.height(16.dp))

            // Budget summary card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0F7FF)
                ),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = ExpenseNavy
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Trip Budget Summary",
                            fontWeight = FontWeight.Bold,
                            color = ExpenseNavy
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    SummaryRow(
                        "Total Budget",
                        sampleBudget
                    )

                    SummaryRow(
                        "Total Spent",
                        sampleTotalSpent
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Text(
                        "Remaining Budget: ${formatAmount(sampleRemaining)}",
                        fontWeight = FontWeight.Bold,
                        color = ExpenseNavy
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExpenseNavy
                        )
                    ) {
                        Text("Set / Update Budget")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Expense section heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Travel Expenses",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )

                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseOrange
                    )
                ) {
                    Text("Add Expense")
                }
            }

            Spacer(Modifier.height(10.dp))

            // Category-wise summary
            Text(
                "Category-wise Summary",
                fontWeight = FontWeight.SemiBold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(6.dp))

            categoryTotals.forEach { (category, total) ->

                // Display category total
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(category)

                    Text(
                        formatAmount(total),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            HorizontalDivider()

            Spacer(Modifier.height(8.dp))

            // Expense history heading
            Text(
                "Expense History",
                fontWeight = FontWeight.Bold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(8.dp))

            // Display sample expenses
            sampleExpenses.forEach { expense ->

                ExpenseCard(
                    expense = expense,
                    onEdit = {},
                    onDelete = {}
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}