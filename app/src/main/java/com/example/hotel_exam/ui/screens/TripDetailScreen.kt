package com.example.hotel_exam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.hotel_exam.data.Expense
import com.example.hotel_exam.data.Trip
import com.example.hotel_exam.ui.viewmodel.TripsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    viewModel: TripsViewModel,
    tripId: String?,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val existing = remember(tripId) { tripId?.let { viewModel.getById(it) } }
    val isNew = existing == null

    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var hotelName by remember { mutableStateOf(existing?.hotelName.orEmpty()) }
    var hotelAddress by remember { mutableStateOf(existing?.hotelAddress.orEmpty()) }
    var startDate by remember { mutableStateOf(existing?.startDate.orEmpty()) }
    var endDate by remember { mutableStateOf(existing?.endDate.orEmpty()) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    val expenses = remember { mutableStateListOf<Expense>().apply { existing?.expenses?.let { addAll(it) } } }

    var errors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAddExpense by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    LaunchedEffect(tripId) {
        if (tripId != null && existing == null) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isNew) "Новая поездка" else "Редактирование",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LabeledTextField(
                value = title,
                onValueChange = {
                    title = it
                    errors = errors - "title"
                },
                label = "Название поездки *",
                placeholder = "Например, Санкт-Петербург",
                isError = errors.containsKey("title"),
                errorText = errors["title"]
            )

            LabeledTextField(
                value = hotelName,
                onValueChange = {
                    hotelName = it
                    errors = errors - "hotelName"
                },
                label = "Название отеля *",
                placeholder = "Например, Park Inn",
                isError = errors.containsKey("hotelName"),
                errorText = errors["hotelName"]
            )

            LabeledTextField(
                value = hotelAddress,
                onValueChange = { hotelAddress = it },
                label = "Адрес отеля",
                placeholder = "Улица, дом, город"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateField(
                    value = startDate,
                    label = "Дата заезда *",
                    isError = errors.containsKey("startDate") || errors.containsKey("dateRange"),
                    errorText = errors["startDate"],
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f)
                )
                DateField(
                    value = endDate,
                    label = "Дата выезда *",
                    isError = errors.containsKey("endDate") || errors.containsKey("dateRange"),
                    errorText = errors["endDate"],
                    onClick = { showEndPicker = true },
                    modifier = Modifier.weight(1f)
                )
            }
            errors["dateRange"]?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            LabeledTextField(
                value = notes,
                onValueChange = { notes = it },
                label = "Заметки о проживании",
                placeholder = "Впечатления, советы…",
                singleLine = false,
                minLines = 3
            )

            ExpensesSection(
                expenses = expenses,
                currency = settings.currency,
                onAdd = { showAddExpense = true },
                onRemove = { idx -> expenses.removeAt(idx) }
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val newErrors = validate(title, hotelName, startDate, endDate)
                    if (newErrors.isEmpty()) {
                        val trip = Trip(
                            id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                            title = title.trim(),
                            hotelName = hotelName.trim(),
                            hotelAddress = hotelAddress.trim(),
                            startDate = startDate.trim(),
                            endDate = endDate.trim(),
                            notes = notes.trim(),
                            expenses = expenses.toList()
                        )
                        viewModel.addOrUpdate(trip)
                        onBack()
                    } else {
                        errors = newErrors
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Сохранить")
            }

            if (!isNew) {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Удалить")
                }
            }
        }
    }

    if (showDeleteDialog && existing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить поездку?") },
            text = { Text("Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(existing.id)
                    showDeleteDialog = false
                    onBack()
                }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (showAddExpense) {
        AddExpenseDialog(
            currency = settings.currency,
            onDismiss = { showAddExpense = false },
            onAdd = { e ->
                expenses.add(e)
                showAddExpense = false
            }
        )
    }

    if (showStartPicker) {
        DatePickerDialogBox(
            initial = startDate,
            onDismiss = { showStartPicker = false },
            onSelected = {
                startDate = it
                errors = errors - "startDate" - "dateRange"
                showStartPicker = false
            }
        )
    }

    if (showEndPicker) {
        DatePickerDialogBox(
            initial = endDate,
            onDismiss = { showEndPicker = false },
            onSelected = {
                endDate = it
                errors = errors - "endDate" - "dateRange"
                showEndPicker = false
            }
        )
    }
}

@Composable
private fun DateField(
    value: String,
    label: String,
    isError: Boolean,
    errorText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text(label) },
            placeholder = { Text("Выберите дату") },
            isError = isError,
            singleLine = true,
            trailingIcon = {
                Icon(Icons.Default.CalendarMonth, contentDescription = null)
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = if (isError)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.outline,
                disabledLabelColor = if (isError)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        if (isError && !errorText.isNullOrBlank()) {
            Text(
                errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialogBox(
    initial: String,
    onDismiss: () -> Unit,
    onSelected: (String) -> Unit
) {
    val initialMillis = remember(initial) {
        try {
            if (initial.isBlank()) null
            else java.time.LocalDate.parse(initial)
                .atStartOfDay(java.time.ZoneOffset.UTC)
                .toInstant().toEpochMilli()
        } catch (_: Exception) { null }
    }
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val millis = state.selectedDateMillis
                if (millis != null) {
                    val date = java.time.Instant.ofEpochMilli(millis)
                        .atZone(java.time.ZoneOffset.UTC).toLocalDate()
                    onSelected(date.toString())
                } else {
                    onDismiss()
                }
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    ) {
        DatePicker(state = state)
    }
}

@Composable
private fun LabeledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    isError: Boolean = false,
    errorText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        if (isError && !errorText.isNullOrBlank()) {
            Text(
                errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun ExpensesSection(
    expenses: List<Expense>,
    currency: String,
    onAdd: () -> Unit,
    onRemove: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Расходы",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить расход")
                }
            }
            if (expenses.isEmpty()) {
                Text(
                    "Пока нет расходов",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                expenses.forEachIndexed { idx, e ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            e.description,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            "${"%.2f".format(e.amount)} $currency",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        IconButton(onClick = { onRemove(idx) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row {
                    Text(
                        "Итого:",
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${"%.2f".format(expenses.sumOf { it.amount })} $currency",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AddExpenseDialog(
    currency: String,
    onDismiss: () -> Unit,
    onAdd: (Expense) -> Unit
) {
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый расход") },
        text = {
            Column {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = { Text("Описание") },
                    placeholder = { Text("Например, Завтрак") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; error = null },
                    label = { Text("Сумма ($currency)") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = amountText.replace(',', '.').toDoubleOrNull()
                when {
                    description.isBlank() -> error = "Введите описание"
                    amount == null || amount < 0 -> error = "Введите корректную сумму"
                    else -> onAdd(Expense(description.trim(), amount))
                }
            }) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

private fun validate(
    title: String,
    hotelName: String,
    startDate: String,
    endDate: String
): Map<String, String> {
    val errors = mutableMapOf<String, String>()
    if (title.isBlank()) errors["title"] = "Обязательное поле"
    if (hotelName.isBlank()) errors["hotelName"] = "Обязательное поле"
    if (startDate.isBlank()) errors["startDate"] = "Обязательное поле"
    if (endDate.isBlank()) errors["endDate"] = "Обязательное поле"
    if (startDate.isNotBlank() && !isValidDate(startDate))
        errors["startDate"] = "Формат ГГГГ-ММ-ДД"
    if (endDate.isNotBlank() && !isValidDate(endDate))
        errors["endDate"] = "Формат ГГГГ-ММ-ДД"
    if (errors.isEmpty() && startDate > endDate) {
        errors["dateRange"] = "Дата заезда должна быть раньше даты выезда"
    }
    return errors
}

private fun isValidDate(s: String): Boolean {
    val regex = Regex("""^\d{4}-\d{2}-\d{2}$""")
    return regex.matches(s)
}
