package com.example.ananya.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ananya.data.model.HazardType
import com.example.ananya.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardReportSheet(
    onDismiss: () -> Unit,
    onReport: (HazardType) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Report a Safety Hazard",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap the hazard type at your current location",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Row 1: Broken Streetlight, Aggressive Dogs, Unsafe Crowd
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HazardTypeButton(
                    icon = Icons.Filled.Lightbulb,
                    label = "Broken\nStreetlight",
                    color = HazardBrokenLight,
                    onClick = { onReport(HazardType.BROKEN_STREETLIGHT) }
                )
                HazardTypeButton(
                    icon = Icons.Filled.Pets,
                    label = "Aggressive\nDogs",
                    color = HazardAggressiveDog,
                    onClick = { onReport(HazardType.AGGRESSIVE_DOGS) }
                )
                HazardTypeButton(
                    icon = Icons.Filled.Group,
                    label = "Unsafe\nCrowd",
                    color = HazardUnsafeCrowd,
                    onClick = { onReport(HazardType.UNSAFE_CROWD) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Row 2: Dark Alley, No Sidewalk
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HazardTypeButton(
                    icon = Icons.Filled.DarkMode,
                    label = "Dark\nAlley",
                    color = HazardDarkAlley,
                    onClick = { onReport(HazardType.DARK_ALLEY) }
                )
                HazardTypeButton(
                    icon = Icons.Filled.DirectionsWalk,
                    label = "No\nSidewalk",
                    color = HazardNoSidewalk,
                    onClick = { onReport(HazardType.NO_SIDEWALK) }
                )
                // Empty spacer for alignment
                Spacer(modifier = Modifier.width(80.dp))
            }
        }
    }
}

@Composable
private fun HazardTypeButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(color.copy(alpha = 0.12f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.widthIn(max = 80.dp)
        )
    }
}
