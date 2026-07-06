package com.george.carsx.ui.theme.screens.Seller

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.george.carsx.navigation.ROUTE_ADD_CAR
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerRegistrationScreen(navController: NavHostController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid ?: ""

    var businessName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("BECOME A SELLER", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back", tint = ThemeManager.textColor)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Storefront,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = Red
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Register as a verified seller on CarsX to start listing your vehicles.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeManager.secondaryTextColor,
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ThemeManager.textColor,
                unfocusedTextColor = ThemeManager.textColor,
                focusedBorderColor = Red,
                unfocusedBorderColor = ThemeManager.textColor.copy(alpha = 0.3f),
                cursorColor = Red,
                focusedLabelColor = Red,
                unfocusedLabelColor = ThemeManager.secondaryTextColor
            )

            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it },
                label = { Text("Business Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = Red) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Red) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Business Location") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Red) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = idNumber,
                onValueChange = { idNumber = it },
                label = { Text("ID / Registration Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = Red) }
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if (businessName.isBlank() || phoneNumber.isBlank() || location.isBlank() || idNumber.isBlank()) {
                        Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                    } else {
                        isSubmitting = true
                        val sellerData = mapOf(
                            "userId" to userId,
                            "businessName" to businessName,
                            "phoneNumber" to phoneNumber,
                            "location" to location,
                            "idNumber" to idNumber,
                            "isVerified" to false,
                            "registrationDate" to System.currentTimeMillis()
                        )
                        db.collection("Sellers").document(userId).set(sellerData).addOnSuccessListener {
                            isSubmitting = false
                            Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show()
                            navController.navigate(ROUTE_ADD_CAR) {
                                popUpTo(navController.graph.startDestinationId)
                            }
                        }.addOnFailureListener {
                            isSubmitting = false
                            Toast.makeText(context, "Registration failed: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Red),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Complete Registration", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
