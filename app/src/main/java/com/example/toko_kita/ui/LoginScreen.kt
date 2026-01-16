package com.example.toko_kita.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.toko_kita.ui.components.AppCard
import com.example.toko_kita.ui.components.PrimaryButton
import com.example.toko_kita.ui.components.SecondaryButton
import com.example.toko_kita.viewmodel.LoginViewModel

@Composable
fun LoginScreen(vm: LoginViewModel) {
    val state by vm.ui.collectAsState()
    var showForgotDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.initDefaultOwner()
    }

    // Layout tengah + rapi
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .align(androidx.compose.ui.Alignment.Center)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Login Toko Kita", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Masuk untuk mengelola produk & stok.",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(4.dp))

                OutlinedTextField(
                    value = state.username,
                    onValueChange = vm::setUsername,
                    label = { Text("Email / Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = state.error != null && state.username.isBlank()
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = vm::setPassword,
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = state.error != null && state.password.isBlank()
                )

                if (state.error != null) {
                    Text(
                        text = state.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrimaryButton(
                    text = if (state.isLoading) "Loading..." else "Login",
                    onClick = vm::login,
                    enabled = !state.isLoading
                )

                // tombol secondary (outlined) biar konsisten
                SecondaryButton(
                    text = "Lupa Password?",
                    onClick = { showForgotDialog = true }
                )

                Divider(color = MaterialTheme.colorScheme.outline)

                Text(
                    text = "Akun default: owner / owner123",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Lupa Password") },
            text = {
                Text(
                    "Fitur reset password belum tersedia.\n" +
                            "Silakan hubungi Owner/Admin untuk reset password."
                )
            },
            confirmButton = {
                Button(onClick = { showForgotDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
