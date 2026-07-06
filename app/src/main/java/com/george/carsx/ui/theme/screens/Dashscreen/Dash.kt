package com.george.carsx.ui.theme.screens.Dashscreen

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashScreen(navController: NavHostController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    var selectedIndex by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val productViewModel = remember { ProductViewModel() }
    
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    var isHeaderExpanded by remember { mutableStateOf(false) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 5f && !isHeaderExpanded) {
                    isHeaderExpanded = true
                } else if (available.y < -5f && isHeaderExpanded) {
                    isHeaderExpanded = false
                }
                return Offset.Zero
            }
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!isPreview) {
            productViewModel.fetchCars(context)
            productViewModel.fetchFavorites()
        }
    }

    val categories = listOf("All", "Sedan", "Coupe", "SUV", "Hypercar", "Sports Car", "Truck")

    val filteredCars = productViewModel.cars.filter {
        (selectedCategory == "All" || it.carcategory.equals(selectedCategory, ignoreCase = true)) &&
        (it.carname.contains(search, ignoreCase = true) || 
         it.carcategory.contains(search, ignoreCase = true))
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = ThemeManager.surfaceColor,
                modifier = Modifier.width(320.dp)
            ) {
                NotificationDrawerContent()
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(nestedScrollConnection),
            containerColor = ThemeManager.backgroundColor,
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
                            selected = selectedIndex == index,
                            onClick = { 
                                selectedIndex = index
                                if (route != ROUTE_DASH) navController.navigate(route)
                            },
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
            ) {
                // Modern Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .heightIn(min = screenHeight * 0.15f)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (ThemeManager.isDarkMode) 
                                    listOf(Color(0xFF1B1F23), Color(0xFF111111)) 
                                else 
                                    listOf(Red.copy(alpha = 0.1f), Color.White)
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Discover Your",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ThemeManager.textColor.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Dream Car",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Red
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (ThemeManager.isDarkMode) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(onClick = { 
                                    scope.launch {
                                        drawerState.open()
                                    }
                                }) {
                                    Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = ThemeManager.textColor)
                                }
                            }
                        }
                        
                        AnimatedVisibility(
                            visible = isHeaderExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(24.dp))

                                // Sleek Search Bar
                                OutlinedTextField(
                                    value = search,
                                    onValueChange = { search = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("Search models, categories...", color = Color.Gray)
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = Red)
                                    },
                                    trailingIcon = {
                                        if (search.isNotEmpty()) {
                                            IconButton(onClick = { search = "" }) {
                                                Icon(Icons.Default.Close, contentDescription = null, tint = Color.Gray)
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = ThemeManager.textColor.copy(alpha = 0.05f),
                                        unfocusedContainerColor = ThemeManager.textColor.copy(alpha = 0.05f),
                                        focusedBorderColor = Red,
                                        unfocusedBorderColor = Color.Transparent,
                                        cursorColor = Red,
                                        focusedTextColor = ThemeManager.textColor,
                                        unfocusedTextColor = ThemeManager.textColor
                                    )
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Category Filter
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(categories) { category ->
                                        FilterChip(
                                            selected = selectedCategory == category,
                                            onClick = { selectedCategory = category },
                                            label = { Text(category) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Red,
                                                selectedLabelColor = Color.White,
                                                containerColor = ThemeManager.textColor.copy(alpha = 0.05f),
                                                labelColor = Color.Gray
                                            ),
                                            border = null,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Categories or Trending Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Trending Vehicles",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ThemeManager.textColor
                    )
                    Text(
                        text = "See All",
                        style = MaterialTheme.typography.labelLarge,
                        color = Red,
                        modifier = Modifier.clickable { }
                    )
                }

                // Modern Car Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredCars) { car ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.8f)
                        ) {
                            CarCard(
                                car = car, 
                                navController = navController,
                                isFavorite = productViewModel.isFavorite(car.id),
                                onFavoriteClick = { productViewModel.toggleFavorite(car.id, context) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationDrawerContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeManager.backgroundColor)
            .padding(24.dp)
    ) {
        Text(
            text = "Car News & Sales",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Red,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        val items = listOf(
            "Flash Sale: 2024 Toyota Vitz" to "KSh 1.2M - Limited time offer! Get the latest Vitz at a discounted price.",
            "Nissan X-Trail 2025 Review" to "The new X-Trail is here with better fuel efficiency and advanced tech.",
            "Top 5 Electric Cars in Kenya" to "Explore the best EVs currently available in the market for 2024.",
            "Fuel Prices Update" to "EPRA announces new fuel prices for the month. Petrol down by KSh 2.",
            "Maintenance Tips" to "How to keep your engine running smoothly during the rainy season."
        )

        items.forEach { (title, description) ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ThemeManager.surfaceColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ThemeManager.textColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeManager.secondaryTextColor
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Text(
            text = "Powered by CarsX News",
            style = MaterialTheme.typography.labelSmall,
            color = ThemeManager.secondaryTextColor.copy(alpha = 0.5f),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
fun CarCard(
    car: Cars, 
    navController: NavHostController,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(ROUTE_VIEW_CAR + "/${car.id}")
            },
        colors = CardDefaults.cardColors(
            containerColor = ThemeManager.surfaceColor
        ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(130.dp)) {
                AsyncImage(
                    model = car.imageurl,
                    contentDescription = car.carname,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Vehicle Type Badge
                Surface(
                    color = Red,
                    shape = RoundedCornerShape(topStart = 24.dp, bottomEnd = 12.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = car.carcategory.uppercase(),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 8.sp
                    )
                }

                // Favorite Overlay
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd)
                        .size(32.dp),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.5f)
                ) {
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) Red else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = car.carname,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeManager.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = car.cardescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeManager.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "KSh ${car.carprice}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Red
                )
            }
        }
    }
}

@Composable
fun AsyncImage(
    model: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    coil.compose.AsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Preview
@Composable
private fun DashPre() {
    DashScreen(rememberNavController())
}
