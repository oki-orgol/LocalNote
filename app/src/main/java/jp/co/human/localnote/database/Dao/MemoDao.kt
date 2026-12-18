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

    /** メモ一覧を取得 */
    @Query("""SELECT * FROM memos
        WHERE userId = :userId ORDER BY id DESC""")
    fun observeByUser(userId: String):
            kotlinx.coroutines.flow.Flow<List<MemoEntity>>

    /** メモの詳細を取得 */
    @Query("""SELECT * FROM memos
        WHERE id = :id AND userId = :userId LIMIT 1""")
    suspend fun findById(id: Long, userId: String): MemoEntity?

    /**
     * メモを更新する
     *
     * @param id メモのid
     * @return 更新した件数
     * @throws androidx.sqlite.SQLiteException あああ
     */
    @Query("""UPDATE memos SET title = :title, body = :body
               WHERE id = :id AND userId = :userId""")
    suspend fun update(id: Long, userId: String,
                       title: String, body: String): Int

    /** メモを削除する */
    @Query("DELETE FROM memos WHERE id = :id AND userId = :userId")
    suspend fun delete(id: Long, userId: String): Int

    /** タイトルで検索する */
    @Query("""SELECT * FROM memos WHERE userId = :userId
              AND instr(title, :keyword) > 0 ORDER BY id DESC""")
    fun search(userId: String, keyword: String):
            kotlinx.coroutines.flow.Flow<List<MemoEntity>>
}