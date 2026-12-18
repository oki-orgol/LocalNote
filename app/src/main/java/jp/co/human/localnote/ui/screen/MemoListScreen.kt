package jp.co.human.localnote.ui.screen

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.provider.DbProvider

@Composable
fun MemoListScreen(userId: String, onOpen:(Long) -> Unit, onBack:() -> Unit){
    val context = LocalContext.current
    val dao = remember { DbProvider.get(context).memoDao() }
    val flow = remember(userId) { dao.observeByUser(userId) }
    val memos = flow.collectAsState(initial = emptyList())

    ScreenFrame{
        Text("メモ一覧")
        TextButton(onClick = onBack) { Text("戻る") }
        if (memos.value.isEmpty()) Text("メモはまだありません")
        LazyColumn(Modifier.weight(1f)){
            items(memos.value, key = {it.id}){memo ->
                TextButton(onClick = {onOpen(memo.id)}) {
                    Text(memo.title)
                }
            }
        }
    }
}