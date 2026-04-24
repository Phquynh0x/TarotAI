package com.example.tarorai

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.composables.icons.lucide.*
import com.example.tarorai.db.ReadingHistory
import com.example.tarorai.ui.theme.*
import com.example.tarorai.viewmodel.TarotViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(navController: NavController, viewModel: TarotViewModel) {
    val historyItems by viewModel.history.collectAsState()
    
    // Grouping logic
    val groupedHistory = remember(historyItems) {
        historyItems.sortedByDescending { it.timestamp }.groupBy {
            val date = Date(it.timestamp)
            val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.US)
            val today = SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(Date())
            if (sdf.format(date) == today) "TODAY" else sdf.format(date).uppercase()
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(BackgroundGradientTop, BackgroundGradientBottom))
            ),
        topBar = {
            HistoryTopBar(onBackClick = { navController.popBackStack() })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                HistoryHeader()
            }

            groupedHistory.forEach { (dateLabel, items) ->
                item {
                    Text(
                        text = dateLabel,
                        color = TextSecondary.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                    )
                }

                items(items) { history ->
                    HistoryItemCard(history, viewModel)
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                LoadOlderButton()
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun HistoryTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Lucide.ArrowLeft, contentDescription = "Back", tint = Color.White)
        }

        Text(
            text = "History",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            fontSize = 20.sp
        )

        Row {
            IconButton(onClick = { /* Filter */ }) {
                Icon(Lucide.SlidersHorizontal, contentDescription = "Filter", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { /* Search */ }) {
                Icon(Lucide.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun HistoryHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "THE PATH WALKED",
            color = TextSecondary,
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Past Divinations",
            color = TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
fun HistoryItemCard(history: ReadingHistory, viewModel: TarotViewModel) {
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    val timeString = timeFormat.format(Date(history.timestamp))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = Color(0xFF1C1E2B).copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = timeString,
                        color = TextSecondary.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (history.spreadType == "DAILY") "Daily Draw" else "3 Card Spread",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Icon(Lucide.ChevronRight, contentDescription = null, tint = TextSecondary.copy(alpha = 0.5f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Thumbnails
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                history.cardIds.take(3).forEach { cardId ->
                    val card = viewModel.getCardById(cardId)
                    if (card != null) {
                        Image(
                            painter = painterResource(id = card.imageRes),
                            contentDescription = card.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 50.dp, height = 75.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(0.5.dp, GoldSoft.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                        )
                    }
                }
                
                if (history.cardIds.size > 3) {
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 75.dp)
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "+${history.cardIds.size - 3}", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun LoadOlderButton() {
    Button(
        onClick = { /* Load more logic */ },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1E2A)),
        shape = CircleShape,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Text(
            text = "Load Older Wisdom",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
