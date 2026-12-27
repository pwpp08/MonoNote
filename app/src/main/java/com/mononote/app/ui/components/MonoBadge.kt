package com.mononote.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography

enum class BadgeVariant {
    Default,
    Secondary,
    Outline,
    Muted
}

@Composable
fun MonoBadge(
    text: String,
    modifier: Modifier = Modifier,
    variant: BadgeVariant = BadgeVariant.Secondary,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val colors = MonoTheme.colors
    val shape = RoundedCornerShape(9999.dp)

    val (bgColor, textColor, border) = when (variant) {
        BadgeVariant.Default -> Triple(colors.primary, colors.primaryForeground, null)
        BadgeVariant.Secondary -> Triple(colors.secondary, colors.secondaryForeground, BorderStroke(1.dp, colors.border))
        BadgeVariant.Outline -> Triple(Color.Transparent, colors.foreground, BorderStroke(1.dp, colors.border))
        BadgeVariant.Muted -> Triple(colors.muted, colors.mutedForeground, null)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = text,
                style = Typography.labelSmall.copy(color = textColor)
            )
        }
    }
}
