package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

data class HeroPromoSlide(
    val id: String,
    val badgeTag: String,
    val badgeColor: Color,
    val title: String,
    val highlightText: String,
    val description: String,
    val ctaText: String,
    val ctaIcon: ImageVector,
    val actionType: HeroActionType,
    val gradientColors: List<Color>,
    val iconVisual: ImageVector
)

enum class HeroActionType {
    REPAIR_BOOKING,
    EXPLORE_DEALS,
    REQUEST_QUOTE
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HeroSection(
    onNavigateToRepairBooking: () -> Unit,
    onExploreDeals: () -> Unit,
    onRequestQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val slides = remember {
        listOf(
            HeroPromoSlide(
                id = "slide_tech_sale",
                badgeTag = "🔥 MEGA TECH SALE",
                badgeColor = Color(0xFFF59E0B),
                title = "Alshifa Mobile & Electronics",
                highlightText = "Up to 40% OFF Accessories",
                description = "Genuine chargers, wireless earbuds & screen guards with shop warranty.",
                ctaText = "Shop Now",
                ctaIcon = Icons.Default.ShoppingBag,
                actionType = HeroActionType.EXPLORE_DEALS,
                gradientColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0369A1)),
                iconVisual = Icons.Default.Discount
            ),
            HeroPromoSlide(
                id = "slide_repair",
                badgeTag = "⚡ 60-MIN EXPRESS SERVICE",
                badgeColor = Color(0xFF38BDF8),
                title = "Cracked Screen or Battery Issue?",
                highlightText = "Same-Day Expert Phone Repair",
                description = "Original OEM displays, battery replacements & water damage fix in Taloja.",
                ctaText = "Book Repair",
                ctaIcon = Icons.Default.Build,
                actionType = HeroActionType.REPAIR_BOOKING,
                gradientColors = listOf(Color(0xFF0284C7), Color(0xFF0F172A), Color(0xFF090D16)),
                iconVisual = Icons.Default.Smartphone
            ),
            HeroPromoSlide(
                id = "slide_exchange",
                badgeTag = "♻️ INSTANT PHONE EXCHANGE",
                badgeColor = Color(0xFF4ADE80),
                title = "Upgrade Your Smartphone Today",
                highlightText = "Max Value for Old Devices",
                description = "Trade in any working or broken phone for instant cash or store discount.",
                ctaText = "Get Quote",
                ctaIcon = Icons.Default.SwapHoriz,
                actionType = HeroActionType.REQUEST_QUOTE,
                gradientColors = listOf(Color(0xFF14532D), Color(0xFF0F172A), Color(0xFF064E3B)),
                iconVisual = Icons.Default.CurrencyRupee
            )
        )
    }

    var currentSlideIndex by remember { mutableIntStateOf(0) }

    // Auto slide advancement every 5 seconds
    LaunchedEffect(currentSlideIndex) {
        delay(5000)
        currentSlideIndex = (currentSlideIndex + 1) % slides.size
    }

    val currentSlide = slides[currentSlideIndex]

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(currentSlide.gradientColors))
        ) {
            // Ambient Canvas Decorative Lighting Rings
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.85f, size.height * 0.2f)
                )
                drawCircle(
                    color = currentSlide.badgeColor.copy(alpha = 0.12f),
                    radius = size.width * 0.35f,
                    center = Offset(size.width * 0.95f, size.height * 0.8f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Animated Banner Content Slide Transition
                AnimatedContent(
                    targetState = currentSlide,
                    transitionSpec = { fadeIn() with fadeOut() },
                    label = "HeroSlideTransition"
                ) { slide ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Badge Tag
                            Surface(
                                color = slide.badgeColor.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, slide.badgeColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = slide.badgeTag,
                                    color = slide.badgeColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            // Headline
                            Text(
                                text = slide.title,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = slide.highlightText,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 22.sp
                            )

                            Text(
                                text = slide.description,
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 15.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Action Button
                            Button(
                                onClick = {
                                    when (slide.actionType) {
                                        HeroActionType.REPAIR_BOOKING -> onNavigateToRepairBooking()
                                        HeroActionType.EXPLORE_DEALS -> onExploreDeals()
                                        HeroActionType.REQUEST_QUOTE -> onRequestQuote()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = slide.badgeColor),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = slide.ctaIcon,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = slide.ctaText,
                                    color = Color(0xFF0F172A),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Visual Icon Badge Right
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = slide.iconVisual,
                                contentDescription = null,
                                tint = slide.badgeColor,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Carousel Dots & Arrow Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Page Indicator Dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        slides.forEachIndexed { index, _ ->
                            val isSelected = index == currentSlideIndex
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 22.dp else 7.dp)
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) currentSlide.badgeColor else Color.White.copy(alpha = 0.3f)
                                    )
                                    .clickable { currentSlideIndex = index }
                            )
                        }
                    }

                    // Next / Previous Manual Arrows
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable {
                                    currentSlideIndex = if (currentSlideIndex > 0) currentSlideIndex - 1 else slides.size - 1
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous Slide",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable {
                                    currentSlideIndex = (currentSlideIndex + 1) % slides.size
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next Slide",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
