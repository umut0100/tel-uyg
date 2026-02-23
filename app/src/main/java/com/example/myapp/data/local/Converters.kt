package com.example.myapp.data.local

import androidx.room.TypeConverter
import com.example.myapp.data.model.Period

/**
 * Room TypeConverter'ları.
 * Room'un doğrudan desteklemediği türleri (enum, List vb.) dönüştürür.
 */
class Converters {

    // ── Period enum ──

    @TypeConverter
    fun fromPeriod(period: Period): String {
        return period.name
    }

    @TypeConverter
    fun toPeriod(value: String): Period {
        return Period.valueOf(value)
    }

    // ── List<String> (saat listeleri) ──

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split(",")
    }
}
