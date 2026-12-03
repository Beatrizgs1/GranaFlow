package br.edu.unasp.granaflow.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val GranaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object Dimens {
    val screenPadding = 20.dp
    val cardRadius = 24.dp
    val iconBox = 44.dp
    val fieldHeight = 54.dp
    val buttonHeight = 56.dp
}
