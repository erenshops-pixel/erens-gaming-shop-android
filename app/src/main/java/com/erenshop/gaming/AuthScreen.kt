package com.erenshop.gaming

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val AuthBackground = Color(0xFF080D18)
private val AuthSurface = Color(0xFF111A2B)
private val AuthCyan = Color(0xFF00E5FF)
private val AuthPurple = Color(0xFFAA65FF)
private val AuthWhite = Color(0xFFEAF5FF)

@Composable
fun AuthScreen(onAuthenticated: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    var isRegister by remember { mutableStateOf(false) }
    var passwordMode by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var identity by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showTermsRequired by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Box(
        Modifier
            .fillMaxSize()
            .background(AuthBackground)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    uriHandler.openUri("https://t.me/erenwebshopbot")
                }) {
                    Icon(
                        Icons.Outlined.SupportAgent,
                        contentDescription = null,
                        tint = AuthCyan
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Contact Us", color = AuthCyan)
                }
            }

            Spacer(Modifier.height(34.dp))

            Box(
                Modifier
                    .size(88.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(AuthCyan, AuthPurple)
                        ),
                        RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.SportsEsports,
                    contentDescription = null,
                    tint = AuthBackground,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "EREN'S GAMING SHOP",
                color = AuthWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "YOUR GAMING DESTINATION",
                color = AuthCyan,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(42.dp))

            if (!passwordMode) {
                Text(
                    "WELCOME TO EREN'S SHOP",
                    color = AuthWhite,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    "Sign in or create an account to continue.",
                    color = Color.Gray,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(30.dp))

                                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    AuthActionButton(
                        text = "Continue with Google",
                        icon = Icons.Outlined.AccountCircle,
                        outlined = true,
                        onClick = {
                            message = "Google Sign-In Coming Soon."
                        }
                    )

                    Text(
                        text = "Temporary Unuse",
                        color = Color(0xFFFF5252),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = (-8).dp)
                            .background(
                                AuthBackground,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(
                                horizontal = 6.dp,
                                vertical = 2.dp
                            )
                    )
                }

                Spacer(Modifier.height(14.dp))

                AuthActionButton(
                    text = "Continue with Password",
                    icon = Icons.Outlined.Lock,
                    onClick = {
                        passwordMode = true
                        isRegister = false
                        message = ""
                    }
                )

                Spacer(Modifier.height(22.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Don't have an account?",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    TextButton(onClick = {
                        passwordMode = true
                        isRegister = true
                        message = ""
                    }) {
                        Text("Sign Up", color = AuthCyan)
                    }
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = Color(0xFFFF7777),
                        fontSize = 12.sp
                    )
                }
            } else {

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        passwordMode = false
                        isRegister = false
                        message = ""
                    }) {
                        Icon(
                            Icons.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = AuthWhite
                        )
                    }

                    Text(
                        if (isRegister) "Create Account"
                        else "Continue with Password",
                        color = AuthWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(20.dp))

                if (isRegister) {
                    AuthInput(
                        username,
                        { username = it },
                        "Username",
                        Icons.Outlined.Person
                    )

                    Spacer(Modifier.height(12.dp))

                    AuthInput(
                        email,
                        { email = it },
                        "Email Address",
                        Icons.Outlined.Email,
                        KeyboardType.Email
                    )
                } else {
                    AuthInput(
                        identity,
                        { identity = it },
                        "Username or Gmail",
                        Icons.Outlined.AccountCircle
                    )
                }

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Password") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Lock, null)
                    },
                    trailingIcon = {
                        IconButton(onClick = {
                            passwordVisible = !passwordVisible
                        }) {
                            Icon(
                                if (passwordVisible)
                                    Icons.Outlined.VisibilityOff
                                else
                                    Icons.Outlined.Visibility,
                                contentDescription = "Show password"
                            )
                        }
                    },
                    visualTransformation =
                        if (passwordVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = authInputColors()
                )

                if (isRegister) {
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Confirm Password") },
                        leadingIcon = {
                            Icon(Icons.Outlined.LockReset, null)
                        },
                        visualTransformation =
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = authInputColors()
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AuthCyan,
                            checkmarkColor = AuthBackground
                        )
                    )

                    Column {
                        Text(
                            "I agree to the",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )

                        Text(
                            "Terms of Use and Privacy Policy",
                            color = AuthCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                showTermsDialog = true
                            }
                        )
                    }
                }

                if (message.isNotBlank()) {
                    Text(
                        message,
                        color = Color(0xFFFF7777),
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                AuthActionButton(
                    text = if (isRegister) "CREATE ACCOUNT" else "CONTINUE",
                    icon = Icons.Outlined.ArrowForward,
                    enabled = !loading,
                    onClick = {
                        if (!acceptedTerms) {
                            showTermsRequired = true
                        } else if (
                            isRegister && password != confirmPassword
                        ) {
                            message = "Passwords do not match."
                        } else if (password.length < 8) {
                            message = "Password must contain at least 8 characters."
                        } else {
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
                        }
                    }
                )

                Spacer(Modifier.height(18.dp))

                TextButton(onClick = {
                    isRegister = !isRegister
                    message = ""
                }) {
                    Text(
                        if (isRegister)
                            "Already have an account? Login"
                        else
                            "Don't have an account? Sign Up",
                        color = AuthCyan,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(36.dp))

            Text(
                "SECURE  •  FAST  •  RELIABLE",
                color = AuthPurple,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                "Eren's Gaming Shop",
                color = Color.Gray,
                fontSize = 10.sp
            )
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = {
                showTermsDialog = false
            },
            containerColor = AuthSurface,
            title = {
                Text(
                    "Terms of Use & Privacy Policy",
                    color = AuthWhite
                )
            },
            text = {
                Text(
                    "By continuing, you agree to use Eren's Gaming Shop responsibly and provide accurate account information. Your account information is used to provide shop services, manage orders and maintain your account.",
                    color = Color.LightGray,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    acceptedTerms = true
                    showTermsDialog = false
                }) {
                    Text("I AGREE", color = AuthCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showTermsDialog = false
                }) {
                    Text("CANCEL", color = Color.Gray)
                }
            }
        )
    }

    if (showTermsRequired) {
        AlertDialog(
            onDismissRequest = {
                showTermsRequired = false
            },
            containerColor = AuthSurface,
            title = {
                Text(
                    "Agreement Required",
                    color = AuthWhite
                )
            },
            text = {
                Text(
                    "Please accept the Terms of Use and Privacy Policy before continuing.",
                    color = Color.LightGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showTermsRequired = false
                    showTermsDialog = true
                }) {
                    Text("VIEW TERMS", color = AuthCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showTermsRequired = false
                }) {
                    Text("CLOSE", color = Color.Gray)
                }
            }
        )
    }

    if (loading) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = AuthSurface,
            title = {
                Text(
                    "Verifying Account",
                    color = AuthWhite
                )
            },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = AuthCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(Modifier.width(14.dp))

                    Text(
                        "Please wait...",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun AuthActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    outlined: Boolean = false,
    enabled: Boolean = true
) {
    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = AuthWhite
            )
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AuthCyan
            )

            Spacer(Modifier.width(12.dp))

            Text(
                text,
                fontWeight = FontWeight.SemiBold
            )
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthCyan,
                contentColor = AuthBackground
            )
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AuthInput(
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
        colors = authInputColors()
    )
}

@Composable
private fun authInputColors() =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = AuthCyan,
        unfocusedBorderColor = Color(0xFF39465A),
        focusedLabelColor = AuthCyan,
        cursorColor = AuthCyan,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )
