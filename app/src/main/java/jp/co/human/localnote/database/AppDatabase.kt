package jp.co.human.localnote.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import jp.co.human.localnote.database.Dao.MemoDao
import jp.co.human.localnote.database.entity.UserEntity
import jp.co.human.localnote.database.Dao.UserDao
import jp.co.human.localnote.database.entity.MemoEntity

@Database(entities = [UserEntity::class, MemoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao() : UserDao
    abstract fun memoDao(): MemoDao
}