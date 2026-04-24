package com.example.tarorai

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
import com.example.tarorai.viewmodel.TarotViewModel
import com.example.tarorai.viewmodel.ThreeCardReadingState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun TarotInsightScreen(navController: NavController, viewModel: TarotViewModel? = null) {
    val state by viewModel?.threeCardReadingState?.collectAsState() ?: remember { mutableStateOf(ThreeCardReadingState.Initial) }
    val isReadingStarted = state !is ThreeCardReadingState.Initial

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BackgroundGradientTop, BackgroundGradientBottom))
            ),
        bottomBar = { if (!isReadingStarted) InsightBottomNavigationBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            InsightTopBar(
                onBackClick = { navController.popBackStack() },
                showSparkle = isReadingStarted
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (val currentState = state) {
                    is ThreeCardReadingState.Initial -> {
                        TarotInitialSpreadView { viewModel?.startShuffle() }
                    }
                    is ThreeCardReadingState.Shuffling -> {
                        TarotShufflingView()
                    }
                    is ThreeCardReadingState.Dealing -> {
                        TarotDealingView()
                    }
                    is ThreeCardReadingState.Dealt -> {
                        TarotDealtSpreadView(
                            navController = navController,
                            cards = currentState.cards,
                            flippedStates = currentState.flipped,
                            onCardClick = { index -> viewModel?.flipCard(index) },
                            onDrawAgain = { viewModel?.resetThreeCardReading() },
                            onSave = { viewModel?.saveThreeCardReading(currentState.cards) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarotInitialSpreadView(onStartReading: () -> Unit) {
    Spacer(modifier = Modifier.height(24.dp))
    Text(
        text = "Past – Present –\nFuture",
        color = TextPrimary,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif,
        textAlign = TextAlign.Center,
        lineHeight = 36.sp
    )
    Spacer(modifier = Modifier.height(16.dp))
    Text(
        text = "A timeless journey through the threads\nof your fate. Seek clarity across the\nthree pillars of existence.",
        color = TextSecondary,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        lineHeight = 20.sp
    )
    Spacer(modifier = Modifier.height(48.dp))

    TarotPlaceholderCard(icon = Lucide.History, title = "PAST", subtitle = "What shaped your situation", iconTint = GoldSoft)
    Spacer(modifier = Modifier.height(32.dp))
    TarotPlaceholderCard(icon = Lucide.Zap, title = "PRESENT", subtitle = "Your current energy", iconTint = Color(0xFFD0BFFF))
    Spacer(modifier = Modifier.height(32.dp))
    TarotPlaceholderCard(icon = Lucide.Sparkles, title = "FUTURE", subtitle = "Where things are heading", iconTint = GoldSoft)

    Spacer(modifier = Modifier.height(48.dp))
    Button(
        onClick = onStartReading,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Gold),
        modifier = Modifier.width(260.dp).height(56.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Start Reading", color = Color(0xFF1E1E1E), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Lucide.Sparkles, contentDescription = null, tint = Color(0xFF1E1E1E), modifier = Modifier.size(18.dp))
        }
    }
    Spacer(modifier = Modifier.height(32.dp))
}

@Composable
fun TarotShufflingView() {
    Spacer(modifier = Modifier.height(64.dp))
    Text(
        text = "Xáo bài...",
        color = TextPrimary,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Serif
    )
    Spacer(modifier = Modifier.height(120.dp))

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        repeat(5) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "Shuffling")
            val offsetX by infiniteTransition.animateFloat(
                initialValue = -20f,
                targetValue = 20f,
                animationSpec = infiniteRepeatable(
                    animation = tween(150 + index * 50, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "ShakeX"
            )
            val offsetY by infiniteTransition.animateFloat(
                initialValue = -10f,
                targetValue = 10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(200 + index * 30, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "ShakeY"
            )

            Surface(
                modifier = Modifier
                    .width(180.dp)
                    .aspectRatio(2f / 3.2f)
                    .offset(x = offsetX.dp, y = (offsetY - (index * 2)).dp)
                    .graphicsLayer { rotationZ = (index - 2) * 2f },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1E1E2A),
                border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.3f))
            ) {
                CardBackDesignMini()
            }
        }
    }
}

@Composable
fun TarotDealingView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(100.dp))
        
        // Final positions for cards (matching the layout in TarotDealtSpreadView)
        // Card height is roughly 180dp * 1.6 = 288dp. Spacing is ~40dp.
        val cardSpacing = 420f // Sufficient space for card + gap in pixels/dp approx

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            repeat(3) { index ->
                val animatableY = remember { Animatable(-300f) } // Start from top stack
                val animatableX = remember { Animatable(Random.nextInt(-50, 50).toFloat()) }
                val animatableRotate = remember { Animatable(Random.nextInt(-10, 10).toFloat()) }
                val animatableAlpha = remember { Animatable(0f) }

                LaunchedEffect(Unit) {
                    delay(index * 400L) // Slower sequence for better impact
                    launch {
                        animatableAlpha.animateTo(1f, tween(300))
                    }
                    launch {
                        animatableX.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                    }
                    launch {
                        animatableRotate.animateTo(0f, spring(stiffness = Spring.StiffnessLow))
                    }
                    animatableY.animateTo(
                        targetValue = (index * cardSpacing),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }

                Surface(
                    modifier = Modifier
                        .width(200.dp)
                        .aspectRatio(2f / 3.2f)
                        .graphicsLayer {
                            translationY = animatableY.value
                            translationX = animatableX.value
                            rotationZ = animatableRotate.value
                            alpha = animatableAlpha.value
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E1E2A),
                    border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.3f))
                ) {
                    CardBackDesignMini()
                }
            }
        }
    }
}

@Composable
fun TarotDealtSpreadView(
    navController: NavController,
    cards: List<TarotCard>,
    flippedStates: List<Boolean>,
    onCardClick: (Int) -> Unit,
    onDrawAgain: () -> Unit,
    onSave: () -> Unit
) {
    val allFlipped = flippedStates.all { it }
    
    Spacer(modifier = Modifier.height(16.dp))
    Text(text = "DẠNG THỎA HIỆP", color = GoldSoft, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.SemiBold)
    Text(text = "Kết Quả Trải Bài", color = TextPrimary, fontSize = 32.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)

    Spacer(modifier = Modifier.height(48.dp))

    // Past
    InteractiveCard(sectionName = "QUÁ KHỨ", card = cards[0], isFlipped = flippedStates[0], onClick = { onCardClick(0) })
    // Present
    InteractiveCard(sectionName = "HIỆN TẠI", card = cards[1], isFlipped = flippedStates[1], onClick = { onCardClick(1) })
    // Future
    InteractiveCard(sectionName = "TƯƠNG LAI", card = cards[2], isFlipped = flippedStates[2], onClick = { onCardClick(2) })

    AnimatedVisibility(
        visible = allFlipped,
        enter = expandVertically() + fadeIn()
    ) {
        UnifiedMessageCard(cards)
    }

    Spacer(modifier = Modifier.height(32.dp))
    if (allFlipped) {
        Button(
            onClick = onSave,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier.width(220.dp).height(50.dp).background(Brush.horizontalGradient(listOf(GlowPurple, PrimaryPurple)), CircleShape)
        ) {
            Icon(Lucide.Bookmark, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Lưu Kết Quả", color = Color.White, fontSize = 14.sp)
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    TextButton(onClick = onDrawAgain, modifier = Modifier.width(220.dp).height(50.dp).background(Color(0xFF13141F), CircleShape)) {
        Icon(Lucide.RotateCcw, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Rút Lại", color = TextSecondary, fontSize = 14.sp)
    }
    Spacer(modifier = Modifier.height(48.dp))
}

@Composable
fun InteractiveCard(sectionName: String, card: TarotCard, isFlipped: Boolean, onClick: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "Flip"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 40.dp)) {
        Text(text = sectionName, color = GoldSoft, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .width(240.dp)
                .aspectRatio(2f / 3.4f)
                .graphicsLayer { 
                    rotationY = rotation
                    cameraDistance = 12f * density 
                }
                .clickable { if (!isFlipped) onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (rotation <= 90f) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E1E2A),
                    border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.3f))
                ) {
                    CardBackDesignMini()
                }
            } else {
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }) {
                    Image(
                        painter = painterResource(id = card.imageRes),
                        contentDescription = card.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).border(2.dp, GoldSoft.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    )
                }
            }
        }

        if (isFlipped) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = card.name, color = GoldSoft, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text(text = card.essence, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
        }
    }
}

@Composable
fun UnifiedMessageCard(cards: List<TarotCard>) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), shape = RoundedCornerShape(16.dp), color = Color(0xFF1C1E2B)) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.Sparkles, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "THÔNG ĐIỆP TỔNG HỢP", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Quá trình chuyển đổi từ ${cards[0].name} sang ${cards[2].name} cho thấy một hành trình tâm linh sâu sắc. Năng lượng hiện tại từ ${cards[1].name} sẽ là chìa khóa để bạn đạt được sự viên mãn.",
                color = TextPrimary, fontSize = 16.sp, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, lineHeight = 24.sp
            )
        }
    }
}

@Composable
fun CardBackDesignMini() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Icon(Lucide.Sparkles, contentDescription = null, tint = GoldSoft.copy(alpha = 0.2f), modifier = Modifier.size(48.dp))
        Box(modifier = Modifier.fillMaxSize().padding(8.dp).border(1.dp, GoldSoft.copy(alpha = 0.1f), RoundedCornerShape(8.dp)))
    }
}

@Composable
fun TarotPlaceholderCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, iconTint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.width(180.dp).aspectRatio(2f / 3.2f),
            shape = RoundedCornerShape(16.dp),
            color = CardBackground.copy(alpha = 0.8f),
            border = BorderStroke(1.dp, CardStroke)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = title, color = iconTint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(text = subtitle, color = TextPrimary, fontSize = 14.sp)
    }
}

@Composable
fun InsightTopBar(onBackClick: () -> Unit, showSparkle: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBackClick) { Icon(Lucide.ArrowLeft, contentDescription = null, tint = Color(0xFFAFA9D1)) }
        Spacer(modifier = Modifier.weight(1f))
        Text(text = "Tarot Insight", color = Gold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, fontSize = 18.sp)
        Spacer(modifier = Modifier.weight(1f))
        if (showSparkle) Icon(Lucide.Sparkles, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(48.dp).padding(12.dp))
        else Spacer(modifier = Modifier.width(48.dp))
    }
}

@Composable
fun InsightBottomNavigationBar() {
    NavigationBar(containerColor = Color(0xFF13141F), contentColor = TextSecondary) {
        NavigationBarItem(icon = { Icon(Lucide.Sparkles, contentDescription = null, modifier = Modifier.size(24.dp)) }, label = { Text("DAILY", fontSize = 10.sp) }, selected = true, onClick = {})
        NavigationBarItem(icon = { Icon(Lucide.BookOpen, contentDescription = null, modifier = Modifier.size(24.dp)) }, label = { Text("LIBRARY", fontSize = 10.sp) }, selected = false, onClick = {})
        NavigationBarItem(icon = { Icon(Lucide.Moon, contentDescription = null, modifier = Modifier.size(24.dp)) }, label = { Text("MOON", fontSize = 10.sp) }, selected = false, onClick = {})
    }
}
