package jp.co.human.localnote.ui.screen

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.entity.MemoEntity
import jp.co.human.localnote.database.provider.DbProvider
import kotlinx.coroutines.launch

/** メモ詳細画面の表示 */
@Composable
fun MemoDetailScreen(memoId: Long,userId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val memo = remember { mutableStateOf<MemoEntity?>(null) }
    val loaded = remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val title = remember { mutableStateOf("") }
    val body = remember { mutableStateOf("") }
    val error = remember { mutableStateOf("") }
    val confirmDelete = remember { mutableStateOf(false) }

    // 取得した値を入力欄へ渡す
    LaunchedEffect(memoId, userId) {
        val current = dao.findById(memoId, userId)
        memo.value = current
        if (current != null) {
            title.value = current.title
            body.value = current.body
        }
        loaded.value = true
    }

    // 読み込み状態の表示とメモ詳細表示
    ScreenFrame {
        TextButton(onClick = onBack) { Text("戻る") }
        val current = memo.value
        if (!loaded.value) Text("読み込み中")
        else if (current == null) {
            TextField(
                title.value, { title.value = it },
                label = { Text("タイトル") }, singleLine = true
            )
            TextField(
                body.value, { body.value = it },
                label = { Text("本文") }, minLines = 3, maxLines = 5
            )
        }
        else {
            Text(current.title)
            Text(current.body, Modifier.weight(1f)
                .verticalScroll(rememberScrollState()))
        }

        Button(onClick = {
            scope.launch {
                if (title.value.isBlank()) {
                    error.value = "タイトルを入力してください"
                } else {
                    val rows = dao.update(memoId, userId, title.value.trim(), body.value)
                    if (rows == 1) onBack()
                    else error.value = "保存できませんでした"
                }
            }
        }) { Text("保存") }
    }
}