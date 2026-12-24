
package com.erenshop.gaming

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

private val AuthBg = Color(0xFF080D18)
private val AuthCard = Color(0xFF111A2B)
private val AuthCyan = Color(0xFF00E5FF)
private val AuthPurple = Color(0xFFAA65FF)

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isRegister by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var identity by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.SportsEsports,
                contentDescription = null,
                tint = AuthCyan,
                modifier = Modifier.size(58.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                "EREN'S GAMING SHOP",
                color = AuthCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )

            Text(
                "YOUR GAMING DESTINATION",
                color = Color.Gray,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(30.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        AuthCard,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    if (isRegister) "Create Account" else "Welcome Back",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (isRegister)
                        "Create your Eren's Shop account."
                    else
                        "Login with your username or Gmail.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )

                if (isRegister) {
                    AuthField(
                        value = username,
                        onValueChange = { username = it },
                        label = "Username",
                        icon = Icons.Outlined.Person
                    )

                    AuthField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email Address",
                        icon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email
                    )
                } else {
                    AuthField(
                        value = identity,
                        onValueChange = { identity = it },
                        label = "Username or Gmail",
                        icon = Icons.Outlined.AccountCircle
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                if (passwordVisible)
                                    Icons.Outlined.VisibilityOff
                                else
                                    Icons.Outlined.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authFieldColors()
                )

                if (isRegister) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Confirm Password") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.LockReset,
                                contentDescription = null
                            )
                        },
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = authFieldColors()
                    )
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = Color(0xFFFF7777),
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        if (loading) return@Button

                        if (isRegister &&
                            password != confirmPassword
                        ) {
                            message = "Passwords do not match."
                            return@Button
                        }

                        loading = true
                        message = ""

                        scope.launch {
                            try {
                                val result = if (isRegister) {
                                    AuthRepository.register(
                                        context,
                                        username,
                                        email,
                                        password
                                    )
                                } else {
                                    AuthRepository.login(
                                        context,
                                        identity,
                                        password
                                    )
                                }

                                if (result.success) {
                                    onAuthenticated()
                                } else {
                                    message = result.message
                                }
                            } catch (e: Exception) {
                                message = e.message
                                    ?: "Something went wrong."
                            } finally {
                                loading = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    enabled = !loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuthCyan,
                        contentColor = AuthBg
                    )
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = AuthBg,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (isRegister) "CREATE ACCOUNT"
                            else "LOGIN",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                HorizontalDivider(
                    color = Color.DarkGray
                )

                TextButton(
                    onClick = {
                        isRegister = !isRegister
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isRegister)
                            "Already have an account? Login"
                        else
                            "Don't have an account? Register",
                        color = AuthCyan,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "SECURE • FAST • RELIABLE",
                color = AuthPurple,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = {
            Icon(icon, contentDescription = null)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = authFieldColors()
    )
}

@Composable
private fun authFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuthCyan,
        unfocusedBorderColor = Color(0xFF39465A),
        focusedLabelColor = AuthCyan,
        cursorColor = AuthCyan,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )
    
