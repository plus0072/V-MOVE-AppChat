package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.components.ErrorBanner
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.screens.TicketPickupScreen
import com.example.ui.theme.KittyPink
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.KittyPinkSoft
import com.example.ui.theme.LineGreen
import com.example.ui.theme.LineGreenContainer
import com.example.ui.theme.LineGreenDark
import com.example.ui.theme.VmoveTheme
import com.example.util.ChatNotificationHelper
import com.example.util.LineSendMode
import com.example.util.LineSendPrefs
import com.example.viewmodel.CrmUiState
import com.example.viewmodel.CrmViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val crmViewModel: CrmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        setContent {
            val themeState by crmViewModel.uiState.collectAsStateWithLifecycle()
            VmoveTheme(darkTheme = themeState.isDarkMode) {
                VmoveChatApp(viewModel = crmViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val customerId = intent?.getStringExtra(ChatNotificationHelper.EXTRA_CUSTOMER_ID)
        crmViewModel.openCustomerFromNotification(customerId)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmoveChatApp(
    viewModel: CrmViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showLineSendSettingsDialog by remember { mutableStateOf(false) }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissionStatus()
        if (granted) {
            viewModel.setNotificationsEnabled(true)
            showMessage("เปิดการแจ้งเตือนข้อมูลแชตใหม่แล้ว 🐱")
        } else {
            showMessage("กรุณาอนุญาตสิทธิ์แจ้งเตือนในการตั้งค่าเพื่อให้แอปแจ้งเตือนได้")
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            uiState.notificationsEnabled &&
            !uiState.hasNotificationPermission
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "refresh_angle"
    )

    if (showNotificationDialog) {
        NotificationSettingsDialog(
            uiState = uiState,
            onDismiss = { showNotificationDialog = false },
            onToggleNotifications = { enabled ->
                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !uiState.hasNotificationPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.setNotificationsEnabled(enabled)
                    showMessage(if (enabled) "เปิดการแจ้งเตือนอัตโนมัติแล้ว 🐾" else "ปิดการแจ้งเตือนแล้ว")
                }
            },
            onCheckNow = {
                viewModel.refreshAll(silent = false)
                showMessage("กำลังตรวจสอบข้อมูลใหม่จาก Google Sheets... 🐱")
            },
            onSendTest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !uiState.hasNotificationPermission) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val sent = viewModel.sendTestNotification()
                    showMessage(
                        if (sent) "ส่งแจ้งเตือนทดสอบแล้ว ลองดูที่แถบแจ้งเตือนด้านบน 💕"
                        else "ยังไม่ได้รับสิทธิ์แจ้งเตือน"
                    )
                }
            }
        )
    }

    if (showLineSendSettingsDialog) {
        LineAutoSendSettingsDialog(
            uiState = uiState,
            onDismiss = { showLineSendSettingsDialog = false },
            onSave = { botId, showAutoSendBtn, mode, token, autoSend ->
                viewModel.updateLineSendConfig(botId, showAutoSendBtn, mode, token, autoSend)
                showLineSendSettingsDialog = false
                val normalizedId = LineSendPrefs.normalizeLineOaBotId(botId)
                showMessage("บันทึก ID Chat ($normalizedId) และการตั้งค่า LINE OA แล้ว ✨")
            },
            onCopyScript = {
                showMessage("คัดลอกโค้ด Google Apps Script แล้ว 📋")
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 780.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(KittyPinkSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_kitty_mascot),
                                    contentDescription = "แมวน้อย V-MOVE",
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when (uiState.activeTab) {
                                        AppTab.CHATS -> "จัดการแชตยืนยัน 🐱"
                                        AppTab.BOOKINGS -> "รายการจองกิจกรรม 🎀"
                                        AppTab.TICKETS -> "รับบัตรขึ้นรถ 🎫"
                                        AppTab.SUMMARY -> "สรุปยอดจอง 🐾"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (uiState.showAutoSendButton && uiState.autoSendNewRecords && uiState.isLineAutoSendReady) {
                                        "🐾 Kitty CRM • ส่งอัตโนมัติเปิดอยู่ ✨"
                                    } else {
                                        "🐾 V-MOVE Kitty CRM • LINE OA"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.showAutoSendButton && uiState.autoSendNewRecords && uiState.isLineAutoSendReady) {
                                        LineGreenDark
                                    } else {
                                        KittyPinkDark
                                    }
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleDarkMode() },
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isDarkMode) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = if (uiState.isDarkMode) {
                                    "สลับเป็นโหมดสว่าง"
                                } else {
                                    "สลับเป็นโหมดมืด"
                                },
                                tint = if (uiState.isDarkMode) Color(0xFFFBBF24) else KittyPinkDark
                            )
                        }
                        IconButton(
                            onClick = { showLineSendSettingsDialog = true },
                            modifier = Modifier.testTag("line_send_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "ตั้งค่าส่งอัตโนมัติ LINE OA",
                                tint = if (uiState.showAutoSendButton && uiState.isLineAutoSendReady) LineGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val notifReady = uiState.notificationsEnabled && uiState.hasNotificationPermission
                        IconButton(
                            onClick = { showNotificationDialog = true },
                            modifier = Modifier.testTag("notification_settings_button")
                        ) {
                            Icon(
                                imageVector = if (notifReady) {
                                    Icons.Rounded.NotificationsActive
                                } else {
                                    Icons.Outlined.NotificationsOff
                                },
                                contentDescription = "ตั้งค่าการแจ้งเตือน",
                                tint = if (notifReady) KittyPink else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { viewModel.refreshAll() },
                            modifier = Modifier.testTag("refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "รีเฟรชข้อมูล",
                                tint = KittyPink,
                                modifier = if (uiState.isLoading) Modifier.rotate(spinAngle) else Modifier
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = KittyPinkSoft,
                                    selectedTextColor = KittyPinkDark,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        pendingCount = uiState.pendingCustomerCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxHeight()) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            AppTab.entries.forEach { tab ->
                                val selected = uiState.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            pendingCount = uiState.pendingCustomerCount
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedVisibility(visible = uiState.newDataBannerMessage != null) {
                        uiState.newDataBannerMessage?.let { bannerMsg ->
                            Surface(
                                color = LineGreenContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = LineGreenDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "🐱 $bannerMsg",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LineGreenDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.dismissNewDataBanner() },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "ปิดแถบแจ้งเตือน",
                                            tint = LineGreenDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val error = uiState.errorMessage
                    if (error != null) {
                        ErrorBanner(
                            message = error,
                            onRetry = { viewModel.refreshAll() }
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (uiState.activeTab) {
                            AppTab.CHATS -> ChatsScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateChatSearch,
                                onFilterChange = viewModel::updateChatFilter,
                                onSelectCustomer = viewModel::selectCustomer,
                                onToggleVisibility = viewModel::toggleRecordVisibility,
                                onMarkRecordSent = viewModel::markRecordAsSent,
                                onSyncAllCancelledToData1 = {
                                    viewModel.syncAllCancelledToData1(onFeedback = showMessage)
                                },
                                onCopyAndMarkAllSent = { pendingRecords ->
                                    viewModel.markAllPendingAsSent(
                                        records = pendingRecords,
                                        onFeedback = showMessage
                                    )
                                },
                                onAutoSendRecord = { record ->
                                    viewModel.autoSendRecord(
                                        record = record,
                                        onNeedsConfig = { showLineSendSettingsDialog = true },
                                        onFeedback = showMessage
                                    )
                                },
                                onAutoSendAllForCustomer = { customer ->
                                    viewModel.autoSendAllPendingForCustomer(
                                        customer = customer,
                                        onNeedsConfig = { showLineSendSettingsDialog = true },
                                        onFeedback = showMessage
                                    )
                                },
                                onShowMessage = showMessage
                            )
                            AppTab.BOOKINGS -> BookingsScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateBookingSearch,
                                onActivityFilterChange = viewModel::updateBookingActivityFilter,
                                onItemFilterChange = viewModel::updateBookingItemFilter
                            )
                            AppTab.TICKETS -> TicketPickupScreen(
                                uiState = uiState,
                                onUpdateTicketSearch = viewModel::updateTicketSearch,
                                onFindBooking = viewModel::findBookingByScannedOrTypedCode,
                                onFindRefCardInData2 = viewModel::findReferenceCardInData2,
                                onFindBookingForData2Pickup = viewModel::findBookingForData2Pickup,
                                onIsBookingPickedUp = viewModel::isBookingAlreadyPickedUp,
                                onConfirmExistingColCPickup = viewModel::confirmPickupWithExistingCard,
                                onSaveNewCardToData2 = viewModel::saveCardToData2AndPickup,
                                onSaveScheduleRule = viewModel::saveScheduleRule,
                                onToggleScheduleRule = viewModel::toggleScheduleRule,
                                onDeleteScheduleRule = viewModel::deleteScheduleRule,
                                onSaveData2WebAppUrl = viewModel::updateData2WebAppUrl,
                                onShowMessage = showMessage
                            )
                            AppTab.SUMMARY -> SummaryScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSummarySearch
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LineAutoSendSettingsDialog(
    uiState: CrmUiState,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, LineSendMode, String, Boolean) -> Unit,
    onCopyScript: () -> Unit
) {
    var lineOaBotIdInput by remember(uiState.lineOaBotId) { mutableStateOf(uiState.lineOaBotId) }
    var showAutoSendButton by remember(uiState.showAutoSendButton) { mutableStateOf(uiState.showAutoSendButton) }
    var selectedMode by remember(uiState.lineSendMode) { mutableStateOf(uiState.lineSendMode) }
    var tokenInput by remember(uiState.lineChannelToken) { mutableStateOf(uiState.lineChannelToken) }
    var autoSendNew by remember(uiState.autoSendNewRecords) { mutableStateOf(uiState.autoSendNewRecords) }
    var showToken by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                tint = if (showAutoSendButton) LineGreen else KittyPink
            )
        },
        title = {
            Text(
                text = "🐱 ตั้งค่า LINE OA & ส่งอัตโนมัติ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = lineOaBotIdInput,
                    onValueChange = { lineOaBotIdInput = it },
                    label = { Text("ID Chat (รหัส LINE OA ปลายทาง)") },
                    placeholder = { Text(LineSendPrefs.DEFAULT_LINE_OA_BOT_ID) },
                    singleLine = true,
                    trailingIcon = {
                        if (lineOaBotIdInput.trim() != LineSendPrefs.DEFAULT_LINE_OA_BOT_ID) {
                            TextButton(
                                onClick = { lineOaBotIdInput = LineSendPrefs.DEFAULT_LINE_OA_BOT_ID }
                            ) {
                                Text("ค่าเดิม", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    },
                    supportingText = {
                        val previewId = LineSendPrefs.normalizeLineOaBotId(lineOaBotIdInput)
                        Text(
                            text = "ลิงก์เปิดแชต: chat.line.biz/$previewId/chat/...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("line_oa_bot_id_input")
                )

                Surface(
                    color = if (showAutoSendButton) LineGreenContainer.copy(alpha = 0.6f) else KittyPinkSoft.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "แสดงปุ่มส่งอัตโนมัติ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "เปิดปุ่มส่งอัตโนมัติในหน้าแชต (ปิดไว้จะใช้ปุ่มคัดลอกเพื่อประหยัดโควตา LINE OA)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = showAutoSendButton,
                            onCheckedChange = { showAutoSendButton = it },
                            modifier = Modifier.testTag("show_auto_send_button_switch")
                        )
                    }
                }

                AnimatedVisibility(visible = showAutoSendButton) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "เลือกวิธีส่งข้อความเข้าห้องแชตตาม userId ของลูกค้า:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LineSendMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = LineGreenContainer,
                                        selectedLabelColor = LineGreenDark
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (selectedMode == LineSendMode.DIRECT_API) {
                            OutlinedTextField(
                                value = tokenInput,
                                onValueChange = { tokenInput = it },
                                label = { Text("LINE Channel Access Token") },
                                placeholder = { Text("วาง Channel Access Token ที่นี่") },
                                singleLine = true,
                                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showToken = !showToken }) {
                                        Icon(
                                            imageVector = if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showToken) "ซ่อน Token" else "แสดง Token"
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("line_token_input")
                            )
                            Text(
                                text = "🐾 Token จะถูกบันทึกไว้เฉพาะในเครื่องนี้ เพื่อยิง Push Message ไปยัง LINE User ID ของลูกค้าและอัปเดตสถานะทันที",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "นำโค้ดนี้ไปวางใน Google Apps Script เพื่อรับคำสั่งส่งข้อความจากแอป:",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(LineSendPrefs.APPS_SCRIPT_SNIPPET))
                                            onCopyScript()
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("คัดลอกโค้ด Apps Script")
                                    }
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ส่งอัตโนมัติเมื่อมีข้อมูลใหม่",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ส่งข้อความยืนยันเข้า LINE OA ทันทีที่พบรายการใหม่ใน Sheet",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = autoSendNew,
                                    onCheckedChange = { autoSendNew = it },
                                    modifier = Modifier.testTag("auto_send_new_switch")
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(lineOaBotIdInput, showAutoSendButton, selectedMode, tokenInput, autoSendNew) },
                colors = ButtonDefaults.buttonColors(containerColor = if (showAutoSendButton) LineGreen else KittyPink),
                modifier = Modifier.testTag("save_line_settings_button")
            ) {
                Text("บันทึก ✨")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}

@Composable
private fun NotificationSettingsDialog(
    uiState: CrmUiState,
    onDismiss: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onCheckNow: () -> Unit,
    onSendTest: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = KittyPink
            )
        },
        title = {
            Text(
                text = "🔔 การแจ้งเตือนข้อมูลใหม่ 🐱",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "แจ้งเตือนอัตโนมัติ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (uiState.hasNotificationPermission) {
                                    "เช็คทุก 1 นาทีขณะเปิดแอป และทุก 15 นาทีในพื้นหลัง"
                                } else {
                                    "ยังไม่ได้รับสิทธิ์แจ้งเตือนจากระบบ"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = uiState.notificationsEnabled && uiState.hasNotificationPermission,
                            onCheckedChange = onToggleNotifications,
                            modifier = Modifier.testTag("notification_toggle_switch")
                        )
                    }
                }

                Text(
                    text = "🐾 ตรวจสอบล่าสุด: ${uiState.lastCheckedTimeText}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCheckNow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("check_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("เช็คข้อมูลใหม่ตอนนี้")
                    }

                    Button(
                        onClick = onSendTest,
                        colors = ButtonDefaults.buttonColors(containerColor = KittyPink),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_notification_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ส่งแจ้งเตือนทดสอบ 🐱")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ปิด")
            }
        }
    )
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    pendingCount: Int
) {
    val iconRes = when (tab) {
        AppTab.CHATS -> if (selected) R.drawable.ic_kitty_chat_active else R.drawable.ic_kitty_chat_inactive
        AppTab.BOOKINGS -> if (selected) R.drawable.ic_kitty_bookings_active else R.drawable.ic_kitty_bookings_inactive
        AppTab.TICKETS -> if (selected) R.drawable.ic_kitty_ticket_active else R.drawable.ic_kitty_ticket_inactive
        AppTab.SUMMARY -> if (selected) R.drawable.ic_kitty_stats_active else R.drawable.ic_kitty_stats_inactive
    }

    if (tab == AppTab.CHATS && pendingCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = KittyPink,
                    contentColor = Color.White
                ) {
                    Text(if (pendingCount > 99) "99+" else pendingCount.toString())
                }
            }
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = tab.label,
                tint = Color.Unspecified,
                modifier = Modifier.size(26.dp)
            )
        }
    } else {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = tab.label,
            tint = Color.Unspecified,
            modifier = Modifier.size(26.dp)
        )
    }
}
