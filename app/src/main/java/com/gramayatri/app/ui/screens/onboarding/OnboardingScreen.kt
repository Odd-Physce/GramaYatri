package com.gramayatri.app.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.gramayatri.app.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val gradient: List<Color>
)

val onboardingPages = listOf(
    OnboardingPage(
        icon = Icons.Filled.DirectionsBus,
        title = "Track Your Village Bus",
        subtitle = "Know exactly where your bus is, in real-time. No more waiting at the stop in uncertainty.",
        gradient = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF43A047))
    ),
    OnboardingPage(
        icon = Icons.Filled.People,
        title = "Community-Powered Updates",
        subtitle = "Neighbors report bus locations so you always have the latest info. Together we solve rural transit.",
        gradient = listOf(Color(0xFF0D47A1), Color(0xFF1565C0), Color(0xFF1976D2))
    ),
    OnboardingPage(
        icon = Icons.Filled.NotificationsActive,
        title = "Instant Alerts",
        subtitle = "Get notified about delays, cancellations, and route changes. Never miss your bus again.",
        gradient = listOf(Color(0xFFE65100), Color(0xFFEF6C00), Color(0xFFF57C00))
    ),
    OnboardingPage(
        icon = Icons.Filled.Map,
        title = "Live Route Map",
        subtitle = "See your route visualized on the map with live bus position and ETA for every village stop.",
        gradient = listOf(Color(0xFF4A148C), Color(0xFF6A1B9A), Color(0xFF7B1FA2))
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onSkip: () -> Unit
) {
    val pagerState = rememberPagerState { onboardingPages.size }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val onboardingPage = onboardingPages[page]
            OnboardingPageContent(page = onboardingPage)
        }

        // Top skip button
        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .padding(top = 32.dp)
        ) {
            Text("Skip", color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.SemiBold)
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pager indicator
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(onboardingPages.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) Color.White
                                else Color.White.copy(alpha = 0.4f)
                            )
                            .animateContentSize()
                            .width(if (isSelected) 28.dp else 8.dp)
                            .height(8.dp)
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            if (pagerState.currentPage == onboardingPages.size - 1) {
                // Last page — Get Started
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        "Get Started",
                        color = GreenPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, null, tint = GreenPrimary)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, Color.White)
                        ) {
                            Icon(Icons.Filled.ArrowBack, null, tint = Color.White)
                            Spacer(Modifier.width(4.dp))
                            Text("Back", color = Color.White)
                        }
                    } else Spacer(Modifier.width(80.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Next", color = GreenPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.ArrowForward, null, tint = GreenPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = page.gradient)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Animated icon container
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        page.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            Text(
                page.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                page.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }
    }
}
