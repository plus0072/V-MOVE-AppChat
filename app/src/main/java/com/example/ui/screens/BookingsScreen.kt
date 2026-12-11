package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BookingItem
import com.example.model.activityStyleFor
import com.example.ui.components.ActivityBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.SearchFieldBar
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.KittyPinkSoft
import com.example.ui.theme.RoseAlert
import com.example.viewmodel.CrmUiState

@Composable
fun BookingsScreen(
    uiState: CrmUiState,
    onSearchChange: (String) -> Unit,
    onActivityFilterChange: (String) -> Unit,
    onItemFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var itemMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Search & Filter Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchFieldBar(
                    value = uiState.bookingSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = "🔍 ค้นหาชื่อผู้จอง ชื่อแชต กิจกรรม หรือรายการ...",
                    testTag = "booking_search_input"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.filterActivity == "all",
                            onClick = { onActivityFilterChange("all") },
                            label = { Text("ทั้งหมด 🐾") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KittyPinkSoft,
                                selectedLabelColor = KittyPinkDark
                            ),
                            modifier = Modifier.testTag("booking_filter_all")
                        )
                        uiState.availableActivities.forEach { act ->
                            FilterChip(
                                selected = uiState.filterActivity == act,
                                onClick = { onActivityFilterChange(act) },
                                label = { Text(act, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = KittyPinkSoft,
                                    selectedLabelColor = KittyPinkDark
                                )
                            )
                        }
                    }

                    Box {
                        OutlinedButton(
                            onClick = { itemMenuExpanded = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("booking_item_filter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterList,
                                contentDescription = "กรองรายการ",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (uiState.filterItem == "all") "🎁 รายการ" else uiState.filterItem,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = itemMenuExpanded,
                            onDismissRequest = { itemMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("รายการทั้งหมด 🐾") },
                                onClick = {
                                    onItemFilterChange("all")
                                    itemMenuExpanded = false
                                }
                            )
                            uiState.availableItems.forEach { itemName ->
                                DropdownMenuItem(
                                    text = { Text("🎁 $itemName") },
                                    onClick = {
                                        onItemFilterChange(itemName)
                                        itemMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "🐱 พบทั้งหมด ${uiState.filteredBookings.size} รายการ • รวม ${uiState.filteredBookings.sumOf { it.amount }} ท่าน ✨",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (uiState.isLoading && uiState.bookings.isEmpty()) {
            LoadingStateView(message = "🐾 กำลังโหลดรายการจอง...")
        } else if (uiState.filteredBookings.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Assignment,
                title = "ไม่พบรายชื่อผู้จอง 🐱",
                subtitle = "ลองเปลี่ยนคำค้นหาหรือตัวกรองกิจกรรมใหม่อีกครั้งน้า"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.filteredBookings, key = { it.id }) { booking ->
                    val chatName = remember(booking.id, uiState.customers) {
                        uiState.findChatDisplayNameForBooking(booking)
                    }
                    BookingCard(
                        booking = booking,
                        chatDisplayName = chatName
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: BookingItem,
    chatDisplayName: String?
) {
    val context = LocalContext.current
    val style = activityStyleFor(booking.activity)

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, style.accentBarColor.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(style.accentBarColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👤 ${booking.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = KittyPinkSoft,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "🪑 ${booking.amount} ที่นั่ง",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = KittyPinkDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActivityBadge(activity = "🎀 ${booking.activity}")
                    Text(
                        text = "🎁 ${booking.item}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val cleanPhone = booking.phone.filter { it.isDigit() }
                    val formattedPhone = if (cleanPhone.isNotEmpty() && !cleanPhone.startsWith("0")) {
                        "0$cleanPhone"
                    } else cleanPhone.ifBlank { booking.phone }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(enabled = cleanPhone.length >= 6) {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$formattedPhone"))
                                context.startActivity(dial)
                            }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = "📞 $formattedPhone",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "💬 ${chatDisplayName ?: "-"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
