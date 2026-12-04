package com.example.mxplayer.ui.comparison

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FeatureRowItem(
    val featureName: String,
    val guestAccess: Boolean,
    val loggedInAccess: Boolean
)

@Composable
fun FeatureComparisonScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val features = listOf(
        FeatureRowItem("Internal Videos", guestAccess = true, loggedInAccess = true),
        FeatureRowItem("Private Videos", guestAccess = false, loggedInAccess = true),
        FeatureRowItem("Downloads", guestAccess = false, loggedInAccess = true),
        FeatureRowItem("PlayLists", guestAccess = false, loggedInAccess = true),
        FeatureRowItem("Watch History", guestAccess = false, loggedInAccess = true),
        FeatureRowItem("Favorites", guestAccess = false, loggedInAccess = true),
        FeatureRowItem("Local Files", guestAccess = true, loggedInAccess = true),
        FeatureRowItem("Settings", guestAccess = true, loggedInAccess = true)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Guest vs Logged In Feature Comparison",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Table Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF00E5FF).copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Feature",
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1.5f)
                    )
                    Text(
                        text = "Guest User\n(Limited Access)",
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Logged In User\n(Full Access)",
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Table Rows
                features.forEachIndexed { index, row ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        Text(
                            text = row.featureName,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1.5f)
                        )

                        // Guest Status
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                            if (row.guestAccess) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Allowed", tint = Color(0xFF10B981))
                            } else {
                                Icon(Icons.Default.Cancel, contentDescription = "Denied", tint = Color(0xFFEF4444))
                            }
                        }

                        // Logged In Status
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                            if (row.loggedInAccess) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Allowed", tint = Color(0xFF10B981))
                            } else {
                                Icon(Icons.Default.Cancel, contentDescription = "Denied", tint = Color(0xFFEF4444))
                            }
                        }
                    }

                    if (index < features.size - 1) {
                        HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                    }
                }
            }
        }
    }
}
