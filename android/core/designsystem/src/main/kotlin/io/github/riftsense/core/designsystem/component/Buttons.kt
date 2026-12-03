package io.github.riftsense.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import io.github.riftsense.core.designsystem.theme.LocalRiftShapes
import io.github.riftsense.core.designsystem.theme.LocalRiftSpacing

enum class RiftButtonVariant {
    Primary,
    Tonal,
    Outlined,
    Text,
}

@Composable
fun RiftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: RiftButtonVariant = RiftButtonVariant.Primary,
    enabled: Boolean = true,
    leadingIcon: Painter? = null,
) {
    val spacing = LocalRiftSpacing.current
    val shape = LocalRiftShapes.current.full
    val contentPadding = PaddingValues(
        horizontal = spacing.lg,
        vertical = spacing.sm,
    )
    val minHeight = Modifier.heightIn(min = spacing.xxxl)
    val content: @Composable RowScope.() -> Unit = {
        if (leadingIcon != null) {
            Icon(
                painter = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = text,
            modifier = Modifier.padding(start = if (leadingIcon == null) spacing.xxs else spacing.sm),
        )
    }

    when (variant) {
        RiftButtonVariant.Primary -> Button(
            onClick = onClick,
            modifier = modifier.then(minHeight),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            content = content,
        )

        RiftButtonVariant.Tonal -> FilledTonalButton(
            onClick = onClick,
            modifier = modifier.then(minHeight),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            content = content,
        )

        RiftButtonVariant.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = modifier.then(minHeight),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            content = content,
        )

        RiftButtonVariant.Text -> TextButton(
            onClick = onClick,
            modifier = modifier.then(minHeight),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            content = content,
        )
    }
}
