package jp.co.human.localnote.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "memos")
data class MemoEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String,
    val title: String,
    val body: String,

    val createdAt: Long,
    val updatedAt: Long
)