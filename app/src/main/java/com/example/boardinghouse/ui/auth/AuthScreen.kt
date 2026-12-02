package com.example.boardinghouse.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.boardinghouse.R

@Composable
fun AuthScreen(
    onAuthenticated: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var createAccount by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf("tenant") }
    var inviteCode by remember { mutableStateOf("") }

    val teal = Color(0xFF11796F)
    val ivory = Color(0xFFFFFBF3)
    val darkText = Color(0xFF292524)
    val secondaryText = Color(0xFF827C76)

    LaunchedEffect(state.authenticated) {
        if (state.authenticated) {
            onAuthenticated()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ivory)
    ) {
        val horizontalPadding =
            if (maxWidth >= 600.dp) 64.dp else 24.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding)
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // RENTCONNECT BRANDING
            Image(
                painter = painterResource(id = R.drawable.rentconnect_logo),
                contentDescription = "RentConnect Logo",
                modifier = Modifier.size(112.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "RentConnect",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = teal
            )

            Text(
                text = "Smart Dormitory Management",
                fontSize = 16.sp,
                color = secondaryText
            )

            Spacer(modifier = Modifier.height(48.dp))

            // FORM CONTAINER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = if (createAccount) "Create account" else "Welcome back",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = darkText
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ACCOUNT ROLE SELECTOR
                if (createAccount) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(5.dp)
                        ) {
                            listOf("tenant", "landlord").forEach { selectedRole ->
                                val selected = role == selectedRole

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) teal else Color.Transparent,
                                    onClick = {
                                        role = selectedRole
                                        inviteCode = ""
                                    }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = selectedRole.replaceFirstChar {
                                                it.uppercase()
                                            },
                                            color = if (selected) {
                                                Color.White
                                            } else {
                                                secondaryText
                                            },
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    AuthField(
                        label = "Full name",
                        value = name,
                        onValueChange = { name = it }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                // EMAIL
                AuthField(
                    label = "Email",
                    value = email,
                    onValueChange = { email = it },
                    keyboardType = KeyboardType.Email
                )

                Spacer(modifier = Modifier.height(18.dp))

                // PASSWORD WITH SHOW / HIDE CONTROL
                AuthField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardType = KeyboardType.Password,
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible }
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Hide password"
                                } else {
                                    "Show password"
                                },
                                tint = teal
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                // INVITE CODE
                if (createAccount && role == "tenant") {
                    AuthField(
                        label = "Dormitory invite code",
                        value = inviteCode,
                        onValueChange = { inviteCode = it.uppercase() }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Ask your landlord for the invite code to join their dormitory.",
                        color = secondaryText,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                }

                // FRIENDLY ERROR / SUCCESS MESSAGE
                state.message?.let { message ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (state.authenticated) {
                            Color(0xFFD1FAE5)
                        } else {
                            Color(0xFFFEE2E2)
                        }
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(14.dp),
                            color = if (state.authenticated) {
                                Color(0xFF047857)
                            } else {
                                Color(0xFFB91C1C)
                            },
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (state.needsEmailConfirmation) {
                    Text(
                        text = "Email confirmation is enabled. Please confirm your email before logging in.",
                        color = secondaryText,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // PRIMARY BUTTON
                Button(
                    onClick = {
                        if (createAccount) {
                            viewModel.signUp(
                                name,
                                email,
                                password,
                                role,
                                inviteCode
                            )
                        } else {
                            viewModel.signIn(email, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = teal,
                        contentColor = Color.White
                    ),
                    enabled = !state.loading &&
                            email.isNotBlank() &&
                            password.length >= 6 &&
                            (
                                    !createAccount ||
                                            (
                                                    name.isNotBlank() &&
                                                            (role == "landlord" || inviteCode.isNotBlank())
                                                    )
                                    )
                ) {
                    if (state.loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (createAccount) "Register" else "Log in",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // SWITCH LOGIN / REGISTRATION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (createAccount) {
                            "Already registered? "
                        } else {
                            "New tenant? "
                        },
                        color = secondaryText,
                        fontSize = 15.sp
                    )

                    TextButton(
                        onClick = {
                            createAccount = !createAccount
                            passwordVisible = false
                            viewModel.clearMessage()
                        }
                    ) {
                        Text(
                            text = if (createAccount) {
                                "Log in"
                            } else {
                                "Register with invite code"
                            },
                            color = teal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // SECURITY FOOTER
            Text(
                text = "Secured with HTTPS/TLS. Your data stays private.",
                color = secondaryText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF292524)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF11796F),
                unfocusedBorderColor = Color(0xFFAAA39A),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}
