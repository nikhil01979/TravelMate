package com.example.travelmate.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.ui.unit.sp

// Screen colors
private val ExpenseNavy = Color(0xFF173B68)
private val ExpenseOrange = Color(0xFFFF8A35)
private val ExpenseGray = Color(0xFF718096)
private val ScreenBg = Color(0xFFF6F8FB)

// Expense categories
private val expenseCategories = listOf(
    "Food", "Transport", "Accommodation",
    "Shopping", "Entertainment", "Sightseeing", "Other"
)

// Expense screen
@Composable
fun ExpenseScreen(
    trips: List<Trip>,
    onBackClick: () -> Unit,
    expenseViewModel: ExpenseViewModel = viewModel()
) {
    // Observe screen state
    val state by expenseViewModel.state.collectAsStateWithLifecycle()

    // Dialog visibility
    var selectedTripId by remember { mutableStateOf<Int?>(null) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }

    // Selected travel plan
    val selectedTrip = trips.firstOrNull { it.tripId == selectedTripId }

    // Set default trip
    LaunchedEffect(trips) {
        if (selectedTripId == null && trips.isNotEmpty()) {
            selectedTripId = trips.first().tripId
        }
    }

    // Load trip expenses
    LaunchedEffect(selectedTripId) {
        selectedTripId?.let { expenseViewModel.loadTripData(it) }
    }

    // Main screen layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Screen header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                "Expense Management",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ExpenseNavy
            )
        }

        Spacer(Modifier.height(8.dp))

        // Error message
        state.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            )
        }

        // Success message
        state.successMessage?.let { message ->
            Text(
                text = message,
                color = Color(0xFF16803C),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            )
        }

        Spacer(Modifier.height(8.dp))

        if (trips.isEmpty()) {
            // Empty trip message
            Text(
                "Create a travel plan before managing expenses.",
                color = ExpenseGray,
                modifier = Modifier.padding(12.dp)
            )
        } else {
            // Dropdown visibility
            var expanded by remember { mutableStateOf(false) }

            Text(
                "Select Travel Plan",
                fontWeight = FontWeight.SemiBold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(6.dp))

            // Trip selection
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(selectedTrip?.tripName ?: "Select a trip")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    trips.forEach { trip ->
                        DropdownMenuItem(
                            text = { Text(trip.tripName) },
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
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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

                    SummaryRow("Total Budget", state.budget)
                    SummaryRow("Total Spent", state.totalSpent)

                    HorizontalDivider(Modifier.padding(vertical = 10.dp))

                    // Remaining amount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Remaining Budget",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            formatAmount(state.remainingBudget),
                            fontWeight = FontWeight.Bold,
                            color = if (state.remainingBudget < 0)
                                Color.Red else ExpenseNavy
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Update budget
                    Button(
                        onClick = { showBudgetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ExpenseNavy
                        )
                    ) {
                        Text("Set / Update Budget")
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Expense heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Travel Expenses",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )

                // Add expense
                Button(
                    onClick = {
                        editingExpense = null
                        showExpenseDialog = true
                        expenseViewModel.clearMessages()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ExpenseOrange
                    )
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Category summary
            Text(
                "Category-wise Summary",
                fontWeight = FontWeight.SemiBold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(6.dp))

            // Calculate category totals
            val categoryTotals = state.expenses
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Column(Modifier.padding(12.dp)) {
                    if (categoryTotals.isEmpty()) {
                        // Empty category message
                        Text(
                            "No category expenses recorded.",
                            color = ExpenseGray
                        )
                    } else {
                        // Display category totals
                        categoryTotals.forEach { (category, total) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(category, color = ExpenseGray)
                                Text(
                                    formatAmount(total),
                                    fontWeight = FontWeight.SemiBold,
                                    color = ExpenseNavy
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Expense history
            Text(
                "Expense History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ExpenseNavy
            )

            Spacer(Modifier.height(8.dp))

            // Loading indicator
            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Expense list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.expenses.isEmpty()) {
                    // Empty expense message
                    Text(
                        "No expenses added yet.",
                        color = ExpenseGray,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    // Display expense cards
                    state.expenses.forEach { expense ->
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
        }

    }

    // Expense dialog
    if (showExpenseDialog) {
        ExpenseDialog(
            existingExpense = editingExpense,
            onDismiss = {
                showExpenseDialog = false
                editingExpense = null
            },
            onSave = { amount, description, category, date ->
                expenseViewModel.saveExpense(
                    amount, description, category, date, editingExpense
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
            onDismiss = { showBudgetDialog = false },
            onSave = { amount ->
                expenseViewModel.saveBudget(amount)
                showBudgetDialog = false
            }
        )
    }
}

// Summary information
@Composable
private fun SummaryRow(label: String, amount: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = ExpenseGray)
        Text(
            formatAmount(amount),
            fontWeight = FontWeight.SemiBold,
            color = ExpenseNavy
        )
    }
}

// Expense information card
@Composable
private fun ExpenseCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 9.dp
            ),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Expense details
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = expense.description,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ExpenseNavy
                    )

                    Text(
                        text = expense.category,
                        fontSize = 11.sp,
                        color = ExpenseGray
                    )
                }

                Text(
                    text = formatAmount(expense.amount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseOrange
                )
            }

            // Expense actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = ExpenseGray,
                    modifier = Modifier.size(14.dp)
                )

                Spacer(Modifier.width(5.dp))

                Text(
                    text = expense.expenseDate,
                    fontSize = 11.sp,
                    color = ExpenseGray
                )

                Spacer(Modifier.weight(1f))

                // Edit expense
                TextButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(
                        horizontal = 6.dp,
                        vertical = 0.dp
                    )
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = ExpenseNavy
                    )
                    Spacer(Modifier.width(3.dp))
                    Text("Edit", fontSize = 12.sp, color = ExpenseNavy)
                }

                // Delete expense
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(
                        horizontal = 6.dp,
                        vertical = 0.dp
                    )
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = Color(0xFFD9534F)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text("Delete", fontSize = 12.sp, color = Color(0xFFD9534F))
                }
            }
        }
    }
}

// Expense entry dialog
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDialog(
    existingExpense: Expense?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    // Existing expense values
    var amount by remember(existingExpense) {
        mutableStateOf(existingExpense?.amount?.toString() ?: "")
    }
    var description by remember(existingExpense) {
        mutableStateOf(existingExpense?.description ?: "")
    }
    var category by remember(existingExpense) {
        mutableStateOf(existingExpense?.category ?: "Food")
    }
    var date by remember(existingExpense) {
        mutableStateOf(existingExpense?.expenseDate ?: "")
    }

    // Dialog visibility
    var categoryExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Date picker state
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = date.toDateMillisOrNull()
    )

    // Expense form
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White,
        title = {
            Column {
                Text(
                    text = if (existingExpense == null) "Add Expense" else "Edit Expense",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )
                Text(
                    text = "Enter your expense details",
                    fontSize = 12.sp,
                    color = ExpenseGray
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Amount input
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    placeholder = { Text("Enter amount") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Description input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Enter description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                // Category selection
                Box {
                    OutlinedButton(
                        onClick = { categoryExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFBDBDBD)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ExpenseNavy
                        )
                    ) {
                        Text(
                            text = "Category: $category",
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Select category"
                        )
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        expenseCategories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Expense date
                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Expense Date") },
                    placeholder = { Text("Select date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Select date",
                                tint = ExpenseNavy
                            )
                        }
                    }
                )
            }
        },
        confirmButton = {
            // Save expense
            Button(
                onClick = {
                    onSave(amount, description, category, date)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ExpenseNavy
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ExpenseGray)
            }
        }
    )

    // Date picker dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            date = formatPickerDate(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = { Text("Select Expense Date") }
            )
        }
    }
}

// Format selected date
private fun formatPickerDate(millis: Long): String {
    val formatter = java.text.SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }

    return formatter.format(java.util.Date(millis))
}

// Parse stored date
private fun String.toDateMillisOrNull(): Long? {
    if (isBlank()) return null

    return try {
        val formatter = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            isLenient = false
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }

        formatter.parse(this)?.time
    } catch (e: Exception) {
        null
    }
}

// Budget entry dialog
@Composable
private fun BudgetDialog(
    currentBudget: Double,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    // Current budget value
    var amount by remember(currentBudget) {
        mutableStateOf(
            if (currentBudget > 0) currentBudget.toString() else ""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Trip Budget") },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Budget Amount") },
                placeholder = { Text("Enter trip budget") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(amount) }) {
                Text("Save Budget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Format expense amount
private fun formatAmount(amount: Double): String =
    String.format(Locale.getDefault(), "%.2f", amount)

// Expense screen preview
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ExpenseScreenPreview() {
    MaterialTheme {
        ExpensePreviewContent()
    }
}

// Preview sample content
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

    // Preview budget values
    val sampleBudget = 10000.0
    val sampleSpent = sampleExpenses.sumOf { it.amount }
    val categoryTotals = sampleExpenses
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    // Preview screen layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Preview header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = ExpenseNavy
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "Expense Management",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ExpenseNavy
            )
        }

        Spacer(Modifier.height(16.dp))

        // Sample trip selection
        Text("Select Travel Plan", fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Paris Holiday")
        }

        Spacer(Modifier.height(16.dp))

        // Preview budget card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Trip Budget Summary",
                    fontWeight = FontWeight.Bold,
                    color = ExpenseNavy
                )
                Spacer(Modifier.height(10.dp))
                SummaryRow("Total Budget", sampleBudget)
                SummaryRow("Total Spent", sampleSpent)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SummaryRow("Remaining Budget", sampleBudget - sampleSpent)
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

        Spacer(Modifier.height(18.dp))

        // Preview expense heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Travel Expenses",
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

        Spacer(Modifier.height(12.dp))

        // Preview category totals
        Text("Category-wise Summary", fontWeight = FontWeight.SemiBold)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Column(Modifier.padding(12.dp)) {
                categoryTotals.forEach { (category, total) ->
                    SummaryRow(category, total)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Preview expense history
        Text(
            "Expense History",
            fontWeight = FontWeight.Bold,
            color = ExpenseNavy
        )

        Spacer(Modifier.height(8.dp))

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