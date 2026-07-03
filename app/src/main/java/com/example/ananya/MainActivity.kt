package com.example.ananya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.ui.navigation.AnanyaApp
import com.example.ananya.ui.theme.*
import com.example.ananya.viewmodel.MapViewModel
import com.example.ananya.viewmodel.RouteViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val mapViewModel: MapViewModel by viewModels()
    private val routeViewModel: RouteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnanyaTheme {
                var showSplash by remember { mutableStateOf(true) }

                LaunchedEffect(Unit) {
                    delay(2500)
                    showSplash = false
                }

                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(tween(500)) togetherWith fadeOut(tween(500))
                    },
                    label = "splash"
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen()
                    } else {
                        AnanyaApp(
                            mapViewModel = mapViewModel,
                            routeViewModel = routeViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DarkBackground, DarkSurface)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = null,
                tint = NeonGreen,
                modifier = Modifier
                    .size(80.dp)
                    .scale(pulseScale)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "WalkWMe",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Safety-first navigation for everyone",
                fontSize = 15.sp,
                color = TextSecondaryDark,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = NeonGreen,
                modifier = Modifier.size(28.dp),
                strokeWidth = 2.dp
            )
        }

        // Bottom text
        Text(
            text = "WalkWMe · Safe Navigation",
            fontSize = 12.sp,
            color = TextSecondaryDark,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}