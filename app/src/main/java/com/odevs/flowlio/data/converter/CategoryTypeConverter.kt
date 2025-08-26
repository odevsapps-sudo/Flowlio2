package com.odevs.flowlio.data.converter

import androidx.room.TypeConverter
import com.odevs.flowlio.data.entity.CategoryType

class CategoryTypeConverter {

    @TypeConverter
    fun fromCategoryType(value: CategoryType): String {
        return value.name
    }

    @TypeConverter
    fun toCategoryType(value: String): CategoryType {
        return CategoryType.valueOf(value)
    }
}
