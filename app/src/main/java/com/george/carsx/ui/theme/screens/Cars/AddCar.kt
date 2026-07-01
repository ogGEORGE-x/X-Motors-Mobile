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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScreen(navController: NavHostController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val auth = if (!isPreview) FirebaseAuth.getInstance() else null
    val user = auth?.currentUser

    LaunchedEffect(user) {
        if (!isPreview && user == null) {
            navController.navigate(ROUTE_LOGIN)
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
                title = { Text("LIST YOUR VEHICLE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back", tint = ThemeManager.textColor)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = ThemeManager.surfaceColor,
                tonalElevation = 0.dp
            ) {
                val items = listOf(
                    Triple(Icons.Default.Home, "Home", ROUTE_DASH),
                    Triple(Icons.Default.FavoriteBorder, "Favorites", ROUTE_FAVOURITE),
                    Triple(Icons.Default.AddCircle, "Add", ROUTE_ADD_CAR),
                    Triple(Icons.Default.History, "History", ROUTE_HISTORY),
                    Triple(Icons.Default.PersonOutline, "Profile", ROUTE_PROFILE)
                )
                items.forEachIndexed { index, (icon, label, route) ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        selected = index == 2,
                        onClick = { if (route != ROUTE_ADD_CAR) navController.navigate(route) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Red,
                            selectedTextColor = Red,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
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
            // Modern Image Picker
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clickable { launcher.launch("image/*") },
                shape = RoundedCornerShape(24.dp),
                color = ThemeManager.surfaceColor,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (imageUri != null) Red else ThemeManager.textColor.copy(alpha = 0.1f))
            ) {
                if (imageUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Selected Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp), tint = Red)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Add Car Photos", color = ThemeManager.secondaryTextColor, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Form Fields
            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ThemeManager.textColor,
                unfocusedTextColor = ThemeManager.textColor,
                focusedBorderColor = Red,
                unfocusedBorderColor = ThemeManager.textColor.copy(alpha = 0.3f),
                cursorColor = Red,
                focusedLabelColor = Red,
                unfocusedLabelColor = ThemeManager.secondaryTextColor,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            )

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Car Name / Model") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = productCategory,
                onValueChange = { productCategory = it },
                label = { Text("Category (e.g. Sedan, SUV)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = textFieldColors,
                singleLine = true
            )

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
                    singleLine = true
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
            
            // Transmission Dropdown
            var transExpanded by remember { mutableStateOf(false) }
            val transOptions = listOf("Manual", "Automatic", "Semi-manual")
            ExposedDropdownMenuBox(
                expanded = transExpanded,
                onExpandedChange = { transExpanded = !transExpanded }
            ) {
                OutlinedTextField(
                    value = transmission,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Transmission") },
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

            Spacer(modifier = Modifier.height(16.dp))

            // Fuel Type Dropdown
            var fuelExpanded by remember { mutableStateOf(false) }
            val fuelOptions = listOf("Petrol", "Diesel", "Hybrid")
            ExposedDropdownMenuBox(
                expanded = fuelExpanded,
                onExpandedChange = { fuelExpanded = !fuelExpanded }
            ) {
                OutlinedTextField(
                    value = fuelType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Fuel Type") },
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

            Spacer(modifier = Modifier.height(48.dp))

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
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Red),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Post My Car", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview
@Composable
fun AddScreenPreview() {
    AddScreen(rememberNavController())
}
