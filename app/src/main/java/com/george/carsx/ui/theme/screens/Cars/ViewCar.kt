package com.george.carsx.ui.theme.screens.Cars

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.george.carsx.data.ProductViewModel
import com.george.carsx.models.Cars
import com.george.carsx.navigation.*
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.george.carsx.ui.theme.screens.Dashscreen.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewScreen(navController: NavHostController, id: String) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    
    val productViewModel = remember { ProductViewModel() }
    var car by remember { mutableStateOf<Cars?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    val auth = if (!isPreview) FirebaseAuth.getInstance() else null
    val currentUser = auth?.currentUser

    LaunchedEffect(id) {
        if (isPreview) {
            car = Cars(
                id = id,
                imageurl = "",
                carprice = "15,000,000",
                carname = "BMW M4 Competition",
                cardescription = "The BMW M4 Competition Coupe models represent the peak of performance for the BMW 4 Series Coupe M models. Equipped with a 503-hp BMW M TwinPower Turbo engine and high-performance components used in motorsports.",
                carcategory = "Luxury Coupe",
                userId = "preview_user",
                transmission = "Automatic",
                fuelType = "Petrol"
            )
            isLoading = false
        } else {
            productViewModel.getCarById(id) { result ->
                car = result
                isLoading = false
            }
            productViewModel.fetchFavorites()
        }
    }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        bottomBar = {
            if (car != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ThemeManager.surfaceColor,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (currentUser?.uid == car!!.userId) {
                            Button(
                                onClick = { navController.navigate(ROUTE_UPDATE_CAR + "/${car!!.id}") },
                                modifier = Modifier.weight(1f).height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ThemeManager.textColor.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = ThemeManager.textColor)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Edit", fontWeight = FontWeight.Bold, color = ThemeManager.textColor)
                            }
                            Button(
                                onClick = { productViewModel.deleteCar(car!!.id, context, navController) },
                                modifier = Modifier.weight(1f).height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Red),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Delete", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        } else {
                            Surface(
                                color = Red.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.size(56.dp).clickable { 
                                    navController.navigate(ROUTE_CHAT + "/${car!!.userId}/${car!!.id}") 
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Red)
                                }
                            }
                            Button(
                                onClick = { navController.navigate(ROUTE_CHECKOUT + "/${car!!.id}") },
                                modifier = Modifier.weight(1f).height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Red),
                                shape = RoundedCornerShape(16.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("INTERESTED", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Red)
            }
        } else if (car == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Car not found", color = ThemeManager.textColor)
            }
        } else {
            AnimatedVisibility(
                visible = !isLoading,
                enter = fadeIn(tween(600)) + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(paddingValues)
                ) {
                    // Top Visual Area with dynamic height
                    Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                        AsyncImage(
                            model = car!!.imageurl,
                            contentDescription = car!!.carname,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        // Refined Gradients
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                                    )
                                )
                        )

                        // Navigation Controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.4f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                                }
                            }
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                val isFavorite = productViewModel.isFavorite(id)
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.4f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    IconButton(onClick = { productViewModel.toggleFavorite(id, context) }) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = null,
                                            tint = if (isFavorite) Red else Color.White
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.4f),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    IconButton(onClick = { /* Share */ }) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // Information Area
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = (-40).dp),
                        color = ThemeManager.backgroundColor,
                        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                        ) {
                            // Category Tag
                            Surface(
                                color = Red.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = car!!.carcategory.uppercase(),
                                    color = Red,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = car!!.carname,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ThemeManager.textColor
                                    )
                                    Text(
                                        text = "By Verified Seller",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ThemeManager.secondaryTextColor
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "KSh ${car!!.carprice}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Red
                                    )
                                    Text(
                                        text = "Tax Incl.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ThemeManager.secondaryTextColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Premium Feature Grid
                            Text(
                                "Specifications",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ThemeManager.textColor,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FeatureItem(Icons.Default.Speed, "Top Speed", "320 km/h", Modifier.weight(1f))
                                FeatureItem(Icons.Default.Settings, "Gearbox", car!!.transmission.ifBlank { "Auto" }, Modifier.weight(1f))
                                FeatureItem(Icons.Default.LocalGasStation, "Fuel", car!!.fuelType.ifBlank { "Petrol" }, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ThemeManager.textColor
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = car!!.cardescription,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ThemeManager.textColor.copy(alpha = 0.8f),
                                lineHeight = 28.sp
                            )
                            
                            Spacer(modifier = Modifier.height(100.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = ThemeManager.surfaceColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier,
        border = androidx.compose.foundation.BorderStroke(1.dp, ThemeManager.textColor.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = Red, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, color = ThemeManager.textColor, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
            Text(text = label, color = ThemeManager.secondaryTextColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview
@Composable
fun ViewScreenPreview() {
    ViewScreen(rememberNavController(), "1")
}
