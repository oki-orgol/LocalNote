package jp.co.human.localnote.ui.screen

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.entity.MemoEntity
import jp.co.human.localnote.database.provider.DbProvider
import kotlinx.coroutines.launch

enum class MemoDetailState{
    LOADING,
    ERROR,
    DETAIL,
    EDIT
}


/** メモ詳細画面の表示 */
@Composable
fun MemoDetailScreen(memoId: Long,userId: String, onBack: () -> Unit) {
    val state = remember { mutableStateOf(MemoDetailState.DETAIL) }
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val memo = remember { mutableStateOf<MemoEntity?>(null) }
    // val loaded = remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val title = remember { mutableStateOf("") }
    val body = remember { mutableStateOf("") }
    val error = remember { mutableStateOf("") }
    val confirmCancel = remember { mutableStateOf(false) }
    val confirmDelete = remember { mutableStateOf(false) }

    // 取得した値を入力欄へ渡す
    LaunchedEffect(memoId, userId) {
        state.value = MemoDetailState.LOADING

        val current = dao.findById(memoId, userId)
        memo.value = current
        if (current != null) {
            title.value = current.title
            body.value = current.body

            state.value = MemoDetailState.DETAIL
        }
        else {
            state.value = MemoDetailState.ERROR
        }
    }

    // 読み込み状態の表示とメモ詳細表示
    ScreenFrame {
        TextButton(
            onClick = {
                when (state.value) {
                    MemoDetailState.DETAIL,
                    MemoDetailState.LOADING,
                    MemoDetailState.ERROR -> {
                        onBack()
                    }

                    MemoDetailState.EDIT -> {
                        confirmCancel.value = true
                    }
                }

            },
        ) { Text("戻る") }
        val current = memo.value

        when (state.value) {
            MemoDetailState.LOADING -> {
                Text("読み込み中")
            }

            MemoDetailState.ERROR -> {
                Text("読み込めませんでした")
            }

            MemoDetailState.DETAIL -> {
                Text(current?.title ?: "")
                Text(current?.body ?: "", Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()))

                Button(onClick = {
                    state.value = MemoDetailState.EDIT
                }) { Text("編集") }

                Button(onClick = { confirmDelete.value = true }) {
                    Text("削除")
                }
            }

            MemoDetailState.EDIT -> {
                TextField(
                    title.value, { title.value = it },
                    label = { Text("タイトル") }, singleLine = true
                )
                TextField(
                    body.value, { body.value = it },
                    label = { Text("本文") }, minLines = 3, maxLines = 5
                )

                Button(onClick = {
                    if (title.value.isBlank()) {
                        error.value = "タイトルを入力してください"
                    } else {
                        scope.launch {
                            val rows =
                                dao.update(memoId, userId, title.value.trim(), body.value)
                            if (rows >= 1) {
                                val current = dao.findById(memoId, userId)
                                memo.value = current
                                state.value = MemoDetailState.DETAIL
                            } else {
                                error.value = "保存できませんでした"
                            }
                        }
                    }
                }) { Text("保存") }
            }
        }
    }

    MemoDetailScreenEditCancelConfirmDialog(confirmCancel) {
        title.value = memo.value?.title ?: ""
        body.value = memo.value?.body ?: ""
        state.value = MemoDetailState.DETAIL
    }

    // 削除確認ダイアログ
    if (confirmDelete.value) {
        AlertDialog(
            onDismissRequest = { confirmDelete.value = false },
            title = { Text("このメモを削除しますか？") },
            text = { Text("削除すると元に戻せません。") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        val rows = dao.delete(memoId, userId)
                        confirmDelete.value = false
                        if (rows == 1) onBack()
                        else error.value = "削除できませんでした"
                    }
                }) { Text("削除する") }
            },
            dismissButton = {
                TextButton(onClick = {
                    confirmDelete.value = false
                }) {
                    Text("キャンセル")
                }
            }
        )
    }
}

@Composable
fun MemoDetailScreenEditCancelConfirmDialog(confirmCancel: MutableState<Boolean>, onConfirm: () -> Unit) {
    if (!confirmCancel.value) return

    AlertDialog(
        onDismissRequest = { confirmCancel.value = false },
        title = { Text("確認") },
        text = { Text("編集中のメモは保存されません。\nよろしいですか？") },
        confirmButton = {
            TextButton(onClick = {
                onConfirm()
                confirmCancel.value = false
            }) { Text("詳細画面に戻る") }
        },
        dismissButton = {
            TextButton(onClick = {
                confirmCancel.value = false
            }) {
                Text("キャンセル")
            }
        }
    )
}

