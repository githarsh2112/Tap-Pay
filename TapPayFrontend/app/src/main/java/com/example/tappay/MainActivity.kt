package com.example.tappay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.compose.*
import com.example.tappay.ui.AppViewModel
import com.example.tappay.ui.TapPayTheme
import com.example.tappay.ui.screens.*

class MainActivity : ComponentActivity() {
    private val vm by viewModels<AppViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { TapPayTheme { TapPayApp(vm) } } }
}

@Composable private fun TapPayApp(vm: AppViewModel) {
    val s by vm.state.collectAsState(); val nav=rememberNavController(); val start=if(s.loggedIn)"home" else "auth"
    LaunchedEffect(s.loggedIn){ if(!s.loggedIn) nav.navigate("auth"){popUpTo(0)} }
    NavHost(navController=nav,startDestination=start){
        composable("auth"){AuthScreen(vm)}
        composable("home"){HomeScreen(vm,{nav.navigate("pay")},{nav.navigate("history")},{nav.navigate("profile")},{nav.navigate("admin")},{nav.navigate("receive")})}
        composable("pay"){PayScreen(vm){nav.popBackStack()}}
        composable("history"){HistoryScreen(vm){nav.popBackStack()}}
        composable("profile"){ProfileScreen(vm){nav.popBackStack()}}
        composable("admin"){AdminScreen(vm){nav.popBackStack()}}
        composable("receive"){ReceiveScreen{nav.popBackStack()}}
    }
}
