package com.mononote.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mononote.app.ui.theme.MonoTheme

@Composable
fun MonoCard(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    backgroundColor: Color = MonoTheme.colors.card,
    borderColor: Color = MonoTheme.colors.border,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val effectiveShape = shape ?: RoundedCornerShape(MonoTheme.shapes.cardCornerRadius)
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = MonoTheme.colors.foreground.copy(alpha = 0.1f)),
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .clip(effectiveShape)
            .border(BorderStroke(borderWidth, borderColor), effectiveShape)
            .background(backgroundColor)
            .then(clickableModifier)
            .padding(16.dp)
    ) {
        content()
    }
}
