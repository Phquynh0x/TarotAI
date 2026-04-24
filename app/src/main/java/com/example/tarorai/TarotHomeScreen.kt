package com.example.tarorai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.tarorai.ui.theme.*
import kotlinx.coroutines.delay


@Composable
fun TarotHomeScreen(navController: NavController) {
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        isLoaded = true
    }

    Scaffold(
        floatingActionButton = {
            val scale by animateFloatAsState(
                targetValue = if (isLoaded) 1f else 0.8f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "fab_scale"
            )
            FloatingActionButton(
                onClick = { /* Magic action */ },
                shape = CircleShape,
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .size(64.dp)
                    .scale(scale)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                listOf(GlowPurple, PrimaryPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Lucide.Sparkles,
                        contentDescription = "Magic Button",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(BackgroundGradientTop, BackgroundGradientBottom)
                    )
                )
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            TarotTopAppBar()
            
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 100.dp)
            ) {
                GreetingSection()
                MenuCards(navController)
                Spacer(modifier = Modifier.height(32.dp))
                CardOfTheWeekSection()
            }
        }
    }
}

@Composable
private fun TarotTopAppBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = { /* Handle back */ }) {
            Icon(
                imageVector = Lucide.ArrowLeft,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        
        Text(
            text = "Tarot Insight",
            color = Gold,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp
        )
        
        Surface(
            shape = CircleShape,
            color = PrimaryPurple.copy(alpha = 0.2f),
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Lucide.User,
                contentDescription = "Profile",
                tint = Color.White,
                modifier = Modifier.padding(6.dp)
            )
        }
    }
}

@Composable
private fun GreetingSection() {
    Column(
        modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
    ) {
        Text(
            text = "Good Evening ✨",
            color = TextPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "What would you like to discover today?",
            color = TextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun MenuCards(navController: NavController) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(150)
        isVisible = true
    }

    Column {
        val items = listOf(
            Triple("Daily Card", "SINGLE INSIGHT FOR YOUR DAY", Lucide.Sparkles),
            Triple("1 Card Reading", "FOCUS ON A SPECIFIC QUESTION", Lucide.CreditCard),
            Triple("3 Card Spread", "PAST, PRESENT, AND FUTURE", Lucide.Sparkles),
            Triple("History", "REVIEW YOUR JOURNEY", Lucide.History)
        )

        items.forEachIndexed { index, item ->
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(
                    animationSpec = tween(durationMillis = 300, delayMillis = index * 100)
                ) + slideInVertically(
                    initialOffsetY = { 50 },
                    animationSpec = tween(durationMillis = 400, delayMillis = index * 100)
                )
            ) {
                TarotMenuCard(
                    title = item.first,
                    subtitle = item.second,
                    icon = item.third,
                    onClick = {
                        when (item.first) {
                            "Daily Card", "1 Card Reading" -> navController.navigate("daily_guidance")
                            "3 Card Spread" -> navController.navigate("tarot_insight")
                            "History" -> navController.navigate("history")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CardOfTheWeekSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "CARD OF THE WEEK",
            color = Gold,
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Box(
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            TarotFeaturedCard()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TarotHomeScreenPreview() {
    val navController = rememberNavController()
    TarotHomeScreen(navController)
    MenuCards(navController)
}
