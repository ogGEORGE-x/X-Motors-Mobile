package com.george.carsx.ui.theme.screens.Profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.george.carsx.data.ProductViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.george.carsx.navigation.*
import com.george.carsx.ui.theme.Red
import com.george.carsx.models.Cars
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.george.carsx.ui.theme.ThemeManager
import com.george.carsx.ui.theme.screens.Dashscreen.CarCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavHostController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    var isHeaderExpanded by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(4) }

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
    
    var userName by remember { mutableStateOf(if (isPreview) "John Doe" else "Loading...") }
    var userEmail by remember { mutableStateOf(if (isPreview) "johndoe@example.com" else "Loading...") }
    var profileImageUrl by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var userCars by remember { mutableStateOf(if (isPreview) listOf(
        Cars(id = "", carprice = "2,500,000", carname = "Mercedes Benz C200", cardescription = "2018 model, Silver color"),
        Cars(id = "", carprice = "1,800,000", carname = "Toyota Harrier", cardescription = "2015 model, Black color")
    ) else listOf<Cars>()) }

    val auth = remember {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }
    val currentUser = auth?.currentUser
    
    val productViewModel = remember { ProductViewModel() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            isUploading = true
            productViewModel.updateProfilePicture(it, context) { url ->
                isUploading = false
                if (url != null) {
                    profileImageUrl = url
                    Toast.makeText(context, "Profile picture updated", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(currentUser) {
        if (isPreview) return@LaunchedEffect
        productViewModel.fetchFavorites()
        currentUser?.let { user ->
            userEmail = user.email ?: ""
            val db = FirebaseFirestore.getInstance()
            db.collection("Users").document(user.uid).addSnapshotListener { snapshot, error ->
                if (snapshot != null && snapshot.exists()) {
                    userName = snapshot.getString("jina") ?: "User"
                    profileImageUrl = snapshot.getString("profileImageUrl") ?: ""
                }
            }
            db.collection("Cars").whereEqualTo("userId", user.uid).addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = mutableListOf<Cars>()
                    for (doc in snapshot.documents) {
                        val car = doc.toObject(Cars::class.java)
                        if (car != null) {
                            car.id = doc.id
                            list.add(car)
                        }
                    }
                    userCars = list
                }
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = ThemeManager.surfaceColor,
                modifier = Modifier.width(300.dp)
            ) {
                Column(modifier = Modifier.fillMaxHeight().padding(24.dp)) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ThemeManager.textColor,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    SettingsItem(Icons.Default.Palette, "Appearance", Red) {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                    SettingsItem(Icons.Default.Notifications, "Notifications", Red) {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                    SettingsItem(Icons.Default.Security, "Privacy & Security", Red) {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                    SettingsItem(Icons.AutoMirrored.Filled.HelpOutline, "Help Center", Red) {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    NavigationDrawerItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Red) },
                        label = { Text("Log Out", color = ThemeManager.textColor, fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            auth?.signOut()
                            navController.navigate(ROUTE_HOME) { popUpTo(0) }
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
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
                // Modern Profile Header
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
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = ThemeManager.textColor)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally, 
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isHeaderExpanded) 110.dp else 60.dp)
                                .clip(CircleShape)
                                .background(ThemeManager.textColor.copy(alpha = 0.1f))
                                .clickable { launcher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (profileImageUrl.isNotEmpty()) {
                                Image(
                                    painter = rememberAsyncImagePainter(profileImageUrl),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(if (isHeaderExpanded) 60.dp else 30.dp),
                                    tint = ThemeManager.textColor.copy(alpha = 0.7f)
                                )
                            }
                            if (isUploading) CircularProgressIndicator(color = Red, modifier = Modifier.size(if (isHeaderExpanded) 110.dp else 60.dp))
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = userName,
                            style = if (isHeaderExpanded) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ThemeManager.textColor
                        )
                        
                        AnimatedVisibility(
                            visible = isHeaderExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ThemeManager.secondaryTextColor
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = { navController.navigate(ROUTE_EDIT_PROFILE) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemeManager.textColor.copy(alpha = 0.1f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp).weight(1f)
                                    ) {
                                        Text("Edit Profile", color = ThemeManager.textColor)
                                    }

                                    Button(
                                        onClick = { navController.navigate(ROUTE_HISTORY) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Red),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp).weight(1f)
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Orders", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Listings Section
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Inventory",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ThemeManager.textColor
                        )
                        Surface(
                            color = Red.copy(alpha = 0.1f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${userCars.size} Items",
                                color = Red,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (userCars.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = ThemeManager.secondaryTextColor.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No listings yet", color = ThemeManager.secondaryTextColor)
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(userCars) { car ->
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
}

@Composable
fun SettingsItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    NavigationDrawerItem(
        icon = { Icon(icon, contentDescription = null, tint = tint) },
        label = { Text(label, color = ThemeManager.textColor.copy(alpha = 0.8f)) },
        selected = false,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent),
        modifier = Modifier.semantics { contentDescription = "Open $label Settings" }
    )
}

@Preview
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(rememberNavController())
}
