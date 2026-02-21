package com.odevs.flowlio.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.odevs.flowlio.data.dao.CategoryDao
import com.odevs.flowlio.data.database.AppDatabase
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import com.odevs.flowlio.data.entity.TransactionEntity
import com.odevs.flowlio.data.importer.parser.StatementParsers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId


class ImportRepository {



    suspend fun importFromUri(context: Context, db: AppDatabase, uri: Uri): Int = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver

        resolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Nem tudtam megnyitni a fájlt." }

            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                ?: uri.toString()

            val lowerName = name.lowercase()
            val rows = StatementParsers.parseAny(name, input)

            if (rows.isEmpty()) {
                if (!lowerName.endsWith(".csv")) {
                    throw IllegalArgumentException("Csak CSV támogatott (Excel nem).")
                }
                // CSV volt, csak üres / nem sikerült parse
                return@withContext 0
            }

            val catDao = db.categoryDao()
            val txDao = db.transactionDao()

            val incomeCatId = ensureCategory(catDao, CategoryType.INCOME, "Imported income")
            val expenseCatId = ensureCategory(catDao, CategoryType.EXPENSE, "Imported expense")

            val entities = rows.mapNotNull { r ->
                // amount>0 income, amount<0 expense, amount==0 skip
                when {
                    r.amount > 0L -> TransactionEntity(
                        id = 0,
                        amount = r.amount,
                        date = millisToIsoDate(r.date),
                        categoryId = incomeCatId,
                        type = CategoryType.INCOME,
                        note = r.note
                    )
                    r.amount < 0L -> TransactionEntity(
                        id = 0,
                        amount = kotlin.math.abs(r.amount),
                        date = millisToIsoDate(r.date),
                        categoryId = expenseCatId,
                        type = CategoryType.EXPENSE,
                        note = r.note
                    )
                    else -> null
                }
            }

            txDao.upsertAll(entities)
            entities.size
        }
    }

    private suspend fun ensureCategory(
        catDao: CategoryDao,
        type: CategoryType,
        fallbackName: String
    ): Int {
        val existing = catDao.firstByType(type)
        if (existing != null) return existing.id

        val newId = catDao.insert(
            CategoryEntity(
                id = 0,
                name = fallbackName,
                type = type,
                icon = "import",
                color = 0xFF9E9E9E.toInt()
            )
        )
        return newId.toInt()
    }

    private fun millisToIsoDate(millis: Long): String =
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .toString()   // "2026-02-05"
}