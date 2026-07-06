package com.george.carsx.ui.theme.screens.Chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.george.carsx.data.ChatViewModel
import com.george.carsx.data.ProductViewModel
import com.george.carsx.models.Cars
import com.george.carsx.models.Message
import com.george.carsx.ui.theme.Red
import com.george.carsx.ui.theme.ThemeManager
import com.george.carsx.ui.theme.screens.Dashscreen.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavHostController, sellerId: String, carId: String) {
    val chatViewModel = remember { ChatViewModel() }
    val productViewModel = remember { ProductViewModel() }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    
    var messageText by remember { mutableStateOf("") }
    var car by remember { mutableStateOf<Cars?>(null) }
    var otherUserName by remember { mutableStateOf("Loading...") }

    LaunchedEffect(carId, sellerId) {
        productViewModel.getCarById(carId) { car = it }
        chatViewModel.listenForMessages(sellerId, carId)
        
        // Fetch other user's name
        val db = FirebaseFirestore.getInstance()
        db.collection("Users").document(sellerId).get().addOnSuccessListener { snapshot ->
            otherUserName = snapshot.getString("jina") ?: "User"
        }
    }

    Scaffold(
        containerColor = ThemeManager.backgroundColor,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Red.copy(alpha = 0.1f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Red, modifier = Modifier.padding(8.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = otherUserName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeManager.textColor
                                )
                                Text(
                                    text = if (currentUserId == sellerId) "Buyer" else "Seller",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ThemeManager.secondaryTextColor
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = ThemeManager.textColor)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ThemeManager.surfaceColor)
                )
                
                // Vehicle Context Card
                if (car != null) {
                    Surface(
                        color = ThemeManager.surfaceColor,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = car!!.imageurl,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(car!!.carname, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ThemeManager.textColor)
                                Text("KSh ${car!!.carprice}", style = MaterialTheme.typography.bodySmall, color = Red, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = ThemeManager.surfaceColor,
                tonalElevation = 8.dp,
                modifier = Modifier.imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...", color = ThemeManager.secondaryTextColor) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ThemeManager.textColor.copy(alpha = 0.05f),
                            unfocusedContainerColor = ThemeManager.textColor.copy(alpha = 0.05f),
                            focusedBorderColor = Red,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = ThemeManager.textColor,
                            unfocusedTextColor = ThemeManager.textColor
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    FloatingActionButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                chatViewModel.sendMessage(sellerId, messageText, carId)
                                messageText = ""
                            }
                        },
                        containerColor = Red,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "send")
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(chatViewModel.messages) { message ->
                MessageBubble(
                    message = message,
                    isMine = message.senderId == currentUserId
                )
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, isMine: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isMine) Red else ThemeManager.surfaceColor,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 0.dp,
                bottomEnd = if (isMine) 0.dp else 16.dp
            ),
            border = if (isMine) null else androidx.compose.foundation.BorderStroke(1.dp, ThemeManager.textColor.copy(alpha = 0.05f))
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = if (isMine) Color.White else ThemeManager.textColor,
                fontSize = 15.sp
            )
        }
    }
}
