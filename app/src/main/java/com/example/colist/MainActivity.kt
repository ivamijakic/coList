package com.example.colist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.colist.ui.theme.CoListTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoListTheme {
                Surface(Modifier.fillMaxSize()) {
                    val authVm: AuthViewModel = viewModel()
                    val user by authVm.user.collectAsState()
                    val displayName by authVm.displayName.collectAsState()
                    var selected by remember { mutableStateOf<ShoppingList?>(null) }

                    BackHandler(enabled = selected != null) { selected = null }

                    when {
                        user == null -> AuthScreen(authVm)
                        selected == null -> ListsScreen(
                            vm = viewModel(key = user?.uid),
                            profileName = displayName,
                            onSaveName = { authVm.updateName(it) },
                            onOpen = { selected = it },
                            onLogout = { selected = null; authVm.logout() }
                        )
                        else -> ListScreen(selected!!, onBack = { selected = null })
                    }
                }
            }
        }
    }
}