package com.example.ananya.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.data.model.SafetyInfo
import com.example.ananya.ui.theme.*

@Composable
fun SafetyScoreCard(safetyInfo: SafetyInfo, modifier: Modifier = Modifier) {
    val animatedScore by animateIntAsState(
        targetValue = safetyInfo.overallScore,
        animationSpec = tween(800),
        label = "score"
    )

    val scoreColor by animateColorAsState(
        targetValue = when {
            safetyInfo.overallScore >= 70 -> ScoreSafe
            safetyInfo.overallScore >= 45 -> ScoreModerate
            else -> ScoreDangerous
        },
        animationSpec = tween(600),
        label = "scoreColor"
    )

    val timeIcon = when {
        safetyInfo.timeOfDayFactor.startsWith("Day") -> Icons.Filled.WbSunny
        safetyInfo.timeOfDayFactor.startsWith("Evening") -> Icons.Filled.Brightness6
        else -> Icons.Filled.NightsStay
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Score circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(scoreColor.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = "$animatedScore",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Safety Score",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp
                    )
                    Text(
                        text = safetyInfo.recommendation,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }

                // Time of day badge
                Icon(
                    imageVector = timeIcon,
                    contentDescription = safetyInfo.timeOfDayFactor,
                    tint = SafeYellow,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Factor bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FactorChip("💡 ${safetyInfo.lightingScore}%", safetyInfo.lightingScore)
                FactorChip("👥 ${safetyInfo.crowdScore}%", safetyInfo.crowdScore)
                FactorChip("🏪 ${safetyInfo.shopScore}%", safetyInfo.shopScore)
                FactorChip("⚠️ ${safetyInfo.hazardScore}%", safetyInfo.hazardScore)
            }
        }
    }
}

@Composable
private fun FactorChip(label: String, value: Int) {
    val color = when {
        value >= 70 -> ScoreSafe
        value >= 45 -> ScoreModerate
        else -> ScoreDangerous
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f),
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = color,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}
