package cz.whislog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TastingEntry::class], version = 3, exportSchema = false)
abstract class WhiskeyDatabase : RoomDatabase() {
    abstract fun tastingDao(): TastingDao

    companion object {
        @Volatile
        private var instance: WhiskeyDatabase? = null

        fun get(context: Context): WhiskeyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WhiskeyDatabase::class.java,
                    "whiskey_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasting_entries ADD COLUMN profileJson TEXT NOT NULL DEFAULT '{}'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE tasting_entries ADD COLUMN syncId TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    UPDATE tasting_entries
                    SET syncId =
                        lower(hex(randomblob(4))) || '-' ||
                        lower(hex(randomblob(2))) || '-4' ||
                        substr(lower(hex(randomblob(2))), 2, 3) || '-' ||
                        substr('89ab', (random() & 3) + 1, 1) ||
                        substr(lower(hex(randomblob(2))), 2, 3) || '-' ||
                        lower(hex(randomblob(6)))
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX index_tasting_entries_syncId ON tasting_entries(syncId)"
                )
            }
        }
    }
}
