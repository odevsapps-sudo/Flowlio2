package com.odevs.flowlio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * CategoryEntity – kiadás / bevétel kategóriák tárolásához
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,             // pl. Grocery, Housing, Salary
    val type: CategoryType,       // EXPENSE vagy INCOME
    val icon: String              // ikon azonosító (pl. "grocery", "transportation", "housing")
)

/**
 * Kategória típusa
 */
enum class CategoryType {
    EXPENSE,
    INCOME
}
