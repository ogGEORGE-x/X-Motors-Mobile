package com.george.carsx.ui.theme.screens.Settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    var darkMode by remember { mutableStateOf(ThemeManager.isDarkMode) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var locationServices by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SETTINGS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor) },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.semantics { contentDescription = "Back to Profile" }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = ThemeManager.textColor)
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
                .padding(24.dp)
        ) {
            SettingsSectionTitle("Preferences")
            
            SettingsToggleItem(
                icon = Icons.Default.DarkMode,
                label = "Dark Mode",
                description = "Enable dark theme across the app",
                checked = darkMode,
                onCheckedChange = { 
                    darkMode = it
                    ThemeManager.isDarkMode = it
                }
            )
            
            SettingsToggleItem(
                icon = Icons.Default.Notifications,
                label = "Push Notifications",
                description = "Receive alerts for car sales and news",
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )

            Spacer(modifier = Modifier.height(32.dp))
            SettingsSectionTitle("Privacy & Security")
            
            SettingsToggleItem(
                icon = Icons.Default.LocationOn,
                label = "Location Services",
                description = "Show cars available near your location",
                checked = locationServices,
                onCheckedChange = { locationServices = it }
            )
            
            SettingsNavigationItem(
                icon = Icons.Default.Security,
                label = "Privacy Policy",
                onClick = { /* Navigate to Privacy Policy web view */ }
            )

            Spacer(modifier = Modifier.height(32.dp))
            SettingsSectionTitle("Support")
            
            SettingsNavigationItem(
                icon = Icons.Default.HelpOutline,
                label = "Help Center",
                onClick = { /* Navigate to Help */ }
            )
            
            SettingsNavigationItem(
                icon = Icons.Default.Info,
                label = "About CarsX",
                onClick = { /* Show app version info */ }
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "Version 1.0.2 (Build 2405)",
                style = MaterialTheme.typography.labelSmall,
                color = ThemeManager.secondaryTextColor,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Red,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = ThemeManager.surfaceColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onCheckedChange(!checked) }
            .semantics { contentDescription = "$label toggle" }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ThemeManager.textColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, color = ThemeManager.textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = description, color = ThemeManager.secondaryTextColor, fontSize = 12.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Red,
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = Color.DarkGray
                )
            )
        }
    }
}

@Composable
fun SettingsNavigationItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        color = ThemeManager.surfaceColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Go to $label" }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ThemeManager.textColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, color = ThemeManager.textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ThemeManager.secondaryTextColor)
        }
    }
}
