@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.odevs.flowlio.navigation


import androidx.compose.material3.ExperimentalMaterial3Api
import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AddEditTransactionScreen(
    navController: NavController,
    vm: LedgerViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    // navigation argument: id (nullable)
    txId: Int? = null
) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    val categories by vm.categories.collectAsState()
    val allTx by vm.transactions.collectAsState()

    // ha van id, töltsük be
    val initial = remember(txId, allTx) { allTx.firstOrNull { it.id == txId } }

    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: LocalDate.now()) }
    var type by remember { mutableStateOf(initial?.type ?: CategoryType.EXPENSE) }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    // kategóriák a típushoz
    val visibleCats = remember(type, categories) { categories.filter { it.type == type } }
    var selectedCategoryId by remember {
        mutableStateOf(
            initial?.categoryId
                ?: visibleCats.firstOrNull()?.id
                ?: categories.firstOrNull { it.type == type }?.id
                ?: -1
        )
    }
    LaunchedEffect(type, categories) {
        if (visibleCats.none { it.id == selectedCategoryId }) {
            selectedCategoryId = visibleCats.firstOrNull()?.id ?: -1
        }
    }

    // kategória dropdown állapot
    var catMenuOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text(if (txId == null) "Új tétel" else "Tétel szerkesztése") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Vissza")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier
                .padding(pad)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = amountText,
                onValueChange = { v -> if (v.all { it.isDigit() }) amountText = v },
                label = { Text("Összeg (HUF)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Dátumválasztó (ANDROID natív DatePickerDialog – biztosan felugrik)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dátum: $date")
                TextButton(onClick = {
                    DatePickerDialog(
                        ctx,
                        { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
                        date.year, date.monthValue - 1, date.dayOfMonth
                    ).show()
                }) { Text("Válassz dátumot") }
            }

            // Típus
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

            // Kategória – OutlinedTextField + DropdownMenu
            Box {
                val selectedName = visibleCats.firstOrNull { it.id == selectedCategoryId }?.name ?: ""
                OutlinedTextField(
                    value = if (selectedName.isBlank()) "(nincs kiválasztva)" else selectedName,
                    onValueChange = {},
                    label = { Text("Kategória") },
                    readOnly = true,
                    enabled = visibleCats.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = visibleCats.isNotEmpty()) { catMenuOpen = true }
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
            }
            if (visibleCats.isEmpty()) {
                Text(
                    "Ehhez a típushoz nincs kategória. Kérjük, hozz létre egyet a Categories képernyőn.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Megjegyzés (opcionális)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                maxLines = 4
            )

            Spacer(Modifier.weight(1f))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (txId != null) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                vm.deleteTransaction(txId)
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Törlés") }
                }
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull()
                        if (amount != null && selectedCategoryId != -1) {
                            scope.launch {
                                vm.upsertTransaction(
                                    id = txId,
                                    amount = amount,
                                    date = date,
                                    categoryId = selectedCategoryId,
                                    type = type,
                                    note = note.ifBlank { null }
                                )
                                navController.popBackStack()
                            }
                        }
                    },
                    enabled = amountText.isNotBlank() && selectedCategoryId != -1,
                    modifier = Modifier.weight(1f)
                ) { Text(if (txId == null) "Mentés" else "Frissítés") }
            }
        }
    }
}
