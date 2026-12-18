package jp.co.human.localnote.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import jp.co.human.localnote.ui.screen.HomeScreen
import jp.co.human.localnote.ui.screen.LoginScreen
import jp.co.human.localnote.ui.screen.MemoCreateScreen
import jp.co.human.localnote.ui.screen.MemoDetailScreen
import jp.co.human.localnote.ui.screen.MemoListScreen
import jp.co.human.localnote.ui.screen.ProfileScreen
import jp.co.human.localnote.ui.screen.RegisterScreen

@Composable
fun App(){
    val nav = rememberNavController()
    val userId = rememberSaveable { mutableStateOf("") }
    // TODO: navhostここ
    NavHost(navController = nav, startDestination = "login"){
        composable("login") {
            LoginScreen(
                onLogin = { id ->
                    userId.value = id
                    nav.navigate("home") {
                        popUpTo("login") { inclusive = true}
                    }
                },
                onRegister = { nav.navigate("register") }
            )
        }
        composable("home") {
            HomeScreen(
                userId = userId.value,
                onLogout = {
                    userId.value = ""
                    nav.navigate("login") {
                    popUpTo(0) { inclusive = true}
                }
            },
                onProfile = {
                    nav.navigate("profile")
                },
                onNewMemo = {
                    nav.navigate("memo/new")
                },
                onMemos = {
                    nav.navigate("memos")
                }
            )
        }
        composable("register") {
            RegisterScreen(onDone = {nav.popBackStack()})
        }
        composable("profile") {
            ProfileScreen(userId.value,
                onBack = { nav.popBackStack() },
                onLogout = {
                    userId.value = ""
                    nav.navigate("login") {
                        popUpTo(0){ inclusive = true }
                    }
                }
            )
        }
        composable("memo/new") {
            MemoCreateScreen(userId.value,
                onDone = { nav.popBackStack() })
        }
        composable("memos") {
            MemoListScreen(userId.value,
                onOpen = { id -> nav.navigate("memo/$id") },
                onBack = { nav.popBackStack() }
                )
        }
        composable("memo/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull()
            if (id != null){
                MemoDetailScreen(id, userId.value,
                    onBack = { nav.popBackStack() })
            }
        }
    }
}