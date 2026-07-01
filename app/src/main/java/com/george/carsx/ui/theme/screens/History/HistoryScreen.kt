package com.george.carsx.ui.theme.screens.History

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.george.carsx.data.ProductViewModel
import com.george.carsx.models.Purchase
import com.george.carsx.navigation.*
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.george.carsx.ui.theme.screens.Dashscreen.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavHostController) {
    val isPreview = LocalInspectionMode.current
    val productViewModel = remember { ProductViewModel() }
    val purchases = productViewModel.purchases

    LaunchedEffect(Unit) {
        if (!isPreview) {
            productViewModel.fetchPurchaseHistory()
        }
    }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ORDER HISTORY", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor) },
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
                        selected = index == 3,
                        onClick = { if (route != ROUTE_HISTORY) navController.navigate(route) },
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
        if (purchases.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = ThemeManager.textColor.copy(alpha = 0.05f),
                        shape = CircleShape,
                        modifier = Modifier.size(100.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            tint = ThemeManager.secondaryTextColor,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No orders yet", color = ThemeManager.textColor, fontWeight = FontWeight.Bold)
                    Text("Your purchase history will appear here", color = ThemeManager.secondaryTextColor, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(purchases) { purchase ->
                    PurchaseItem(purchase)
                }
            }
        }
    }
}

@Composable
fun PurchaseItem(purchase: Purchase) {
    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val date = sdf.format(Date(purchase.purchaseDate))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ThemeManager.surfaceColor),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ThemeManager.textColor.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = purchase.imageUrl,
                contentDescription = purchase.carName,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = purchase.carName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeManager.textColor
                )
                Text(
                    text = "KSh ${purchase.carPrice}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Red,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = ThemeManager.textColor.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = date,
                        color = ThemeManager.secondaryTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HistoryPre() {
    HistoryScreen(rememberNavController())
}
