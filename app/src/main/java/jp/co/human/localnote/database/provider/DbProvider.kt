package jp.co.human.localnote.database.provider

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import jp.co.human.localnote.database.AppDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL


val MIGRATION_1_2 = object : Migration(1, 2){
    override suspend fun migrate(connection: SQLiteConnection){
        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS memos(
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            userId TEXT NOT NULL,
            title TEXT NOT NULL,
            body TEXT NOT NULL
            )
            """.trimMargin()
        )
    }
}
val MIGRATION_2_3 = object : Migration(2, 3){
    override suspend fun migrate(connection: SQLiteConnection){
        connection.execSQL(
            "ALTER TABLE memos ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0"
        )
        connection.execSQL(
            "ALTER TABLE memos ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0"
        )
    }
}

object  DbProvider {
    @Volatile private var instance: AppDatabase? = null
    fun get(context: Context): AppDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder<AppDatabase>(
                context.applicationContext, "local-note.db"

            ).setDriver(BundledSQLiteDriver())
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build().also { instance = it }
        }
    }
}