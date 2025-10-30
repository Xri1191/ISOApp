package com.isoapp.data.database

import androidx.room.TypeConverter
import com.isoapp.domain.model.DrawingElement
import com.isoapp.domain.model.Point2D
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {

    @TypeConverter
    fun fromPoint2D(point: Point2D): String {
        return Json.encodeToString(point)
    }

    @TypeConverter
    fun toPoint2D(json: String): Point2D {
        return Json.decodeFromString(json)
    }

    @TypeConverter
    fun fromDrawingElementList(elements: List<DrawingElement>): String {
        return Json.encodeToString(elements)
    }

    @TypeConverter
    fun toDrawingElementList(json: String): List<DrawingElement> {
        return Json.decodeFromString(json)
    }

    @TypeConverter
    fun fromStringList(list: List<String>): String {
        return Json.encodeToString(list)
    }

    @TypeConverter
    fun toStringList(json: String): List<String> {
        return Json.decodeFromString(json)
    }
}
