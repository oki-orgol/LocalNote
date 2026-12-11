package jp.co.human.localnote.ui.screen

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.entity.MemoEntity
import jp.co.human.localnote.database.provider.DbProvider

// メモ詳細画面の表示
@Composable
fun MemoDetailScreen(memoId: Long,userId: String, onBack: () -> Unit){
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val memo = remember { mutableStateOf<MemoEntity?>(null) }
    val loaded = remember { mutableStateOf(false) }

    // 取得
    LaunchedEffect(memoId, userId){
        memo.value = dao.findById(memoId, userId)
        loaded.value = true
    }

    // 読み込み状態の表示とメモ詳細表示
    ScreenFrame{
        TextButton(onClick = onBack) {Text("戻る")}
        val current = memo.value
        if (!loaded.value) Text("読み込み中")
        else if (current == null) Text("メモが見つかりません")
        else{
            Text(current.title)
            Text(current.body, Modifier.weight(1f)
                .verticalScroll(rememberScrollState()))
        }
    }
}