package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TicketScheduleHelper
import com.example.model.TicketScheduleRule
import com.example.ui.theme.AmberActivity
import com.example.ui.theme.AmberActivityBg
import com.example.ui.theme.KittyPink
import com.example.ui.theme.KittyPinkDark
import com.example.ui.theme.KittyPinkSoft
import com.example.ui.theme.LineGreen
import com.example.ui.theme.LineGreenContainer
import com.example.ui.theme.LineGreenDark
import com.example.ui.theme.RoseAlert
import com.example.util.TicketPickupPrefs
import com.example.viewmodel.CrmUiState

@Composable
fun ConditionPasscodeDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    var passcode by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = KittyPink
            )
        },
        title = {
            Text(
                text = "🔐 ตั้งค่าเงื่อนไขการรับบัตร",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "กรุณาใส่รหัสผ่านเพื่อเข้าไปกำหนดกิจกรรม รายการ วันที่ และช่วงเวลาแสดงผล",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = passcode,
                    onValueChange = {
                        passcode = it.filter { ch -> ch.isDigit() }.take(8)
                        errorText = null
                    },
                    label = { Text("รหัสผ่าน") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorText != null,
                    supportingText = errorText?.let { err ->
                        { Text(err, color = RoseAlert) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("condition_passcode_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (passcode == TicketPickupPrefs.CONDITION_PASSCODE) {
                        onSuccess()
                    } else {
                        errorText = "❌ รหัสผ่านไม่ถูกต้อง กรุณาลองใหม่"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KittyPink),
                modifier = Modifier.testTag("condition_passcode_confirm_button")
            ) {
                Text("เข้าตั้งค่า")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketConditionSettingsDialog(
    uiState: CrmUiState,
    currentTimeMillis: Long,
    onSaveRule: (TicketScheduleRule) -> Unit,
    onToggleRule: (String, Boolean) -> Unit,
    onDeleteRule: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val allActivities = uiState.allScheduleActivities
    var editingRuleId by remember { mutableStateOf<String?>(null) }
    val initialActivity = allActivities.firstOrNull() ?: "all"
    val initialItems = uiState.itemsForScheduleActivity(initialActivity)
    val initialItem = initialItems.firstOrNull() ?: "all"
    val initialEntry = uiState.findFormActivityEntry(initialActivity, initialItem)
    val initialTimePair = initialEntry?.time?.let { TicketScheduleHelper.parseTimeRange(it) }

    var selectedActivity by remember { mutableStateOf(initialActivity) }
    var selectedItem by remember { mutableStateOf(initialItem) }
    var selectedDate by remember {
        mutableStateOf(
            initialEntry?.date?.takeIf { it.isNotBlank() && it != "-" }
                ?: TicketScheduleHelper.todayThaiDate(currentTimeMillis)
        )
    }
    var startTime by remember { mutableStateOf(initialTimePair?.first ?: "06:00") }
    var endTime by remember { mutableStateOf(initialTimePair?.second ?: "12:00") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val matchingItems = remember(selectedActivity, uiState.formActivities, uiState.bookings) {
        uiState.itemsForScheduleActivity(selectedActivity)
    }
    val suggestedDates = remember(selectedActivity, selectedItem, uiState.formActivities) {
        uiState.datesForScheduleSelection(selectedActivity, selectedItem)
    }

    fun applyFormActivityDefaults(activity: String, item: String) {
        if (editingRuleId != null) return
        val entry = uiState.findFormActivityEntry(activity, item)
        if (entry != null) {
            if (entry.date.isNotBlank() && entry.date != "-") {
                selectedDate = entry.date
            }
            TicketScheduleHelper.parseTimeRange(entry.time)?.let { (s, e) ->
                startTime = s
                endTime = e
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = TicketScheduleHelper.formatThaiDateFromUtcMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) { Text("ตกลง") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("ยกเลิก") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStartTimePicker) {
        val startMinutes = TicketScheduleHelper.parseMinutesOfDay(startTime) ?: (6 * 60)
        val timeState = rememberTimePickerState(
            initialHour = startMinutes / 60,
            initialMinute = startMinutes % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showStartTimePicker = false },
            title = { Text("⏰ เลือกเวลาเริ่มแสดง", style = MaterialTheme.typography.titleMedium) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    startTime = TicketScheduleHelper.formatHHmm(timeState.hour, timeState.minute)
                    showStartTimePicker = false
                }) { Text("ตกลง") }
            },
            dismissButton = {
                TextButton(onClick = { showStartTimePicker = false }) { Text("ยกเลิก") }
            }
        )
    }

    if (showEndTimePicker) {
        val endMinutes = TicketScheduleHelper.parseMinutesOfDay(endTime) ?: (12 * 60)
        val timeState = rememberTimePickerState(
            initialHour = endMinutes / 60,
            initialMinute = endMinutes % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showEndTimePicker = false },
            title = { Text("⏰ เลือกเวลาสิ้นสุด", style = MaterialTheme.typography.titleMedium) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    endTime = TicketScheduleHelper.formatHHmm(timeState.hour, timeState.minute)
                    showEndTimePicker = false
                }) { Text("ตกลง") }
            },
            dismissButton = {
                TextButton(onClick = { showEndTimePicker = false }) { Text("ยกเลิก") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = KittyPink)
                Text(
                    text = "กำหนดเงื่อนไขและช่วงเวลารับบัตร",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = KittyPinkSoft.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (editingRuleId != null) {
                                "✏️ แก้ไขเงื่อนไขที่เลือก"
                            } else {
                                "➕ กำหนดเงื่อนไขใหม่ (กำหนดล่วงหน้าได้)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = KittyPinkDark
                        )

                        // Step 1: Select Activity FIRST
                        ConditionDropdownSelector(
                            label = "1. เลือกกิจกรรม",
                            selectedLabel = if (selectedActivity == "all") "ทุกกิจกรรม" else selectedActivity,
                            allOptionLabel = "ทุกกิจกรรม",
                            options = allActivities,
                            onSelect = { chosen ->
                                selectedActivity = chosen
                                val nextItems = uiState.itemsForScheduleActivity(chosen)
                                val nextItem = if (selectedItem != "all" && selectedItem in nextItems) {
                                    selectedItem
                                } else {
                                    nextItems.firstOrNull() ?: "all"
                                }
                                selectedItem = nextItem
                                applyFormActivityDefaults(chosen, nextItem)
                            },
                            testTag = "condition_activity_dropdown"
                        )

                        // Step 2: Select Item matching Activity
                        ConditionDropdownSelector(
                            label = "2. เลือกรายการที่ตรงกับกิจกรรม",
                            selectedLabel = if (selectedItem == "all") "ทุกรายการของกิจกรรมนี้" else selectedItem,
                            allOptionLabel = "ทุกรายการของกิจกรรมนี้",
                            options = matchingItems,
                            onSelect = { chosen ->
                                selectedItem = chosen
                                applyFormActivityDefaults(selectedActivity, chosen)
                            },
                            testTag = "condition_item_dropdown"
                        )

                        // Step 3: Select / Edit Display Date (when to show the list)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = if (selectedDate == "all") "ทุกวัน" else selectedDate,
                                    onValueChange = { input ->
                                        selectedDate = if (input.trim() == "ทุกวัน") "all" else input
                                    },
                                    label = { Text("3. วันที่ในการแสดงรายชื่อ (แก้ไขได้)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("condition_date_input")
                                )
                                OutlinedButton(
                                    onClick = { showDatePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, KittyPink),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("condition_date_picker_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "เลือกวันที่จากปฏิทิน",
                                        tint = KittyPinkDark
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val todayStr = TicketScheduleHelper.todayThaiDate(currentTimeMillis)
                                val tomorrowStr = TicketScheduleHelper.tomorrowThaiDate(currentTimeMillis)
                                FilterChip(
                                    selected = TicketScheduleHelper.datesMatch(selectedDate, todayStr),
                                    onClick = { selectedDate = todayStr },
                                    label = { Text("วันนี้", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = TicketScheduleHelper.datesMatch(selectedDate, tomorrowStr),
                                    onClick = { selectedDate = tomorrowStr },
                                    label = { Text("พรุ่งนี้", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = selectedDate == "all",
                                    onClick = { selectedDate = "all" },
                                    label = { Text("ทุกวัน", style = MaterialTheme.typography.labelSmall) }
                                )
                                suggestedDates
                                    .filterNot {
                                        TicketScheduleHelper.datesMatch(it, todayStr) ||
                                            TicketScheduleHelper.datesMatch(it, tomorrowStr)
                                    }
                                    .forEach { d ->
                                        FilterChip(
                                            selected = TicketScheduleHelper.datesMatch(selectedDate, d),
                                            onClick = { selectedDate = d },
                                            label = { Text(d, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                            }
                        }

                        // Step 4: Display Time Window (Editable) + Optional Round Time
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "4. ช่วงเวลาที่ให้แสดงรายชื่อ (แก้ไขได้)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showStartTimePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, KittyPink),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("condition_start_time_button")
                                ) {
                                    Text("เริ่ม $startTime", color = KittyPinkDark, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { showEndTimePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, KittyPink),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("condition_end_time_button")
                                ) {
                                    Text("ถึง $endTime", color = KittyPinkDark, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val presets = listOf(
                                    Triple("เช้า", "05:00", "12:00"),
                                    Triple("บ่าย", "12:01", "17:00"),
                                    Triple("เย็น", "17:01", "23:59"),
                                    Triple("ทั้งวัน", "00:00", "23:59")
                                )
                                presets.forEach { (title, s, e) ->
                                    FilterChip(
                                        selected = startTime == s && endTime == e,
                                        onClick = {
                                            startTime = s
                                            endTime = e
                                        },
                                        label = { Text("$title $s-$e", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (editingRuleId != null) {
                                OutlinedButton(
                                    onClick = { editingRuleId = null },
                                    modifier = Modifier.height(46.dp)
                                ) {
                                    Text("ยกเลิกแก้ไข")
                                }
                            }
                            Button(
                                onClick = {
                                    val normalizedDate = selectedDate.trim().ifBlank { "all" }
                                    val newRule = TicketScheduleRule(
                                        id = editingRuleId ?: TicketPickupPrefs.generateRandomKey8(),
                                        activity = selectedActivity,
                                        item = selectedItem,
                                        date = normalizedDate,
                                        displayStartTime = startTime,
                                        displayEndTime = endTime,
                                        roundTime = "all",
                                        isEnabled = true,
                                        formActivityRow = uiState.findFormActivityRow(selectedActivity, selectedItem)
                                    )
                                    onSaveRule(newRule)
                                    onShowMessage(
                                        if (editingRuleId != null) "อัปเดตเงื่อนไขเรียบร้อย ✨"
                                        else "เพิ่มเงื่อนไขรับบัตรแล้ว ✨"
                                    )
                                    editingRuleId = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LineGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("condition_save_rule_button")
                            ) {
                                Icon(
                                    imageVector = if (editingRuleId != null) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (editingRuleId != null) "บันทึกการแก้ไข" else "เพิ่มเงื่อนไข")
                            }
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = "📋 เงื่อนไขที่กำหนดไว้ (${uiState.ticketScheduleRules.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                if (uiState.ticketScheduleRules.isEmpty()) {
                    Text(
                        text = "ยังไม่มีเงื่อนไขที่กำหนดไว้ กรุณาเพิ่มเงื่อนไขด้านบนได้เลยค่ะ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    uiState.ticketScheduleRules.forEach { rule ->
                        val isActiveNow = TicketScheduleHelper.isRuleActiveAt(rule, currentTimeMillis)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActiveNow) LineGreenContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isActiveNow) LineGreen.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = when {
                                            !rule.isEnabled -> MaterialTheme.colorScheme.surfaceVariant
                                            isActiveNow -> LineGreen
                                            else -> AmberActivityBg
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                !rule.isEnabled -> "⏸️ ปิดอยู่"
                                                isActiveNow -> "🟢 แสดงอยู่ขณะนี้"
                                                else -> "⏳ กำหนดล่วงหน้า"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                !rule.isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant
                                                isActiveNow -> Color.White
                                                else -> AmberActivity
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = rule.isEnabled,
                                            onCheckedChange = { onToggleRule(rule.id, it) }
                                        )
                                        IconButton(
                                            onClick = {
                                                editingRuleId = rule.id
                                                selectedActivity = rule.activity
                                                selectedItem = rule.item
                                                selectedDate = rule.date
                                                startTime = rule.displayStartTime
                                                endTime = rule.displayEndTime
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "แก้ไขวันที่และเวลา",
                                                tint = KittyPinkDark
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (editingRuleId == rule.id) editingRuleId = null
                                                onDeleteRule(rule.id)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = "ลบเงื่อนไข",
                                                tint = RoseAlert
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "🎀 ${if (rule.activity == "all") "ทุกกิจกรรม" else rule.activity} • 🎁 ${if (rule.item == "all") "ทุกรายการ" else rule.item}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "📅 แสดงวันที่ ${if (rule.date == "all") "ทุกวัน" else rule.date} • ⏰ ${rule.displayStartTime}-${rule.displayEndTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = KittyPink)
            ) {
                Text("เสร็จสิ้น")
            }
        }
    )
}

@Composable
private fun ConditionDropdownSelector(
    label: String,
    selectedLabel: String,
    allOptionLabel: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KittyPink.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = KittyPinkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = label,
                    tint = KittyPinkDark
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(allOptionLabel) },
                onClick = {
                    onSelect("all")
                    expanded = false
                }
            )
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
