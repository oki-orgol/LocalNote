package jp.co.human.localnote.database.Dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import jp.co.human.localnote.database.entity.MemoEntity

@Dao
interface MemoDao {
    @Insert
    suspend fun insert(memo: MemoEntity): Long

    @Query("SELECT * FROM memos")
    suspend fun fetchAll(): List<MemoEntity>
}