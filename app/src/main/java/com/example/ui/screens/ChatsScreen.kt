package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.ChatFilter
import com.example.model.ChatRecord
import com.example.model.CustomerChatGroup
import com.example.ui.components.ActivityBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LoadingStateView
import com.example.ui.components.SearchFieldBar
import com.example.ui.theme.KittyLavender
import com.example.ui.theme.KittyPink
import com.example.ui.theme.KittyPinkBright
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.KittyPinkSoft
import com.example.ui.theme.LineGreen
import com.example.ui.theme.LineGreenContainer
import com.example.ui.theme.LineGreenDark
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoseAlertBg
import com.example.viewmodel.CrmUiState

@Composable
fun ChatsScreen(
    uiState: CrmUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ChatFilter) -> Unit,
    onSelectCustomer: (String?) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onMarkRecordSent: (ChatRecord) -> Unit,
    onSyncAllCancelledToData1: () -> Unit,
    onCopyAndMarkAllSent: (List<ChatRecord>) -> Unit,
    onAutoSendRecord: (ChatRecord) -> Unit,
    onAutoSendAllForCustomer: (CustomerChatGroup) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 780.dp
        val selectedCustomer = uiState.selectedCustomer

        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxSize()) {
                CustomerListPane(
                    uiState = uiState,
                    onSearchChange = onSearchChange,
                    onFilterChange = onFilterChange,
                    onSelectCustomer = { onSelectCustomer(it.userId) },
                    onCopyAndMarkAllSent = onCopyAndMarkAllSent,
                    onProcessCancelledToData1 = onSyncAllCancelledToData1,
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight()
                )
                HorizontalDivider(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (selectedCustomer != null) {
                        CustomerChatDetailPane(
                            customer = selectedCustomer,
                            uiState = uiState,
                            showBackButton = false,
                            onBack = { onSelectCustomer(null) },
                            onToggleVisibility = onToggleVisibility,
                            onMarkRecordSent = onMarkRecordSent,
                            onAutoSendRecord = onAutoSendRecord,
                            onAutoSendAll = { onAutoSendAllForCustomer(selectedCustomer) },
                            onShowMessage = onShowMessage
                        )
                    } else {
                        KittyWelcomeEmptyState()
                    }
                }
            }
        } else {
            if (selectedCustomer != null) {
                BackHandler { onSelectCustomer(null) }
                CustomerChatDetailPane(
                    customer = selectedCustomer,
                    uiState = uiState,
                    showBackButton = true,
                    onBack = { onSelectCustomer(null) },
                    onToggleVisibility = onToggleVisibility,
                    onMarkRecordSent = onMarkRecordSent,
                    onAutoSendRecord = onAutoSendRecord,
                    onAutoSendAll = { onAutoSendAllForCustomer(selectedCustomer) },
                    onShowMessage = onShowMessage,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CustomerListPane(
                    uiState = uiState,
                    onSearchChange = onSearchChange,
                    onFilterChange = onFilterChange,
                    onSelectCustomer = { onSelectCustomer(it.userId) },
                    onCopyAndMarkAllSent = onCopyAndMarkAllSent,
                    onProcessCancelledToData1 = onSyncAllCancelledToData1,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun KittyWelcomeEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(KittyPinkSoft),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_kitty_mascot),
                contentDescription = "แมวน้อย V-MOVE",
                modifier = Modifier.size(54.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "เมี้ยว~ ยินดีต้อนรับสู่ V-MOVE 🐱",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "เลือกรายชื่อลูกค้าทางซ้ายเพื่อดูรายละเอียดและส่งข้อความยืนยันเข้า LINE OA ได้เลยน้า 🐾",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerListPane(
    uiState: CrmUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (ChatFilter) -> Unit,
    onSelectCustomer: (CustomerChatGroup) -> Unit,
    onCopyAndMarkAllSent: (List<ChatRecord>) -> Unit,
    onProcessCancelledToData1: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val pendingRecords = remember(uiState.customers, uiState.completedRecords, uiState.cancelledRecords) {
        uiState.pendingRecords
    }
    val pendingRecordCount = pendingRecords.size
    val pendingData1CancelCount = uiState.pendingData1CancelRecords.size

    Column(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🐱 รายชื่อแชต (${uiState.customers.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = if (uiState.pendingCustomerCount > 0) {
                            KittyPinkSoft
                        } else LineGreenContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (uiState.pendingCustomerCount > 0) {
                                "⏳ รอส่ง ${uiState.pendingCustomerCount} ราย"
                            } else "✨ ส่งครบแล้ว!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.pendingCustomerCount > 0) {
                                KittyPinkDark
                            } else LineGreenDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                SearchFieldBar(
                    value = uiState.chatSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = "🔍 ค้นหาชื่อลูกค้า กิจกรรม หรือเบอร์โทร...",
                    testTag = "chat_search_input"
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ChatFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.chatFilter == filter,
                            onClick = { onFilterChange(filter) },
                            label = { Text(filter.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = KittyPinkSoft,
                                selectedLabelColor = KittyPinkDark
                            ),
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .testTag("chat_filter_${filter.name.lowercase()}")
                        )
                    }

                    val displayCount = if (uiState.isBulkMarkingSent) {
                        uiState.bulkRemainingCount
                    } else {
                        pendingRecordCount
                    }

                    BadgedBox(
                        badge = {
                            Badge(
                                containerColor = if (displayCount > 0) KittyPink else MaterialTheme.colorScheme.outline,
                                contentColor = Color.White,
                                modifier = Modifier.testTag("bulk_copy_send_badge")
                            ) {
                                Text(
                                    text = displayCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        FilledIconButton(
                            onClick = {
                                val combinedText = pendingRecords.joinToString(
                                    separator = "\n\n━━━━━━━━━━\n\n"
                                ) { it.buildConfirmationMessage() }
                                clipboard.setText(AnnotatedString(combinedText))
                                onCopyAndMarkAllSent(pendingRecords)
                            },
                            enabled = pendingRecordCount > 0 && !uiState.isBulkMarkingSent,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = LineGreen,
                                contentColor = Color.White,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("bulk_copy_send_button")
                        ) {
                            if (uiState.isBulkMarkingSent) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "คัดลอกและส่งข้อความทั้งหมดที่ยังไม่คัดลอก",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    val cancelDisplayCount = if (uiState.isBatchCancellingData1) {
                        uiState.cancelRemainingCount
                    } else {
                        pendingData1CancelCount
                    }

                    BadgedBox(
                        badge = {
                            if (cancelDisplayCount > 0) {
                                Badge(
                                    containerColor = RoseAlert,
                                    contentColor = Color.White,
                                    modifier = Modifier.testTag("cancelled_manager_badge")
                                ) {
                                    Text(
                                        text = cancelDisplayCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        OutlinedButton(
                            onClick = onProcessCancelledToData1,
                            enabled = !uiState.isBatchCancellingData1 && (pendingData1CancelCount > 0),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (cancelDisplayCount > 0) RoseAlert else MaterialTheme.colorScheme.outline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (cancelDisplayCount > 0) RoseAlertBg.copy(alpha = 0.75f) else Color.Transparent,
                                contentColor = if (cancelDisplayCount > 0) RoseAlert else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("cancelled_manager_button")
                        ) {
                            if (uiState.isBatchCancellingData1) {
                                CircularProgressIndicator(
                                    color = RoseAlert,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "เหลือ ${uiState.cancelRemainingCount}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = "ปรับรายการยกเลิกจาก FormData ลง data1",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ยกเลิก",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.isBulkMarkingSent) {
                    Surface(
                        color = LineGreenContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = LineGreenDark,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "กำลังส่งข้อมูล... (เหลือ ${uiState.bulkRemainingCount} รายการ)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LineGreenDark
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.isBatchCancellingData1) {
                    Surface(
                        color = RoseAlertBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                color = RoseAlert,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "กำลังปรับข้อมูลยกเลิกใน data1... (เหลือ ${uiState.cancelRemainingCount} รายการ)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = RoseAlert
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isLoading && uiState.customers.isEmpty()) {
            LoadingStateView(message = "🐾 กำลังโหลดข้อมูลแชตจากน้องเหมียว...")
        } else if (uiState.sortedFilteredCustomers.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.MarkChatUnread,
                title = "ไม่พบรายชื่อแชต 🐱",
                subtitle = "ลองเปลี่ยนคำค้นหา หรือกดปุ่มรีเฟรชเพื่อโหลดข้อมูลล่าสุดน้า"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.sortedFilteredCustomers, key = { it.userId }) { customer ->
                    val sentCount = customer.allRecords.count { uiState.isRecordSent(it) }
                    val cancelledCount = customer.allRecords.count { uiState.isRecordCancelled(it) }
                    val pendingCount = customer.allRecords.count { uiState.isRecordPending(it) }
                    val totalCount = customer.allRecords.size
                    val isDone = pendingCount == 0 && totalCount > 0
                    val isAllCancelled = cancelledCount == totalCount && totalCount > 0
                    val isSelected = uiState.selectedCustomerId == customer.userId

                    CustomerListItemCard(
                        customer = customer,
                        sentCount = sentCount,
                        cancelledCount = cancelledCount,
                        totalCount = totalCount,
                        isDone = isDone,
                        isAllCancelled = isAllCancelled,
                        isSelected = isSelected,
                        onClick = { onSelectCustomer(customer) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomerListItemCard(
    customer: CustomerChatGroup,
    sentCount: Int,
    cancelledCount: Int,
    totalCount: Int,
    isDone: Boolean,
    isAllCancelled: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        isSelected -> KittyPinkSoft.copy(alpha = 0.7f)
        isAllCancelled -> RoseAlertBg.copy(alpha = 0.4f)
        isDone -> LineGreenContainer.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderStroke = when {
        isSelected -> BorderStroke(1.5.dp, KittyPink)
        isAllCancelled -> BorderStroke(1.dp, RoseAlert.copy(alpha = 0.45f))
        isDone -> BorderStroke(1.dp, LineGreen.copy(alpha = 0.45f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("customer_card_${customer.userId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomerAvatar(
                displayName = customer.displayName,
                profileImageUrl = customer.profileImageUrl,
                isDone = isDone && !isAllCancelled,
                size = 48.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = customer.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) KittyPinkDark else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = when {
                            isAllCancelled -> RoseAlertBg
                            isDone -> LineGreen
                            else -> KittyPinkSoft
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        val badgeLabel = when {
                            isAllCancelled -> "🚫 ยกเลิก $cancelledCount/$totalCount"
                            isDone && cancelledCount > 0 -> "✅ $sentCount • 🚫 $cancelledCount"
                            isDone -> "✅ $sentCount/$totalCount"
                            else -> "🐾 $sentCount/$totalCount"
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isAllCancelled -> RoseAlert
                                isDone -> Color.White
                                else -> KittyPinkDark
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                val latest = customer.allRecords.firstOrNull()
                if (latest != null) {
                    ActivityBadge(activity = latest.activity)
                }
            }

            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "ดูรายละเอียดแชต",
                tint = KittyPink.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun CustomerChatDetailPane(
    customer: CustomerChatGroup,
    uiState: CrmUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleVisibility: (String) -> Unit,
    onMarkRecordSent: (ChatRecord) -> Unit,
    onAutoSendRecord: (ChatRecord) -> Unit,
    onAutoSendAll: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val firstChatUrl = customer.allRecords
        .firstOrNull { it.idChatOA.isNotBlank() }
        ?.buildLineChatUrl(uiState.lineOaBotId)

    val sortedRecords = remember(customer.allRecords, uiState.completedRecords, uiState.cancelledRecords) {
        customer.allRecords.sortedWith(
            compareBy<ChatRecord> { rec ->
                when {
                    uiState.isRecordPending(rec) -> 0
                    uiState.isRecordSent(rec) -> 1
                    else -> 2
                }
            }.thenByDescending { it.sheetRow }
        )
    }
    val pendingCount = customer.allRecords.count { uiState.isRecordPending(it) }
    val sentCount = customer.allRecords.count { uiState.isRecordSent(it) }
    val cancelledCount = customer.allRecords.count { uiState.isRecordCancelled(it) }
    val isAnySending = customer.allRecords.any { it.recordId in uiState.sendingRecordIds }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Customer Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chat_detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "กลับไปหน้ารายชื่อ",
                                tint = KittyPinkDark
                            )
                        }
                    }

                    CustomerAvatar(
                        displayName = customer.displayName,
                        profileImageUrl = customer.profileImageUrl,
                        isDone = pendingCount == 0 && cancelledCount < customer.allRecords.size,
                        size = 44.dp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = customer.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val summaryLine = buildString {
                            append("🐾 ทั้งหมด ${customer.allRecords.size} รายการ • ส่งแล้ว $sentCount")
                            if (cancelledCount > 0) append(" • ยกเลิก $cancelledCount") else append(" ✨")
                        }
                        Text(
                            text = summaryLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!firstChatUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(firstChatUrl)))
                            },
                            border = BorderStroke(1.dp, LineGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LineGreenDark),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("open_line_oa_header_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("LINE OA", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (uiState.showAutoSendButton && pendingCount > 1) {
                    Button(
                        onClick = onAutoSendAll,
                        enabled = !isAnySending,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LineGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("send_all_pending_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🚀 ส่งอัตโนมัติทั้งหมดที่รอ ($pendingCount รายการ)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Records List
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(sortedRecords, key = { it.recordId }) { record ->
                val isSent = uiState.isRecordSent(record)
                val isCancelled = uiState.isRecordCancelled(record)
                val isVisible = uiState.visibleRecords[record.recordId] != false
                val isSending = record.recordId in uiState.sendingRecordIds

                ChatRecordCard(
                    record = record,
                    isSent = isSent,
                    isCancelled = isCancelled,
                    isVisible = isVisible,
                    isSending = isSending,
                    showAutoSendButton = uiState.showAutoSendButton,
                    onToggleVisibility = { onToggleVisibility(record.recordId) },
                    onAutoSend = { onAutoSendRecord(record) },
                    onCopyAndOpen = {
                        val msg = record.buildConfirmationMessage()
                        clipboard.setText(AnnotatedString(msg))
                        if (!isSent && !isCancelled) {
                            onMarkRecordSent(record)
                            onShowMessage("คัดลอกข้อความยืนยันของ ${record.inputName} แล้ว 🐱")
                        } else {
                            onShowMessage("คัดลอกข้อความของ ${record.inputName} แล้ว (ไม่บันทึกลง Sheet ซ้ำ) 🐱")
                        }
                        val targetUrl = record.buildLineChatUrl(uiState.lineOaBotId)
                        if (targetUrl.isNotBlank()) {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ChatRecordCard(
    record: ChatRecord,
    isSent: Boolean,
    isCancelled: Boolean,
    isVisible: Boolean,
    isSending: Boolean,
    showAutoSendButton: Boolean,
    onToggleVisibility: () -> Unit,
    onAutoSend: () -> Unit,
    onCopyAndOpen: () -> Unit
) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isSent || isCancelled) 1.5.dp else 1.dp,
            color = when {
                isCancelled -> RoseAlert.copy(alpha = 0.55f)
                isSent -> LineGreen.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header: Activity (+ Item below it) + Status + Visibility Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityBadge(activity = "🎀 ${record.activity}")
                        Surface(
                            color = when {
                                isCancelled -> RoseAlertBg
                                isSent -> LineGreenContainer
                                else -> KittyPinkSoft
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = when {
                                    isCancelled -> "🚫 ยกเลิกแล้ว"
                                    isSent -> "✅ ส่งแล้ว"
                                    else -> "⏳ รอส่งยืนยัน"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isCancelled -> RoseAlert
                                    isSent -> LineGreenDark
                                    else -> KittyPinkDark
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = "🎁 ${record.item}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.testTag("toggle_visibility_${record.sheetRow}")
                ) {
                    Icon(
                        imageVector = if (isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = if (isVisible) "ซ่อนรายละเอียด" else "แสดงรายละเอียด",
                        tint = if (isVisible) KittyPink else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Record Data Box: Full-width Name + Click-to-call Phone (always crisp and readable)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = record.inputName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

                val phoneDisplay = record.normalizedPhone().ifBlank { record.phone2 }
                val phoneDigits = phoneDisplay.filter { it.isDigit() }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = phoneDigits.length >= 6) {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneDigits")))
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "📞 $phoneDisplay",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Action Buttons (no cancel button inside chat cards)
            if (isCancelled && !isVisible) {
                Surface(
                    color = RoseAlertBg.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = RoseAlert,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "🚫 ยกเลิกแล้ว",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = RoseAlert
                        )
                    }
                }
            } else if (isSent && !isVisible) {
                Surface(
                    color = LineGreenContainer.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, LineGreen.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = LineGreenDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "✨ ส่งข้อความแล้วเมี้ยว~",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LineGreenDark
                        )
                    }
                }
            } else {
                AnimatedVisibility(visible = isVisible) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (showAutoSendButton && !isSent && !isCancelled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAutoSend,
                                    enabled = !isSending,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LineGreen,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .height(48.dp)
                                        .testTag("auto_send_button_${record.sheetRow}")
                                ) {
                                    if (isSending) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("กำลังส่ง...", style = MaterialTheme.typography.labelMedium)
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("🐾 ส่งอัตโนมัติ", style = MaterialTheme.typography.labelLarge)
                                    }
                                }

                                OutlinedButton(
                                    onClick = onCopyAndOpen,
                                    enabled = !isSending,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, KittyPink.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = KittyPinkDark),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("copy_send_button_${record.sheetRow}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "คัดลอก",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = onCopyAndOpen,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KittyPink,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("copy_send_button_${record.sheetRow}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "📋 คัดลอกข้อความและเปิด LINE OA",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerAvatar(
    displayName: String,
    profileImageUrl: String,
    isDone: Boolean,
    size: Dp
) {
    val context = LocalContext.current
    val fallbackBrush = Brush.linearGradient(
        if (isDone) listOf(LineGreen, LineGreenDark)
        else listOf(KittyPinkBright, KittyLavender)
    )
    val initialText = displayName.firstOrNull()?.uppercase() ?: "🐱"
    val validUrl = profileImageUrl.trim().takeIf { it.startsWith("http", ignoreCase = true) }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(fallbackBrush),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initialText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (validUrl != null) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(validUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "รูปโปรไฟล์ $displayName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
