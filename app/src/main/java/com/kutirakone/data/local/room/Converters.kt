package com.kutirakone.data.local.room
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kutirakone.domain.model.MaterialType
import java.time.Instant

class Converters {
    private val gson = Gson()
    @TypeConverter fun fromInstant(instant: Instant?): Long? = instant?.toEpochMilli()
    @TypeConverter fun toInstant(millis: Long?): Instant? = millis?.let { Instant.ofEpochMilli(it) }
    @TypeConverter fun fromStringList(list: List<String>?): String = gson.toJson(list)
    @TypeConverter fun toStringList(data: String?): List<String> = data?.let { gson.fromJson(it, object : TypeToken<List<String>>() {}.type) } ?: emptyList()
    @TypeConverter fun fromMaterialType(type: MaterialType?): String? = type?.name
    @TypeConverter fun toMaterialType(name: String?): MaterialType? = name?.let { MaterialType.valueOf(it) }
}
