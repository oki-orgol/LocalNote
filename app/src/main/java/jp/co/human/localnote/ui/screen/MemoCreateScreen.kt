package jp.co.human.localnote.ui.screen

import android.R.attr.label
import android.util.Log
import androidx.compose.material3.Button

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.entity.MemoEntity
import jp.co.human.localnote.database.provider.DbProvider
import kotlinx.coroutines.launch

@Composable
fun MemoCreateScreen(userId: String, onDone: () -> Unit){
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val scope = rememberCoroutineScope()
    val title = rememberSaveable { mutableStateOf(("")) }
    val body = remember { mutableStateOf("") }
    val error = remember { mutableStateOf("") }
    val saving = remember { mutableStateOf(false) }

    ScreenFrame {
        Text("メモを登録")
        TextField(
            title.value, { title.value = it },
            label = { Text("タイトル") }, singleLine = true
        )
        TextField(
            body.value, { body.value = it },
            label = { Text("本文") },
            minLines = 3, maxLines = 5
        )

        Button(enabled = !saving.value, onClick = {
            if (title.value.isBlank()) {
                error.value = "タイトルを入力してください"
                return@Button
            }
            saving.value = true
            scope.launch {
                try {
                    // メモ登録保存エラー用
                    // throw RuntimeException("デバッグエラー")

                    val currentTime = System.currentTimeMillis()

                    dao.insert(
                        MemoEntity(
                            userId = userId,
                            title = title.value.trim(),
                            body = body.value,
                            createdAt = currentTime,
                            updatedAt = currentTime
                        )
                    )
                    onDone()
                } catch (e: androidx.sqlite.SQLiteException) {
                    Log.e("miyu", "エラーが発生しました", e)
                    error.value = "保存に失敗しました"
                } catch (e: Exception){
                    Log.e("miyu", "原因不明のエラーが発生しました", e)
                    error.value = "保存に失敗しました"
                } finally {
                    saving.value = false;
                }
            }
        }){ Text("保存")}
        Text(error.value)
        TextButton(onClick = onDone) { Text("キャンセル")}
    }
}