package com.example.toko_kita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toko_kita.data.db.DatabaseProvider
import com.example.toko_kita.repository.UserRepository
import com.example.toko_kita.session.SessionManager
import com.example.toko_kita.ui.HomeScreen
import com.example.toko_kita.ui.LoginScreen
import com.example.toko_kita.ui.theme.Toko_kitaTheme
import com.example.toko_kita.viewmodel.LoginViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            Toko_kitaTheme {
                val context = this@MainActivity

                // Room DB
                val db = remember { DatabaseProvider.get(context) }

                // Session
                val session = remember { SessionManager(context) }

                // Repository
                val repo = remember { UserRepository(db.userDao()) }

                // ViewModel manual factory (tanpa Hilt)
                val vm: LoginViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return LoginViewModel(repo, session) as T
                        }
                    }
                )

                // buat akun default owner sekali saat app start
                LaunchedEffect(Unit) {
                    vm.initDefaultOwner()
                }

                val ui by vm.ui.collectAsState()

                when {
                    ui.isCheckingSession -> {
                        Text("Loading...")
                    }
                    ui.isLoggedIn -> {
                        HomeScreen(vm)
                    }
                    else -> {
                        LoginScreen(vm)
                    }
                }
            }
        }
    }
}
