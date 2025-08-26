package com.odevs.flowlio.data.repository

import com.odevs.flowlio.data.dao.CategoryDao
import com.odevs.flowlio.data.entity.CategoryEntity
import com.odevs.flowlio.data.entity.CategoryType
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val dao: CategoryDao) {
    val categoriesFlow: Flow<List<CategoryEntity>> = dao.getAllFlow()

    suspend fun add(name: String, type: CategoryType, icon: String) {
        dao.insert(CategoryEntity(name = name, type = type, icon = icon))
    }

    suspend fun deleteById(id: Int) {
        dao.deleteById(id)
    }
}
