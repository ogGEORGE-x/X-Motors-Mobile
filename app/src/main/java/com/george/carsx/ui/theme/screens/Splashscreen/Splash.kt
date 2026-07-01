package com.george.carsx.ui.theme.screens.Splashscreen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import com.george.carsx.navigation.ROUTE_HOME
import com.george.carsx.R

@Composable
fun SplashScreen(navController: NavHostController) {
    var startAnimation by remember { mutableStateOf(false) }
    
    // Infinite transition for the spinning animation
    val infiniteTransition = rememberInfiniteTransition(label = "tyre_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(3000) // Slightly longer splash to see the animation
        navController.navigate(ROUTE_HOME)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.shxdow),
            contentDescription = "logo",
            modifier = Modifier.size(300.dp)
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Custom spinning "tyre" indicator using carx drawable
        Image(
            painter = painterResource(R.drawable.redtyre),
            contentDescription = "loading",
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer(rotationZ = rotation)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Loading...",
            color = Color.Red,
            fontSize = 25.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Preview
@Composable
private fun SplashPrev() {
    SplashScreen(rememberNavController())
}