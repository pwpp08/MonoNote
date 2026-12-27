package com.mononote.app.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mononote.app.notifications.MonoNotificationManager
import com.mononote.app.ui.components.ButtonSize
import com.mononote.app.ui.components.ButtonVariant
import com.mononote.app.ui.components.MonoButton
import com.mononote.app.ui.components.MonoCard
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography
import com.mononote.app.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val colors = MonoTheme.colors

    val isNotificationEnabled by viewModel.isPersistentNotificationEnabled.collectAsState()
    val maxNotificationTasks by viewModel.maxNotificationTasks.collectAsState()
    val darkModeTheme by viewModel.darkModeTheme.collectAsState()
    val appTheme by viewModel.appTheme.collectAsState()
    val swipeRightAction by viewModel.swipeRightAction.collectAsState()
    val swipeLeftAction by viewModel.swipeLeftAction.collectAsState()
    val designSystem by viewModel.designSystem.collectAsState()
    val isVolumeSkipEnabled by viewModel.isVolumeSkipEnabled.collectAsState()
    val isPowerCameraEnabled by viewModel.isPowerCameraEnabled.collectAsState()
    val isGestureHapticEnabled by viewModel.isGestureHapticEnabled.collectAsState()

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.foreground
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Settings",
                    style = Typography.headlineMedium.copy(color = colors.foreground)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Appearance & Design Interfaces
            Text(
                text = "DESIGN SYSTEM & THEMES",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Design System Style",
                        style = Typography.titleMedium.copy(color = colors.foreground)
                    )

                    val designSystems = listOf(
                        Triple("MINIMAL", "Mono Minimal", "Sharp precision minimalism with subtle corners"),
                        Triple("APPLE_GLASS", "Apple Liquid Glass", "Frosted glass translucency, blur & rounder pill shapes"),
                        Triple("MATERIAL_YOU", "Material You 3 Expressive", "System dynamic wallpaper colors & playful expressive shapes")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        designSystems.forEach { (key, title, desc) ->
                            val isSelected = designSystem.equals(key, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(MonoTheme.shapes.buttonCornerRadius))
                                    .background(if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.secondary)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) colors.primary else colors.border,
                                        shape = RoundedCornerShape(MonoTheme.shapes.buttonCornerRadius)
                                    )
                                    .clickable { viewModel.setDesignSystem(key) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = Typography.titleSmall.copy(
                                            color = if (isSelected) colors.primary else colors.foreground
                                        )
                                    )
                                    Text(
                                        text = desc,
                                        style = Typography.bodySmall.copy(color = colors.mutedForeground)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Visual Interface",
                        style = Typography.titleMedium.copy(color = colors.foreground)
                    )

                    val themesList = listOf(
                        Triple("ZINC", "Pure Zinc", "Precision minimal monochrome"),
                        Triple("OLED", "OLED Pitch Black", "100% true black for OLED displays"),
                        Triple("LIQUID_GLASS", "Liquid Glass", "Translucent frosted glass styling"),
                        Triple("NORDIC", "Nordic Slate", "Cool blue-grey architectural slate"),
                        Triple("CYBER", "Cyber Terminal", "Matrix phosphor hacker terminal"),
                        Triple("SEPIA", "Warm Sepia", "Editorial warm paper aesthetics")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        themesList.forEach { (key, title, desc) ->
                            val isSelected = appTheme.equals(key, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) colors.primary.copy(alpha = 0.12f) else colors.secondary)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) colors.primary else colors.border,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setAppTheme(key) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = Typography.titleSmall.copy(
                                            color = if (isSelected) colors.primary else colors.foreground
                                        )
                                    )
                                    Text(
                                        text = desc,
                                        style = Typography.bodySmall.copy(color = colors.mutedForeground)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border)

                    Text(
                        text = "Color Mode",
                        style = Typography.titleMedium.copy(color = colors.foreground)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "SYSTEM" to "System",
                            "DARK" to "Dark",
                            "LIGHT" to "Light"
                        ).forEach { (key, label) ->
                            MonoButton(
                                onClick = { viewModel.setDarkModeTheme(key) },
                                variant = if (darkModeTheme == key) ButtonVariant.Default else ButtonVariant.Outline,
                                size = ButtonSize.Sm,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label)
                            }
                        }
                    }
                }
            }

            // Swipe Gestures (Gmail-style)
            Text(
                text = "SWIPE ACTIONS (GMAIL STYLE)",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Swipe Right
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Swipe Right Action (→)",
                            style = Typography.titleSmall.copy(color = colors.foreground)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("DELETE" to "Delete", "COMPLETE" to "Complete", "NONE" to "None").forEach { (action, label) ->
                                MonoButton(
                                    onClick = { viewModel.setSwipeRightAction(action) },
                                    variant = if (swipeRightAction == action) ButtonVariant.Default else ButtonVariant.Outline,
                                    size = ButtonSize.Sm,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border)

                    // Swipe Left
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Swipe Left Action (←)",
                            style = Typography.titleSmall.copy(color = colors.foreground)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("COMPLETE" to "Complete", "DELETE" to "Delete", "NONE" to "None").forEach { (action, label) ->
                                MonoButton(
                                    onClick = { viewModel.setSwipeLeftAction(action) },
                                    variant = if (swipeLeftAction == action) ButtonVariant.Default else ButtonVariant.Outline,
                                    size = ButtonSize.Sm,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label)
                                }
                            }
                        }
                    }
                }
            }

            // Persistent Notification Section
            Text(
                text = "PERSISTENT NOTIFICATION",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Show in Notification Shade",
                                style = Typography.bodyLarge.copy(color = colors.foreground)
                            )
                            Text(
                                text = "Display your clean task box on homescreen & lockscreen.",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }

                        Switch(
                            checked = isNotificationEnabled,
                            onCheckedChange = { viewModel.setPersistentNotificationEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.primaryForeground,
                                checkedTrackColor = colors.primary,
                                uncheckedThumbColor = colors.mutedForeground,
                                uncheckedTrackColor = colors.input
                            )
                        )
                    }

                    if (isNotificationEnabled) {
                        HorizontalDivider(color = colors.border)

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Preview Count",
                                        style = Typography.bodyLarge.copy(color = colors.foreground)
                                    )
                                    Text(
                                        text = "Maximum tasks shown simultaneously ($maxNotificationTasks items)",
                                        style = Typography.bodySmall.copy(color = colors.mutedForeground)
                                    )
                                }

                                // Stepper Control
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.secondary)
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (maxNotificationTasks > 1) {
                                                viewModel.setMaxNotificationTasks(maxNotificationTasks - 1)
                                            }
                                        },
                                        enabled = maxNotificationTasks > 1,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Remove,
                                            contentDescription = "Decrease",
                                            tint = if (maxNotificationTasks > 1) colors.foreground else colors.mutedForeground.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Text(
                                        text = "$maxNotificationTasks",
                                        style = Typography.titleMedium.copy(color = colors.foreground),
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )

                                    IconButton(
                                        onClick = {
                                            if (maxNotificationTasks < 10) {
                                                viewModel.setMaxNotificationTasks(maxNotificationTasks + 1)
                                            }
                                        },
                                        enabled = maxNotificationTasks < 10,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Increase",
                                            tint = if (maxNotificationTasks < 10) colors.foreground else colors.mutedForeground.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Quick preset pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(3, 5, 7, 10).forEach { count ->
                                    MonoButton(
                                        onClick = { viewModel.setMaxNotificationTasks(count) },
                                        variant = if (maxNotificationTasks == count) ButtonVariant.Default else ButtonVariant.Outline,
                                        size = ButtonSize.Sm,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("$count items")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Hardware Gestures & System Controls (OxygenOS 16 / OnePlus 13s)
            Text(
                text = "HARDWARE CONTROLS & GESTURES (OXYGENOS 16)",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Hardware Key Controls",
                        style = Typography.titleMedium.copy(color = colors.foreground)
                    )
                    Text(
                        text = "Custom hardware shortcuts optimized for your OnePlus 13s running OxygenOS 16.",
                        style = Typography.bodySmall.copy(color = colors.mutedForeground)
                    )

                    // Accessibility Service Status Banner & Button
                    val isServiceActive = isAccessibilityServiceEnabled(context)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(MonoTheme.shapes.buttonCornerRadius))
                            .background(if (isServiceActive) colors.secondary else colors.destructive.copy(alpha = 0.1f))
                            .border(
                                1.dp,
                                if (isServiceActive) colors.border else colors.destructive.copy(alpha = 0.4f),
                                RoundedCornerShape(MonoTheme.shapes.buttonCornerRadius)
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isServiceActive) "Accessibility Service Active" else "Permission Required",
                                style = Typography.labelLarge.copy(
                                    color = if (isServiceActive) colors.foreground else colors.destructive
                                )
                            )
                            Text(
                                text = if (isServiceActive)
                                    "MonoNote is monitoring volume & power gestures."
                                else
                                    "Enable 'MonoNote Media & Gesture Service' in Android Accessibility.",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }
                        MonoButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Ignore
                                }
                            },
                            size = ButtonSize.Sm,
                            variant = if (isServiceActive) ButtonVariant.Outline else ButtonVariant.Default
                        ) {
                            Text(if (isServiceActive) "Settings" else "Enable")
                        }
                    }

                    HorizontalDivider(color = colors.border)

                    // Volume Long-Press Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Screen-Off Volume Track Skip",
                                style = Typography.bodyLarge.copy(color = colors.foreground)
                            )
                            Text(
                                text = "Long press Vol Up for next song, Vol Down for previous song when screen is off and music is playing.",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }
                        Switch(
                            checked = isVolumeSkipEnabled,
                            onCheckedChange = { viewModel.setVolumeSkipEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.primaryForeground,
                                checkedTrackColor = colors.primary,
                                uncheckedThumbColor = colors.mutedForeground,
                                uncheckedTrackColor = colors.input
                            )
                        )
                    }

                    HorizontalDivider(color = colors.border)

                    // Power Double-Press Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Power Button Double-Press Camera",
                                style = Typography.bodyLarge.copy(color = colors.foreground)
                            )
                            Text(
                                text = "Quickly double-press power button (screen on or off) to launch Camera immediately.",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }
                        Switch(
                            checked = isPowerCameraEnabled,
                            onCheckedChange = { viewModel.setPowerCameraEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.primaryForeground,
                                checkedTrackColor = colors.primary,
                                uncheckedThumbColor = colors.mutedForeground,
                                uncheckedTrackColor = colors.input
                            )
                        )
                    }

                    HorizontalDivider(color = colors.border)

                    // Haptic Feedback Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gesture Haptic Feedback",
                                style = Typography.bodyLarge.copy(color = colors.foreground)
                            )
                            Text(
                                text = "Feel a subtle tactile vibration when skipping tracks or triggering camera.",
                                style = Typography.bodySmall.copy(color = colors.mutedForeground)
                            )
                        }
                        Switch(
                            checked = isGestureHapticEnabled,
                            onCheckedChange = { viewModel.setGestureHapticEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.primaryForeground,
                                checkedTrackColor = colors.primary,
                                uncheckedThumbColor = colors.mutedForeground,
                                uncheckedTrackColor = colors.input
                            )
                        )
                    }
                }
            }

            // Lockscreen & System Permissions
            Text(
                text = "LOCKSCREEN & PERMISSIONS",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        putExtra(Settings.EXTRA_CHANNEL_ID, MonoNotificationManager.CHANNEL_PERSISTENT_ID)
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        val fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(fallback)
                                    }
                                } else {
                                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    }
                                    context.startActivity(intent)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = colors.foreground,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Lockscreen Notification Channel",
                                    style = Typography.bodyLarge.copy(color = colors.foreground)
                                )
                                Text(
                                    text = "Set 'On Lock screen' -> 'Show all notification content'",
                                    style = Typography.bodySmall.copy(color = colors.mutedForeground)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(color = colors.border)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                context.startActivity(intent)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = colors.foreground,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "All App Notification Settings",
                                    style = Typography.bodyLarge.copy(color = colors.foreground)
                                )
                                Text(
                                    text = "Manage OS lockscreen, banner & badge permissions",
                                    style = Typography.bodySmall.copy(color = colors.mutedForeground)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = colors.mutedForeground,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Local-First Storage & About
            Text(
                text = "PRIVACY & ABOUT",
                style = Typography.labelSmall.copy(color = colors.mutedForeground)
            )

            MonoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = colors.foreground,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "100% Local-First Storage",
                            style = Typography.titleMedium.copy(color = colors.foreground)
                        )
                    }

                    Text(
                        text = "MonoNote stores all your notes, checklists, subtasks, and reminders locally on your device in a secure SQLite database. No data ever leaves your phone.",
                        style = Typography.bodySmall.copy(color = colors.mutedForeground)
                    )

                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "MonoNote v1.2.0 • Hallmark & Liquid Glass Edition",
                        style = Typography.labelSmall.copy(color = colors.mutedForeground)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun isAccessibilityServiceEnabled(context: android.content.Context): Boolean {
    val serviceName = "com.mononote.app/.service.MonoGestureAccessibilityService"
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: ""
    return enabledServices.contains(serviceName) || enabledServices.contains("MonoGestureAccessibilityService")
}

