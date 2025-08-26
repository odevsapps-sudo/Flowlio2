package com.odevs.flowlio.navigation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.odevs.flowlio.data.database.AppDatabase
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.getDatabase(app).categoryDao()

    // Közvetlenül a Room Flow-jából élünk
    val categories: StateFlow<List<CategoryEntity>> =
        dao.getAllFlow()
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addCategory(name: String) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        // Adjunk alapértelmezett típust és ikont, ha nincs még UI a kiválasztásra:
        dao.insert(CategoryEntity(
            name = name.trim(),
            type = CategoryType.EXPENSE,
            icon = "general"
        ))
    }

    fun deleteCategory(id: Int) = viewModelScope.launch {
        dao.deleteById(id)
    }
}
