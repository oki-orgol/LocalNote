
package jp.co.human.localnote.ui.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import jp.co.human.localnote.app.App
import jp.co.human.localnote.database.provider.DbProvider
import jp.co.human.localnote.ui.screen.ScreenFrame
import jp.co.human.localnote.ui.theme.LocalNoteTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// import org.w3c.dom.Text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i("miyu", "MainActivity起動 %s".format(savedInstanceState?.toString()))

        // コンポーザブル以外でコルーチンを動かすための書き方
        this.lifecycleScope.launch {
            val db = DbProvider.get(this@MainActivity)
            val memos = db.memoDao().fetchAll()
            Log.d ("miyu", "memos: %s".format(memos))
        }

        setContent {
            LocalNoteTheme {
                Scaffold {innerPadding ->
                    Column (
                        modifier = Modifier.padding(innerPadding)
                    ){
                        App()
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(){

    val message = remember {
        mutableStateOf("こんにちは")
    }

    Column {
        Text(message.value)
        Button(
            onClick = {
                // 押したときの処理
                message.value = "押されました"
            }) {
            Text("押す")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    LocalNoteTheme {
        MainScreen()

    }
}

@Composable
fun DatabaseCheckScreen() {
    val context = LocalContext.current
    val db = remember { DbProvider.get(context) }
    val scope = rememberCoroutineScope()
    val result = remember { mutableStateOf("") }

    ScreenFrame {
        Button(onClick = {
            scope.launch {
                result.value = "登録件数：" + db.userDao().count()
            }
        }) { Text("DBを確認") }
        Text(result.value)
    }
}