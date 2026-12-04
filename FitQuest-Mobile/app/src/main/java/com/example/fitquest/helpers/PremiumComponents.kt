package com.example.fitquest.helpers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import com.example.fitquest.ui.theme.jakartaFont

/*
 * Shared building blocks of the premium design. Screens use these so cards,
 * buttons, bars and stats look the same everywhere.
 */

object FqShapes {
    val card = RoundedCornerShape(20.dp)
    val row = RoundedCornerShape(16.dp)
    val control = RoundedCornerShape(16.dp)
    val chip = RoundedCornerShape(10.dp)
}

/** A rounded surface with no border. The standard container for content. */
@Composable
fun FqCard(
    modifier: Modifier = Modifier,
    color: Color = CardBackground,
    shape: RoundedCornerShape = FqShapes.card,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/** The main action of a screen. One per screen. */
@Composable
fun FqPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    color: Color = SecondaryColor
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(if (enabled) 10.dp else 0.dp, FqShapes.control, ambientColor = color, spotColor = color),
        shape = FqShapes.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = White,
            disabledContainerColor = SurfaceRaised,
            disabledContentColor = TextSecondary
        ),
        elevation = null
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.size(8.dp))
        }
        Text(text, fontFamily = jakartaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** A quieter action that sits next to or below the primary button. */
@Composable
fun FqSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = FqShapes.control,
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceRaised,
            contentColor = TertiaryColor,
            disabledContainerColor = SurfaceRaised,
            disabledContentColor = TextSecondary
        ),
        elevation = null
    ) {
        Text(text, fontFamily = jakartaFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

/** A rounded progress bar. Gold for XP, white for neutral progress, green when done. */
@Composable
fun FqProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = White,
    height: Dp = 8.dp
) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(SurfaceRaised)
    ) {
        if (p > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(p)
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(color)
            )
        }
    }
}

/** A small stat: icon, big value, label. Used in rows of three. */
@Composable
fun FqStatTile(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = TertiaryColor
) {
    Column(
        modifier = modifier
            .clip(FqShapes.row)
            .background(CardBackground)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, fontFamily = jakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TertiaryColor, maxLines = 1)
            Text(label, fontFamily = jakartaFont, fontSize = 12.sp, color = TextSecondary, maxLines = 2)
        }
    }
}

/** Level, title and XP bar, the core of the game layer. */
@Composable
fun FqLevelCard(
    level: Int,
    title: String,
    xp: Int,
    xpPerLevel: Int = 100,
    modifier: Modifier = Modifier
) {
    FqCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Level $level", fontFamily = jakartaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = GoldColor)
                Text(title, fontFamily = jakartaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TertiaryColor)
            }
            Text("$xp / $xpPerLevel XP", fontFamily = jakartaFont, fontSize = 13.sp, color = TextSecondary)
        }
        FqProgressBar(progress = xp / xpPerLevel.toFloat(), color = GoldColor)
        Text("${(xpPerLevel - xp).coerceAtLeast(0)} XP to Level ${level + 1}", fontFamily = jakartaFont, fontSize = 13.sp, color = TextSecondary)
    }
}

/** A heading for a block of content, with an optional action on the right. */
@Composable
fun FqSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontFamily = jakartaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TertiaryColor)
        if (action != null && onAction != null) {
            Text(
                action,
                fontFamily = jakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = com.example.fitquest.ui.theme.AccentColor,
                modifier = Modifier
                    .clip(FqShapes.chip)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
    }
}

/** A tappable list row: leading slot, title, subtitle and a trailing slot. */
@Composable
fun FqListRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(FqShapes.row)
            .background(CardBackground)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (leading != null) leading()
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontFamily = jakartaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TertiaryColor)
            if (subtitle != null) Text(subtitle, fontFamily = jakartaFont, fontSize = 13.sp, color = TextSecondary)
        }
        if (trailing != null) trailing()
    }
}

/** A round avatar showing a person's first initial. */
@Composable
fun FqAvatar(name: String?, size: Dp = 44.dp, color: Color = com.example.fitquest.ui.theme.SurfaceHigh) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            (name?.trim()?.firstOrNull() ?: 'U').uppercaseChar().toString(),
            fontFamily = jakartaFont,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.4f).sp,
            color = White
        )
    }
}

/** A labelled text field in the premium style: label above, filled field, no outline. */
@Composable
fun FqTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    readOnly: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, fontFamily = jakartaFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextSecondary)
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            readOnly = readOnly,
            placeholder = { Text(placeholder, fontFamily = jakartaFont, color = TextSecondary) },
            leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = TextSecondary) } },
            trailingIcon = trailing,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            textStyle = androidx.compose.ui.text.TextStyle(fontFamily = jakartaFont, fontSize = 16.sp, color = TertiaryColor),
            shape = FqShapes.control,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = SecondaryColor,
                focusedTextColor = TertiaryColor,
                unfocusedTextColor = TertiaryColor
            )
        )
    }
}
