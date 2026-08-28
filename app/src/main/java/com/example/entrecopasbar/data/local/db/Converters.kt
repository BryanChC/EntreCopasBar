package com.example.entrecopasbar.data.local.db

import androidx.room.TypeConverter
import java.util.Date

/**
 * Como Room no sabe cómo guardar objetos complejos como fechas directamente en la base de datos,
 * aquí he creado estos conversores para pasar de Date a Long (que sí se puede guardar) y viceversa.
 */
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}