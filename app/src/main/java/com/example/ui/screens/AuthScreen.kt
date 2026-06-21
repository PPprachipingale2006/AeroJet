package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AirlineViewModel
import com.example.ui.theme.CelestialSky
import com.example.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: AirlineViewModel,
    onAuthSuccess: (Boolean) -> Unit, // passes true if admin
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isLoginTab by remember { mutableStateOf(true) }

    // Input States
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var address by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var mobileNumber by remember { mutableStateOf("") }
    var registerAsAdmin by remember { mutableStateOf(false) }

    var passwordVisible by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsState()
    val registerError by viewModel.registerError.collectAsState()

    val sheetGradient = Brush.verticalGradient(
        colors = listOf(
            NavyPrimary,
            Color(0xFF0F2644)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Authentication", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(sheetGradient)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large branding emblem
                Icon(
                    imageVector = Icons.Default.FlightTakeoff,
                    contentDescription = null,
                    tint = CelestialSky,
                    modifier = Modifier
                        .size(56.dp)
                        .padding(bottom = 8.dp)
                )

                Text(
                    text = if (isLoginTab) "Welcome Back" else "Create Account",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = if (isLoginTab) "Sign in to manage your flight voyages" else "Join AeroJet and navigate global airlines",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Tab Switcher
                TabRow(
                    selectedTabIndex = if (isLoginTab) 0 else 1,
                    containerColor = Color.White.copy(alpha = 0.08f),
                    contentColor = Color.White,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[if (isLoginTab) 0 else 1]),
                            color = CelestialSky
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .height(48.dp)
                ) {
                    Tab(
                        selected = isLoginTab,
                        onClick = {
                            isLoginTab = true
                            viewModel.logout() // clear errors
                        },
                        text = { Text("Login", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = !isLoginTab,
                        onClick = {
                            isLoginTab = false
                            viewModel.logout() // clear errors
                        },
                        text = { Text("Register", fontWeight = FontWeight.Bold) }
                    )
                }

                // Error Notification Box
                val activeError = if (isLoginTab) loginError else registerError
                if (activeError != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = "Error Logo",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = activeError ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                // Input Core Fields (Username, Password)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Username") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = CelestialSky) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CelestialSky,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedLabelColor = CelestialSky,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = CelestialSky) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility",
                                        tint = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CelestialSky,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                focusedLabelColor = CelestialSky,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input")
                        )

                        // If Registration state, add other profile requirements
                        AnimatedVisibility(
                            visible = !isLoginTab,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut() + slideOutVertically()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it },
                                    label = { Text("Postal Address") },
                                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = CelestialSky) },
                                    singleLine = false,
                                    maxLines = 2,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CelestialSky,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                        focusedLabelColor = CelestialSky,
                                        unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = age,
                                        onValueChange = { age = it },
                                        label = { Text("Age") },
                                        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = CelestialSky) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CelestialSky,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                            focusedLabelColor = CelestialSky,
                                            unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Gender Dropdown/Toggle
                                    Box(
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        var showGenderDropdown by remember { mutableStateOf(false) }
                                        OutlinedButton(
                                            onClick = { showGenderDropdown = true },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(56.dp)
                                                .padding(top = 4.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(gender, fontSize = 16.sp)
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDropDown,
                                                    contentDescription = "Select Gender"
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = showGenderDropdown,
                                            onDismissRequest = { showGenderDropdown = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Male") },
                                                onClick = {
                                                    gender = "Male"
                                                    showGenderDropdown = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Female") },
                                                onClick = {
                                                    gender = "Female"
                                                    showGenderDropdown = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Other") },
                                                onClick = {
                                                    gender = "Other"
                                                    showGenderDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = mobileNumber,
                                    onValueChange = { mobileNumber = it },
                                    label = { Text("Mobile Number") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = CelestialSky) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CelestialSky,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                        focusedLabelColor = CelestialSky,
                                        unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Admin Flag
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Checkbox(
                                        checked = registerAsAdmin,
                                        onCheckedChange = { registerAsAdmin = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = CelestialSky,
                                            checkmarkColor = NavyPrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Register as Airline Administrator",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                if (isLoginTab) {
                                    viewModel.loginUser(username, password) { user ->
                                        onAuthSuccess(user.isAdmin)
                                    }
                                } else {
                                    viewModel.registerUser(
                                        usernameInput = username,
                                        passwordInput = password,
                                        addressInput = address,
                                        ageInput = age,
                                        genderInput = gender,
                                        mobileInput = mobileNumber,
                                        isAdminInput = registerAsAdmin
                                    ) {
                                        onAuthSuccess(registerAsAdmin)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CelestialSky,
                                contentColor = NavyPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_submit_button")
                        ) {
                            Text(
                                text = if (isLoginTab) "Login Now" else "Complete Register",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Helper tips for fast inspection
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Demo Credentials for Testing:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = CelestialSky
                    )
                    Text(
                        text = "Admin: admin / admin\nPassenger: passenger / passenger",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
