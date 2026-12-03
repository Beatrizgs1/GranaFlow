package br.edu.unasp.granaflow.presentation.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.unasp.granaflow.core.DateUtils
import br.edu.unasp.granaflow.navigation.Routes
import br.edu.unasp.granaflow.ui.theme.Dimens
import br.edu.unasp.granaflow.ui.theme.GranaTheme
import br.edu.unasp.granaflow.ui.theme.NavyMuted

@Composable
fun GranaLogo(highlightFlow: Boolean = false, modifier: Modifier = Modifier) {
    val c = GranaTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(36.dp)
                .shadow(6.dp, RoundedCornerShape(10.dp), spotColor = c.primary)
                .clip(RoundedCornerShape(10.dp))
                .background(c.primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.BarChart, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = c.ink)) { append("Grana") }
                withStyle(SpanStyle(color = if (highlightFlow) c.primary else c.ink)) { append("Flow") }
            },
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )
    }
}

@Composable
fun HeaderIconButton(icon: ImageVector, description: String, onClick: () -> Unit, badge: Int = 0) {
    val c = GranaTheme.colors
    Box {
        Box(
            Modifier
                .size(Dimens.iconBox)
                .shadow(4.dp, RoundedCornerShape(14.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(14.dp))
                .background(c.surface)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, description, tint = c.ink, modifier = Modifier.size(22.dp))
        }
        if (badge > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(c.mint),
                contentAlignment = Alignment.Center
            ) {
                Text(if (badge > 9) "9+" else badge.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B3B1F))
            }
        }
    }
}

@Composable
fun ScreenHeader(overline: String, title: String, action: @Composable () -> Unit) {
    val c = GranaTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.screenPadding)
            .padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(overline, style = MaterialTheme.typography.bodyMedium, color = c.muted)
            Spacer(Modifier.height(2.dp))
            Text(title, style = MaterialTheme.typography.headlineLarge, color = c.ink)
        }
        action()
    }
}

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun GranaBottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val c = GranaTheme.colors
    val items = listOf(
        NavItem(Routes.FLUXO, "Fluxo", Icons.Outlined.Home),
        NavItem(Routes.MOVIMENTOS, "Movimentos", Icons.AutoMirrored.Outlined.FormatListBulleted),
        NavItem(Routes.METAS, "Metas", Icons.Outlined.TrackChanges),
        NavItem(Routes.PERFIL, "Perfil", Icons.Outlined.Person)
    )
    Box(
        Modifier
            .fillMaxWidth()
            .background(c.background)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(c.navy)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val selected = item.route == currentRoute
                val tint = if (selected) c.mint else NavyMuted
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) c.mint.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { if (!selected) onNavigate(item.route) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(item.icon, item.label, tint = tint, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        item.label,
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun GranaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val c = GranaTheme.colors
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = c.ink)
        Spacer(Modifier.height(8.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = { Text(placeholder, color = c.muted) },
            visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            if (visible) "Esconder senha" else "Mostrar senha",
                            tint = c.muted
                        )
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = c.field,
                unfocusedContainerColor = c.field,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = c.ink,
                unfocusedTextColor = c.ink,
                cursorColor = c.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, c.line, RoundedCornerShape(16.dp))
        )
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, loading: Boolean = false, enabled: Boolean = true) {
    val c = GranaTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.primary,
            contentColor = c.onPrimary,
            disabledContainerColor = c.primary.copy(alpha = 0.6f),
            disabledContentColor = c.onPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.buttonHeight)
            .shadow(10.dp, RoundedCornerShape(18.dp), spotColor = c.primary)
    ) {
        if (loading) {
            CircularProgressIndicator(color = c.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
        }
    }
}

@Composable
fun GranaCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = GranaTheme.colors
    Box(
        modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(Dimens.cardRadius), ambientColor = Color.Black.copy(alpha = 0.06f))
            .clip(RoundedCornerShape(Dimens.cardRadius))
            .background(c.surface)
    ) { content() }
}

@Composable
fun IconTile(icon: ImageVector, tint: Color, background: Color, size: Dp = Dimens.iconBox, shape: Shape = RoundedCornerShape(14.dp)) {
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun DateBadge(millis: Long) {
    Column(
        Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1F4E5F)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(DateUtils.localDate(millis).dayOfMonth.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 18.sp)
        Text(DateUtils.monthShort(millis).uppercase(), color = Color.White.copy(alpha = 0.8f), fontSize = 9.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Avatar(photoPath: String?, name: String, size: Dp, shape: Shape, modifier: Modifier = Modifier) {
    val c = GranaTheme.colors
    val bitmap = remember(photoPath) {
        photoPath?.let { runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull() }
    }
    if (bitmap != null) {
        Image(bitmap, "Foto de perfil", contentScale = ContentScale.Crop, modifier = modifier.size(size).clip(shape))
    } else {
        val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
        Box(
            modifier
                .size(size)
                .clip(shape)
                .background(c.mintSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(initials.ifEmpty { "G" }, color = c.primary, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
        }
    }
}

@Composable
fun EmptyState(title: String, message: String, modifier: Modifier = Modifier) {
    val c = GranaTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = c.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.muted, textAlign = TextAlign.Center)
    }
}
