package com.george.carsx.ui.theme.screens.Favourite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.george.carsx.data.ProductViewModel
import com.george.carsx.navigation.*
import com.george.carsx.models.Cars
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.george.carsx.ui.theme.screens.Dashscreen.CarCard
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteScreen(navController: NavHostController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val productViewModel = remember { ProductViewModel() }
    
    LaunchedEffect(Unit) {
        if (!isPreview) {
            productViewModel.fetchCars(context)
            productViewModel.fetchFavorites()
        }
    }

    val favoriteCars = productViewModel.cars.filter { 
        productViewModel.favoriteCarIds.contains(it.id) 
    }
    
    val isLoading = productViewModel.cars.isEmpty() && !isPreview

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("FAVORITES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor) },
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
                        selected = index == 1,
                        onClick = { if (route != ROUTE_FAVOURITE) navController.navigate(route) },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Red)
            } else if (favoriteCars.isEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = ThemeManager.textColor.copy(alpha = 0.05f),
                        shape = CircleShape,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Icon(
                            Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = ThemeManager.secondaryTextColor,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No favorites yet", color = ThemeManager.textColor, fontWeight = FontWeight.Bold)
                    Text("Cars you favorite will appear here", color = ThemeManager.secondaryTextColor, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { navController.navigate(ROUTE_DASH) },
                        colors = ButtonDefaults.buttonColors(containerColor = Red),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explore Cars", color = Color.White)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(favoriteCars) { car ->
                        CarCard(
                            car = car,
                            navController = navController,
                            isFavorite = true, // They are in favorites list
                            onFavoriteClick = { productViewModel.toggleFavorite(car.id, context) }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun FavouriteScreenPreview() {
    FavouriteScreen(rememberNavController())
}
