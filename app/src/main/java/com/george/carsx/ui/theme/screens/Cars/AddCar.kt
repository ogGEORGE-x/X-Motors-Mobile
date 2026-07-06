package com.george.carsx.ui.theme.screens.Cars

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.george.carsx.data.ProductViewModel
import com.george.carsx.navigation.*
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(navController: NavHostController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val auth = if (!isPreview) FirebaseAuth.getInstance() else null
    val user = auth?.currentUser
    val db = FirebaseFirestore.getInstance()

    var isSeller by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(user) {
        if (!isPreview) {
            if (user == null) {
                navController.navigate(ROUTE_LOGIN)
            } else {
                db.collection("Sellers").document(user.uid).get().addOnSuccessListener { snapshot ->
                    isSeller = snapshot.exists()
                    if (!snapshot.exists()) {
                        navController.navigate(ROUTE_SELLER_REGISTRATION)
                    }
                }
            }
        }
    }

    var productName by remember { mutableStateOf("") }
    var productCategory by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var productQuantity by remember { mutableStateOf("") }
    var productDescription by remember { mutableStateOf("") }
    
    var transmission by remember { mutableStateOf("") }
    var fuelType by remember { mutableStateOf("") }

    val productViewModel = remember { ProductViewModel() }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "LIST YOUR VEHICLE", 
                        style = MaterialTheme.typography.titleMedium, 
                        fontWeight = FontWeight.ExtraBold, 
                        color = ThemeManager.textColor,
                        letterSpacing = 1.sp
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back", tint = ThemeManager.textColor)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        if (isSeller == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Red)
            }
        } else if (isSeller == true) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Modern Image Picker with Gradient Background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ThemeManager.surfaceColor, ThemeManager.surfaceColor.copy(alpha = 0.5f))
                            )
                        )
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(imageUri),
                            contentDescription = "Selected Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.2f))
                        )
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape).padding(8.dp)
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AddPhotoAlternate, 
                                contentDescription = null, 
                                modifier = Modifier.size(56.dp), 
                                tint = Red
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Tap to upload car photos", 
                                color = ThemeManager.secondaryTextColor, 
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ThemeManager.textColor,
                    unfocusedTextColor = ThemeManager.textColor,
                    focusedBorderColor = Red,
                    unfocusedBorderColor = ThemeManager.textColor.copy(alpha = 0.2f),
                    cursorColor = Red,
                    focusedLabelColor = Red,
                    unfocusedLabelColor = ThemeManager.secondaryTextColor,
                    focusedContainerColor = ThemeManager.surfaceColor.copy(alpha = 0.3f),
                    unfocusedContainerColor = ThemeManager.surfaceColor.copy(alpha = 0.3f)
                )

                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Car Name / Model") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Red) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Car Type Dropdown
                var typeExpanded by remember { mutableStateOf(false) }
                val typeOptions = listOf("Sedan", "Coupe", "Saloon", "Hypercar", "Sports Car", "Wagon", "SUV", "Hatchback", "Truck", "Luxury", "Convertible")
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = productCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vehicle Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = textFieldColors,
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = Red) }
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false },
                        modifier = Modifier.background(ThemeManager.surfaceColor)
                    ) {
                        typeOptions.forEach { selectionOption ->
                            DropdownMenuItem(
                                text = { Text(selectionOption, color = ThemeManager.textColor) },
                                onClick = {
                                    productCategory = selectionOption
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = productPrice,
                        onValueChange = { productPrice = it },
                        label = { Text("Price (KSh)") },
                        modifier = Modifier.weight(1.5f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = textFieldColors,
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Red) }
                    )
                    OutlinedTextField(
                        value = productQuantity,
                        onValueChange = { productQuantity = it },
                        label = { Text("Qty") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = textFieldColors,
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Transmission Dropdown
                    var transExpanded by remember { mutableStateOf(false) }
                    val transOptions = listOf("Manual", "Automatic", "Semi-manual")
                    ExposedDropdownMenuBox(
                        expanded = transExpanded,
                        onExpandedChange = { transExpanded = !transExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = transmission,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gearbox") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = transExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = transExpanded,
                            onDismissRequest = { transExpanded = false },
                            modifier = Modifier.background(ThemeManager.surfaceColor)
                        ) {
                            transOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption, color = ThemeManager.textColor) },
                                    onClick = {
                                        transmission = selectionOption
                                        transExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Fuel Type Dropdown
                    var fuelExpanded by remember { mutableStateOf(false) }
                    val fuelOptions = listOf("Petrol", "Diesel", "Hybrid", "Electric")
                    ExposedDropdownMenuBox(
                        expanded = fuelExpanded,
                        onExpandedChange = { fuelExpanded = !fuelExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = fuelType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Fuel") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fuelExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = textFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = fuelExpanded,
                            onDismissRequest = { fuelExpanded = false },
                            modifier = Modifier.background(ThemeManager.surfaceColor)
                        ) {
                            fuelOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption, color = ThemeManager.textColor) },
                                    onClick = {
                                        fuelType = selectionOption
                                        fuelExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = productDescription,
                    onValueChange = { productDescription = it },
                    label = { Text("Description & Specifications") },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = textFieldColors,
                    maxLines = 5
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        isUploading = true
                        productViewModel.uploadCar(
                            imageUri, productName, productCategory, productPrice, 
                            productQuantity, productDescription, transmission, fuelType,
                            context, navController
                        ) {
                            isUploading = false
                        }
                    },
                    enabled = !isUploading,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Red),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("POST VEHICLE", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview
@Composable
fun AddScreenPreview() {
    AddScreen(rememberNavController())
}
