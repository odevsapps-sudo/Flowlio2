@file:OptIn(ExperimentalMaterial3Api::class)

package com.odevs.flowlio.navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import com.odevs.flowlio.ui.navigation.FlowlioRoutes
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max

/* ---------- Period és segédek ---------- */

enum class Period { Day, Week, Month, Year }
private fun Period.label() = when (this) {
    Period.Day -> "Nap"
    Period.Week -> "Hét"
    Period.Month -> "Hónap"
    Period.Year -> "Év"
}
private fun formatHuf(v: Long): String = "%,d Ft".format(v).replace(',', ' ')

/* ---------- Fő képernyő ---------- */

@Composable
fun LedgerScreen(
    navController: NavController? = null,
    vm: LedgerViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()

    var tabIndex by remember { mutableStateOf(0) } // 0 = Kiadások, 1 = Bevétel
    var period by remember { mutableStateOf(Period.Month) }
    val isExpense = tabIndex == 0

    val transactions by vm.transactions.collectAsState()
    val categories by vm.categories.collectAsState()

    // Add/Edit párbeszéd állapot
    var showTxDialog by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<UiTransaction?>(null) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpense) "Kiadások" else "Bevételek",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTx = null
                    showTxDialog = true
                },
                shape = CircleShape
            ) { Text("+") }
        }
    ) { pad ->
        Box(
            Modifier
                .padding(pad)
                .fillMaxSize()
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Tab – Kiadás / Bevétel
                TabRow(selectedTabIndex = tabIndex) {
                    Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Kiadások") })
                    Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Bevétel") })
                }

                Spacer(Modifier.height(8.dp))

                // Időszak chip-ek
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Period.values().forEach { p ->
                        AssistChip(
                            onClick = { period = p },
                            label = { Text(p.label()) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (period == p)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surface,
                                labelColor = if (period == p)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Donut – egyszerűsítve: az adott típus összegét mutatjuk
                val filteredForType = transactions.filter { t ->
                    if (isExpense) t.type == CategoryType.EXPENSE else t.type == CategoryType.INCOME
                }
                val totalForType = filteredForType.sumOf { it.amount }.toFloat()
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DonutChart(
                            values = listOf(max(1f, totalForType)), // minimális gyűrű nullánál is
                            stroke = 40f,
                            padding = 28f
                        )
                        Text(
                            text = formatHuf(totalForType.toLong()),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Tranzakció lista (a kiválasztott típus szerint)
                val txToShow = filteredForType.sortedWith(
                    compareByDescending<UiTransaction> { it.date }.thenByDescending { it.id }
                )

                if (txToShow.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Még nincs tétel.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(txToShow, key = { it.id }) { t ->
                            ListItem(
                                headlineContent = { Text("${t.categoryName} • ${formatHuf(t.amount)}") },
                                supportingContent = {
                                    Text(
                                        "${if (t.type == CategoryType.EXPENSE) "Kiadás" else "Bevétel"} • ${t.date}" +
                                                (t.note?.let { n -> " • $n" } ?: "")
                                    )
                                },
                                trailingContent = {
                                    Row {
                                        IconButton(onClick = {
                                            editingTx = t
                                            showTxDialog = true
                                        }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Szerkesztés")
                                        }
                                        IconButton(onClick = {
                                            scope.launch { vm.deleteTransaction(t.id) }
                                        }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Törlés")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingTx = t
                                        showTxDialog = true
                                    }
                            )
                            Divider()
                        }
                    }
                }
            }

            // Bal alsó "Categories" gomb
            ExtendedFloatingActionButton(
                onClick = { navController?.navigate(FlowlioRoutes.CATEGORIES) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                content = { Text("Categories") }
            )
        }
    }

    // Add/Edit párbeszéd
    if (showTxDialog) {
        AddEditTransactionDialog(
            initial = editingTx,
            categories = categories,
            onDismiss = { showTxDialog = false },
            onDelete = { id ->
                scope.launch {
                    vm.deleteTransaction(id)
                    showTxDialog = false
                }
            },
            onSave = { id, amount, date, categoryId, type, note ->
                scope.launch {
                    vm.upsertTransaction(id, amount, date, categoryId, type, note)
                    showTxDialog = false
                }
            }
        )
    }
}

/* ---------- Donut ---------- */
@Composable
private fun DonutChart(
    values: List<Float>,
    stroke: Float,
    padding: Float
) {
    if (values.isEmpty()) return
    val total = values.sum()
    val ringColor = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize().padding(padding.dp)) {
        var start = -90f
        val d = size.minDimension
        val arcSize = Size(d, d)
        val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)

        values.forEach { v ->
            val sweep = if (total == 0f) 0f else 360f * (v / total)
            drawArc(
                color = ringColor,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            start += sweep
        }
    }
}

/* ---------- Add/Edit párbeszéd ---------- */

@Composable
private fun AddEditTransactionDialog(
    initial: UiTransaction?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onDelete: (id: Int) -> Unit,
    onSave: (id: Int?, amount: Long, date: LocalDate, categoryId: Int, type: CategoryType, note: String?) -> Unit
) {
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(initial?.type ?: CategoryType.EXPENSE) }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    // Kategória kiválasztó
    var catMenuOpen by remember { mutableStateOf(false) }
    val visibleCats = categories.filter { it.type == type }
    var selectedCategoryId by remember {
        mutableStateOf(
            initial?.categoryId
                ?: visibleCats.firstOrNull()?.id
                ?: categories.firstOrNull()?.id
                ?: -1
        )
    }
    val selectedCatName = visibleCats.firstOrNull { it.id == selectedCategoryId }?.name ?: ""

    // Ha típus változik, igazítsuk a kategóriát is
    LaunchedEffect(type, categories) {
        val byType = categories.firstOrNull { it.type == type }
        if (byType != null && categories.none { it.id == selectedCategoryId && it.type == type }) {
            selectedCategoryId = byType.id
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új tétel" else "Tétel szerkesztése") },
        text = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { v -> if (v.all { it.isDigit() }) amountText = v },
                    label = { Text("Összeg (HUF)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Dátum mező
                OutlinedTextField(
                    value = date.toString(),
                    onValueChange = {},
                    label = { Text("Dátum") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                )

                // Típus választó
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = type == CategoryType.EXPENSE,
                        onClick = { type = CategoryType.EXPENSE },
                        label = { Text("Kiadás") }
                    )
                    FilterChip(
                        selected = type == CategoryType.INCOME,
                        onClick = { type = CategoryType.INCOME },
                        label = { Text("Bevétel") }
                    )
                }

                // Kategória legördülő (Exposed nélkül)
                OutlinedTextField(
                    value = selectedCatName,
                    onValueChange = { /* readOnly */ },
                    label = { Text("Kategória") },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { catMenuOpen = true }
                )
                DropdownMenu(
                    expanded = catMenuOpen,
                    onDismissRequest = { catMenuOpen = false }
                ) {
                    visibleCats.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.name) },
                            onClick = {
                                selectedCategoryId = c.id
                                catMenuOpen = false
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Megjegyzés (opcionális)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toLongOrNull()
                    if (amount != null && selectedCategoryId != -1) {
                        onSave(initial?.id, amount, date, selectedCategoryId, type, note.ifBlank { null })
                    }
                },
                enabled = amountText.isNotBlank() && selectedCategoryId != -1
            ) { Text(if (initial == null) "Mentés" else "Frissítés") }
        },
        dismissButton = {
            Row {
                if (initial != null) {
                    TextButton(onClick = { onDelete(initial.id) }) { Text("Törlés") }
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss) { Text("Mégse") }
            }
        }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = state.selectedDateMillis ?: return@TextButton
                    date = LocalDate.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault())
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Mégse") } }
        ) {
            DatePicker(state = state, showModeToggle = false)
        }
    }
}
