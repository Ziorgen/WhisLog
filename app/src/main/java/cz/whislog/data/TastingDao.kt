package cz.whislog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TastingDao {
    @Query("SELECT * FROM tasting_entries ORDER BY tastingDate DESC")
    fun observeAll(): Flow<List<TastingEntry>>

    @Query("SELECT * FROM tasting_entries")
    suspend fun getAll(): List<TastingEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TastingEntry): Long

    @Update
    suspend fun update(entry: TastingEntry)

    @Delete
    suspend fun delete(entry: TastingEntry)

    @Query("DELETE FROM tasting_entries")
    suspend fun deleteAll()
}
