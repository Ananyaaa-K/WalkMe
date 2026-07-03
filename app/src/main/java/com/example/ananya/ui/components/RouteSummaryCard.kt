package com.example.ananya.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.ui.theme.*

@Composable
fun RouteSummaryCard(
    totalDistance: Double,
    estimatedTime: Int,
    safetyScore: Int,
    hazardCount: Int,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = DarkSurfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            val scoreColor = when {
                safetyScore >= 70 -> ScoreSafe
                safetyScore >= 45 -> ScoreModerate
                else -> ScoreDangerous
            }

            Text(
                text = "Distance: ${String.format("%.1f", totalDistance)} km",
                fontSize = 14.sp,
                color = TextPrimaryDark,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Time: $estimatedTime min",
                fontSize = 14.sp,
                color = TextPrimaryDark,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = "Safety Score: ",
                    fontSize = 14.sp,
                    color = TextPrimaryDark,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$safetyScore",
                    fontSize = 14.sp,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Extra route details
            val shopsText = if (safetyScore > 60) "+ Several shops on route" else "+ Few shops on route"
            Text(
                text = shopsText,
                fontSize = 13.sp,
                color = TextSecondaryDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "+ $hazardCount hazard${if (hazardCount == 1) "" else "s"} reported",
                fontSize = 13.sp,
                color = if (hazardCount > 0) SafeYellow else TextSecondaryDark
            )
        }
    }
}
