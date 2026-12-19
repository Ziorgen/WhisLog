package cz.whislog.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import org.json.JSONArray
import java.util.UUID

@Entity(
    tableName = "tasting_entries",
    indices = [Index(value = ["syncId"], unique = true)]
)
@TypeConverters(StringListConverter::class)
data class TastingEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(defaultValue = "''")
    val syncId: String = UUID.randomUUID().toString(),
    val name: String,
    val distillery: String = "",
    val origin: String = "",
    val age: String = "",
    val aromaScore: Float = 0f,
    val palateScore: Float = 0f,
    val finishScore: Float = 0f,
    val overallScore: Float = 0f,
    val aromaNotes: String = "",
    val palateNotes: String = "",
    val finishNotes: String = "",
    val flavorTags: List<String> = emptyList(),
    val profileJson: String = "{}",
    val tastingDate: Long = System.currentTimeMillis()
)

class StringListConverter {
    @TypeConverter
    fun fromList(value: List<String>): String =
        JSONArray(value).toString()

    @TypeConverter
    fun toList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        val array = JSONArray(value)
        return List(array.length()) { array.getString(it) }
    }
}
