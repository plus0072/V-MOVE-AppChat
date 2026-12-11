package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SummaryStat
import com.example.model.activityStyleFor
import com.example.ui.components.ActivityBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.SearchFieldBar
import com.example.ui.theme.KittyLavender
import com.example.ui.theme.KittyPink
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.LineGreenDark
import com.example.ui.theme.RoseAlert
import com.example.viewmodel.CrmUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SummaryScreen(
    uiState: CrmUiState,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val numberFmt = NumberFormat.getNumberInstance(Locale.US)

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cute Kitty Total Bookings Hero Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(KittyPink, KittyLavender)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🐾 ยอดจองรวมทุกกิจกรรม",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${numberFmt.format(uiState.totalCurrentBookings)} ท่าน ✨",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_kitty_mascot),
                            contentDescription = "แมวน้อยสรุปยอด",
                            modifier = Modifier
                                .padding(8.dp)
                                .size(34.dp)
                        )
                    }
                }
            }

            SearchFieldBar(
                value = uiState.summarySearchQuery,
                onValueChange = onSearchChange,
                placeholder = "🔍 ค้นหา Key กิจกรรม หรือรายการ...",
                testTag = "summary_search_input"
            )
        }

        if (uiState.isLoading && uiState.summaryStats.isEmpty()) {
            LoadingStateView(message = "🐾 กำลังสรุปยอดจอง...")
        } else if (uiState.filteredSummaryStats.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.BarChart,
                title = "ไม่พบข้อมูลสถิติ 🐱",
                subtitle = "ลองค้นหาด้วยชื่อกิจกรรม รายการ หรือรหัส Key อื่นน้า"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.filteredSummaryStats) { stat ->
                    SummaryStatCard(stat = stat)
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(stat: SummaryStat) {
    val style = activityStyleFor(stat.activity)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = style.containerColor,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "🐾",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = stat.key,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = style.contentColor,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ActivityBadge(activity = "🎀 ${stat.activity}")
                    Text(
                        text = "🎁 ${stat.item}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatMetricColumn("✅ จองแล้ว", stat.current.toString(), KittyPinkDark)
                StatMetricColumn("❌ ยกเลิก", stat.cancel.toString(), RoseAlert)
                StatMetricColumn("🎫 รับตั๋ว", stat.ticket.toString(), LineGreenDark)
            }
        }
    }
}

@Composable
private fun StatMetricColumn(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
