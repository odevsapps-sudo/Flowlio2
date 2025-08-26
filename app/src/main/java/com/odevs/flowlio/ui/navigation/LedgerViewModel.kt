package com.odevs.flowlio.navigation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.odevs.flowlio.data.database.AppDatabase
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import com.odevs.flowlio.data.entity.TransactionEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class UiTransaction(
    val id: Int,
    val amount: Long,
    val date: LocalDate,
    val categoryId: Int,
    val categoryName: String,
    val type: CategoryType,
    val note: String?
)

class LedgerViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.getDatabase(app)
    private val txDao = db.transactionDao()
    private val catDao = db.categoryDao()

    private val categoriesFlow: Flow<List<CategoryEntity>> = catDao.getAllFlow()
    private val txFlow: Flow<List<TransactionEntity>> = txDao.getAllFlow()

    // Kategória szótár: id -> name
    private val catMapFlow: Flow<Map<Int, String>> =
        categoriesFlow.map { list -> list.associate { c -> c.id to c.name } }

    // Képernyőn használt lista
    val transactions: StateFlow<List<UiTransaction>> =
        combine<List<TransactionEntity>, Map<Int, String>, List<UiTransaction>>(
            txFlow,
            catMapFlow
        ) { txs, cmap ->
            txs.map { t ->
                UiTransaction(
                    id = t.id,
                    amount = t.amount,
                    date = LocalDate.parse(t.date),
                    categoryId = t.categoryId,
                    categoryName = cmap[t.categoryId] ?: "(unknown)",
                    type = t.type,
                    note = t.note
                )
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // A kategóriaválasztóhoz:
    val categories: StateFlow<List<CategoryEntity>> =
        categoriesFlow.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Új vagy szerkesztett tétel mentése
    fun upsertTransaction(
        id: Int?,
        amount: Long,
        date: LocalDate,
        categoryId: Int,
        type: CategoryType,
        note: String?
    ) = viewModelScope.launch {
        val entity = TransactionEntity(
            id = id ?: 0,
            amount = amount,
            date = date.toString(),
            categoryId = categoryId,
            type = type,
            note = note
        )
        if (id == null || id == 0) {
            txDao.insert(entity)
        } else {
            txDao.update(entity)
        }
    }

    fun deleteTransaction(id: Int) = viewModelScope.launch {
        txDao.deleteById(id)
    }
}
