package com.example.studyhub.ui.auth

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.studyhub.ui.components.SignUpField
import com.example.studyhub.ui.theme.StudyHubBlue
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(auth: FirebaseAuth?, onLoginSuccess: (String) -> Unit, onNavigateToSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.School, null, tint = StudyHubBlue, modifier = Modifier.size(80.dp))
        Text("StudyHub", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = StudyHubBlue)
        Spacer(modifier = Modifier.height(40.dp))
        if (auth == null) Text("Demo Mode", color = Color.Red, style = MaterialTheme.typography.labelSmall)
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(15.dp))
        Spacer(modifier = Modifier.height(24.dp))
        if (isLoading) CircularProgressIndicator(color = StudyHubBlue) else {
            Button(onClick = {
                if (auth == null) onLoginSuccess(email) else {
                    isLoading = true
                    auth.signInWithEmailAndPassword(email.trim(), password.trim()).addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) onLoginSuccess(email) else Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue), shape = RoundedCornerShape(15.dp)) { Text("Login") }
            TextButton(onClick = onNavigateToSignUp) { Text("Don't have an account? Sign Up", color = StudyHubBlue) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(auth: FirebaseAuth?, onSignUpSuccess: (String) -> Unit, onNavigateToLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sign Up", fontWeight = FontWeight.Bold, color = StudyHubBlue) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Login")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("ACCOUNT DETAILS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(label = "Username (required)", value = username, onValueChange = { username = it })
                SignUpField(label = "Email Address (required)", value = email, onValueChange = { email = it }, keyboardType = KeyboardType.Email)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        SignUpField(label = "Choose a Password", value = password, onValueChange = { password = it }, isPassword = true)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        SignUpField(label = "Confirm Password", value = confirmPassword, onValueChange = { confirmPassword = it }, isPassword = true)
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("PROFILE DETAILS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(label = "Your Full Name (required)", value = fullName, onValueChange = { fullName = it })
                SignUpField(label = "Location", value = location, onValueChange = { location = it })
                SignUpField(label = "Phone", value = phone, onValueChange = { phone = it }, keyboardType = KeyboardType.Phone)
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = StudyHubBlue)
                    }
                } else {
                    Button(
                        onClick = {
                            if (password != confirmPassword) {
                                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (username.isBlank() || email.isBlank() || fullName.isBlank()) {
                                Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            Log.d("SignUp", "Creating account for $username ($fullName) at $location, phone: $phone")

                            if (auth == null) {
                                onSignUpSuccess(email)
                            } else {
                                isLoading = true
                                auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            onSignUpSuccess(email)
                                        } else {
                                            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue),
                        shape = RoundedCornerShape(8.dp),
                        enabled = username.isNotBlank() && email.isNotBlank() && password.isNotBlank() && fullName.isNotBlank()
                    ) {
                        Text("Complete Sign Up", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
