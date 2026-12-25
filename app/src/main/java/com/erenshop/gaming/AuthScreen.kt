
package com.erenshop.gaming

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }

    var identity by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }

    var error by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val repository = remember { AuthRepository() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EREN'S SHOP",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Premium Gaming Store",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(28.dp))

            Text(
                text = if (isRegister) "CREATE ACCOUNT" else "WELCOME BACK",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(20.dp))

            if (isRegister) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        error = null
                        successMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Username") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Person, contentDescription = null)
                    },
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        error = null
                        successMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Mail, contentDescription = null)
                    },
                    singleLine = true
                )
            } else {
                OutlinedTextField(
                    value = identity,
                    onValueChange = {
                        identity = it
                        error = null
                        successMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email or Username") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Mail, contentDescription = null)
                    },
                    singleLine = true
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                    successMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password") },
                leadingIcon = {
                    Icon(Icons.Outlined.Lock, contentDescription = null)
                },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true
            )

            if (isRegister) {
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = referralCode,
                    onValueChange = {
                        referralCode = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Referral Code (Optional)") },
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = promoCode,
                    onValueChange = {
                        promoCode = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Promo Code (Optional)") },
                    singleLine = true
                )
            }

            if (error != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = error.orEmpty(),
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (successMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = successMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    if (loading) return@Button

                    if (isRegister) {
                        if (
                            username.isBlank() ||
                            email.isBlank() ||
                            password.isBlank()
                        ) {
                            error = "Please fill in all required fields"
                            return@Button
                        }
                    } else {
                        if (identity.isBlank() || password.isBlank()) {
                            error = "Please enter email/username and password"
                            return@Button
                        }
                    }

                    scope.launch {
                        loading = true
                        error = null
                        successMessage = null

                        try {
                            if (isRegister) {
                                val result = repository.register(
                                    username = username,
                                    email = email,
                                    password = password,
                                    referralCode = referralCode,
                                    promoCode = promoCode
                                )

                                result.onSuccess {
                                    identity = email.trim()
                                    password = ""
                                    isRegister = false
                                    successMessage =
                                        "Registration successful. Please login."
                                }.onFailure {
                                    error = it.message ?: "Registration failed"
                                }
                            } else {
                                val result = repository.login(
                                    identity = identity,
                                    password = password
                                )

                                result.onSuccess {
                                    onLoginSuccess()
                                }.onFailure {
                                    error = it.message ?: "Login failed"
                                }
                            }
                        } finally {
                            loading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !loading
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isRegister) "CREATE ACCOUNT" else "LOGIN")
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = {
                    isRegister = !isRegister
                    error = null
                    successMessage = null
                },
                enabled = !loading
            ) {
                Text(
                    if (isRegister) {
                        "Already have an account? Login"
                    } else {
                        "Don't have an account? Register"
                    }
                )
            }
        }
    }
}
