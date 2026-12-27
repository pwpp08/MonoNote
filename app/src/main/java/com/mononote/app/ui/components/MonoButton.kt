package com.mononote.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.mononote.app.ui.theme.MonoTheme
import com.mononote.app.ui.theme.Typography

enum class ButtonVariant {
    Default,
    Secondary,
    Outline,
    Ghost,
    Destructive
}

enum class ButtonSize {
    Sm,
    Md,
    Lg,
    Icon
}

@Composable
fun MonoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Md,
    enabled: Boolean = true,
    shape: Shape? = null,
    content: @Composable RowScope.() -> Unit
) {
    val effectiveShape = shape ?: RoundedCornerShape(MonoTheme.shapes.buttonCornerRadius)
    val colors = MonoTheme.colors

    val backgroundColor = when (variant) {
        ButtonVariant.Default -> if (enabled) colors.primary else colors.primary.copy(alpha = 0.5f)
        ButtonVariant.Secondary -> if (enabled) colors.secondary else colors.secondary.copy(alpha = 0.5f)
        ButtonVariant.Outline -> Color.Transparent
        ButtonVariant.Ghost -> Color.Transparent
        ButtonVariant.Destructive -> if (enabled) colors.destructive else colors.destructive.copy(alpha = 0.5f)
    }

    val contentColor = when (variant) {
        ButtonVariant.Default -> colors.primaryForeground
        ButtonVariant.Secondary -> colors.secondaryForeground
        ButtonVariant.Outline -> if (enabled) colors.foreground else colors.mutedForeground
        ButtonVariant.Ghost -> if (enabled) colors.foreground else colors.mutedForeground
        ButtonVariant.Destructive -> colors.destructiveForeground
    }

    val border = when (variant) {
        ButtonVariant.Outline -> BorderStroke(1.dp, if (enabled) colors.border else colors.border.copy(alpha = 0.5f))
        else -> null
    }

    val padding = when (size) {
        ButtonSize.Sm -> PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ButtonSize.Md -> PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ButtonSize.Lg -> PaddingValues(horizontal = 24.dp, vertical = 14.dp)
        ButtonSize.Icon -> PaddingValues(8.dp)
    }

    val minHeight = when (size) {
        ButtonSize.Sm -> 32.dp
        ButtonSize.Md -> 40.dp
        ButtonSize.Lg -> 48.dp
        ButtonSize.Icon -> 36.dp
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = minHeight)
            .clip(effectiveShape)
            .then(if (border != null) Modifier.border(border, effectiveShape) else Modifier)
            .background(backgroundColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = contentColor.copy(alpha = 0.2f)),
                onClick = onClick
            )
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProvideTextStyle(
                value = Typography.labelLarge.copy(color = contentColor)
            ) {
                content()
            }
        }
    }
}
