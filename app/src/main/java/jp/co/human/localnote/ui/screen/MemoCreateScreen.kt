package jp.co.human.localnote.ui.screen

import android.R.attr.label
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import jp.co.human.localnote.database.provider.DbProvider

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
        TextField(title.value, {title.value = it},
            label = { Text("タイトル") }, singleLine = true
        )
        TextField(body.value,{body.value = it},
            label = { Text("本文") },
            minLines = 3, maxLines = 5
        )
    }
}