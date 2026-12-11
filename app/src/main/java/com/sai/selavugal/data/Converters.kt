package com.sai.selavugal.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromExpenseSource(value: ExpenseSource): String = value.name

    @TypeConverter
    fun toExpenseSource(value: String): ExpenseSource =
        runCatching { ExpenseSource.valueOf(value) }.getOrDefault(ExpenseSource.BUDGET)

    @TypeConverter
    fun fromItemCategory(value: ItemCategory): String = value.name

    @TypeConverter
    fun toItemCategory(value: String): ItemCategory =
        runCatching { ItemCategory.valueOf(value) }.getOrDefault(ItemCategory.FOOD)
}
