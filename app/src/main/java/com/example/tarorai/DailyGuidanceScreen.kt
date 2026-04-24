package com.example.tarorai

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.composables.icons.lucide.*
import com.example.tarorai.data.TarotCard
import com.example.tarorai.ui.theme.*
import com.example.tarorai.viewmodel.DailyReadingState
import com.example.tarorai.viewmodel.TarotViewModel
import kotlinx.coroutines.delay

@Composable
fun DailyGuidanceScreen(navController: NavController, viewModel: TarotViewModel? = null) {
    val state by viewModel?.dailyReadingState?.collectAsState() ?: remember { mutableStateOf(DailyReadingState.Initial) }
    val isCardDrawn = state is DailyReadingState.Revealed

    val backgroundGradient = if (isCardDrawn) {
        listOf(Color(0xFF2E094E), Color(0xFF13141F)) // Deep purple to dark
    } else {
        listOf(BackgroundGradientTop, BackgroundGradientBottom)
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(backgroundGradient))
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DailyGuidanceTopBar(
                onBackClick = { navController.popBackStack() },
                isResultState = isCardDrawn
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (val currentState = state) {
                    is DailyReadingState.Initial -> {
                        FanSpreadView {
                            viewModel?.drawDailyCard()
                        }
                    }
                    is DailyReadingState.Loading -> {
                        Spacer(modifier = Modifier.height(200.dp))
                        CircularProgressIndicator(color = Gold)
                    }
                    is DailyReadingState.Revealed -> {
                        SingleCardResultView(
                            navController = navController,
                            card = currentState.card,
                            onDrawAgain = { viewModel?.resetDailyReading() },
                            onSave = { viewModel?.saveDailyReading(currentState.card) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FanSpreadView(onCardSelected: () -> Unit) {
    // 9 cards in the fan
    val cardCount = 9
    val centerIndex = cardCount / 2
    val totalSpreadDegrees = 80f // total arc
    val rotationStep = totalSpreadDegrees / (cardCount - 1)

    // Track whether the fan has opened and which card is selected
    var fanOpened by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(-1) }

    // Open the fan on first composition
    LaunchedEffect(Unit) {
        delay(300)
        fanOpened = true
    }

    // When a card is selected, wait for its fly-up animation then trigger draw
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) {
            delay(600)
            onCardSelected()
        }
    }

    // Animate each card's rotation for fanning out
    val rotations = (0 until cardCount).map { i ->
        val targetRot = -totalSpreadDegrees / 2f + rotationStep * i
        animateFloatAsState(
            targetValue = if (fanOpened) targetRot else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "fanRot_$i"
        )
    }

    // Animate selected card lifting up
    val liftOffsets = (0 until cardCount).map { i ->
        animateFloatAsState(
            targetValue = if (selectedIndex == i) -180f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "lift_$i"
        )
    }

    // Animate non-selected cards fading out
    val alphas = (0 until cardCount).map { i ->
        animateFloatAsState(
            targetValue = if (selectedIndex >= 0 && selectedIndex != i) 0.2f else 1f,
            animationSpec = tween(400),
            label = "alpha_$i"
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = if (selectedIndex < 0) "Focus on your question..." else "Your card has been chosen...",
        color = TextSecondary,
        fontSize = 18.sp,
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Italic,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = if (selectedIndex < 0) "TAP A CARD TO REVEAL YOUR FATE" else "AWAITING REVELATION...",
        color = GoldSoft.copy(alpha = 0.7f),
        fontSize = 10.sp,
        letterSpacing = 2.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(80.dp))

    // Fan container — cards pivot from a point below the bottom of the card
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
    ) {
        // Draw cards back-to-front so center card is on top
        (cardCount - 1 downTo 0).forEach { i ->
            val rotation = rotations[i].value
            val lift = liftOffsets[i].value
            val alpha = alphas[i].value

            // Cards further from center dip slightly in Y
            val distFromCenter = (i - centerIndex).toFloat() / centerIndex
            val baseYOffset = distFromCenter * distFromCenter * 20f

            Surface(
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(2f / 3.2f)
                    .graphicsLayer {
                        rotationZ = rotation
                        translationY = baseYOffset * density + lift
                        // Pivot at the very bottom-center of the card — simulates holding a fan
                        transformOrigin = TransformOrigin(0.5f, 1.6f)
                        this.alpha = alpha
                        // Scale up selected card slightly
                        val scale = if (selectedIndex == i) 1.1f else 1f
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = selectedIndex < 0 && fanOpened) {
                        selectedIndex = i
                    },
                color = Color(0xFF1A1A2E),
                border = BorderStroke(
                    width = if (selectedIndex == i) 1.5.dp else 0.5.dp,
                    color = if (selectedIndex == i) GoldSoft else GoldSoft.copy(alpha = 0.25f)
                )
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    // Inner decorative border
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                            .border(0.5.dp, GoldSoft.copy(alpha = 0.15f), RoundedCornerShape(7.dp))
                    )
                    // Sparkle icon
                    Icon(
                        imageVector = Lucide.Sparkles,
                        contentDescription = null,
                        tint = if (selectedIndex == i) GoldSoft else GoldSoft.copy(alpha = 0.15f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(48.dp))

    // Footer divider
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        Box(modifier = Modifier.height(1.dp).weight(1f).background(CardStroke.copy(alpha = 0.5f)))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "THE ORACLE IS LISTENING",
            color = TextSecondary.copy(alpha = 0.5f),
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(16.dp))
        Box(modifier = Modifier.height(1.dp).weight(1f).background(CardStroke.copy(alpha = 0.5f)))
    }

    Spacer(modifier = Modifier.height(48.dp))
}

@Composable
fun CardBackDesign() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Inner border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .border(1.dp, GoldSoft.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
        )

        // Stars around
        Icon(
            imageVector = Lucide.Sun,
            contentDescription = null,
            tint = GoldSoft.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(48.dp)
                .size(16.dp)
        )

        // Center Icon
        Icon(
            imageVector = Lucide.Sparkles,
            contentDescription = null,
            tint = GoldSoft,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-20).dp)
                .size(48.dp)
        )

        // Bottom Text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
        ) {
            Icon(
                imageVector = Lucide.Sun,
                contentDescription = null,
                tint = GoldSoft.copy(alpha = 0.4f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "THE MYSTERY AWAITS",
                color = GoldSoft,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SingleCardResultView(navController: NavController, card: TarotCard, onDrawAgain: () -> Unit, onSave: () -> Unit) {
    var flipped by remember { mutableStateOf(false) }

    // Trigger flip animation on mount
    LaunchedEffect(Unit) {
        delay(100)
        flipped = true
    }

    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "FlipAnimation"
    )

    Spacer(modifier = Modifier.height(16.dp))

    // 3D Flip Card Container
    Box(
        modifier = Modifier
            .width(280.dp)
            .aspectRatio(2f / 3.2f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            },
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            // Card Back
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1E1E2A),
                border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.3f))
            ) {
                CardBackDesign()
            }
        } else {
            // Card Front (Reversed to correct mirroring from rotation)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                Image(
                    painter = painterResource(id = card.imageRes),
                    contentDescription = card.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, GoldSoft.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                )
                // Badge
                Surface(
                    color = Color(0xFF1E1E1E).copy(alpha = 0.8f),
                    shape = RoundedCornerShape(topStart = 16.dp, bottomEnd = 16.dp),
                    modifier = Modifier.padding(1.dp)
                ) {
                    Text(
                        text = card.arcanaType.name.replace("_", " "),
                        color = GoldSoft,
                        fontSize = 8.sp,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(32.dp))

    Text(
        text = "TODAY'S REFLECTION",
        color = Color(0xFFAFA9D1),
        fontSize = 10.sp,
        letterSpacing = 2.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = card.name,
        color = TextPrimary,
        fontSize = 36.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif
    )

    Spacer(modifier = Modifier.height(16.dp))

    Icon(
        imageVector = Lucide.Sparkles,
        contentDescription = null,
        tint = GoldSoft,
        modifier = Modifier.size(16.dp)
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Detail Box
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1C1E2B)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "The Essence",
                color = GoldSoft,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Serif
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = card.essence,
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "The Message",
                color = GoldSoft,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = card.message,
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(32.dp))

    // Save Reading Button
    Button(
        onClick = onSave,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF13141F)),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Lucide.Save,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Save Reading",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Spacer(modifier = Modifier.height(32.dp))

    // Bottom Action Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onDrawAgain) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Lucide.RotateCcw,
                    contentDescription = null,
                    tint = GoldSoft,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DRAW AGAIN",
                    color = GoldSoft,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
        
        TextButton(onClick = { navController.popBackStack("home", inclusive = false) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Lucide.House,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BACK HOME",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(48.dp))
}

@Composable
fun DailyGuidanceTopBar(onBackClick: () -> Unit, isResultState: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Lucide.ArrowLeft,
                contentDescription = "Back",
                tint = Color(0xFFAFA9D1)
            )
        }

        Text(
            text = "Tarot Insight",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            fontSize = 18.sp
        )

        IconButton(onClick = { /* Action */ }) {
            if (isResultState) {
                Icon(
                    imageVector = Lucide.EllipsisVertical,
                    contentDescription = "More",
                    tint = Color(0xFFAFA9D1),
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Lucide.Sparkles,
                    contentDescription = "Sparkles",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview
@Composable
fun DailyGuidanceScreenPreview() {
    TarorAITheme {
        DailyGuidanceScreen(rememberNavController())
    }
}
