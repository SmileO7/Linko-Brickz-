@file:OptIn(ExperimentalTextApi::class) // variable Schriftstärke

package com.linkobrickz.app.ui.auth

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.linkobrickz.app.R
import com.linkobrickz.app.ui.theme.*

private fun rubikFont(weight: FontWeight) = Font(
    R.font.rubik,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

private val Rubik = FontFamily(rubikFont(FontWeight.SemiBold), rubikFont(FontWeight.ExtraBold))

/** Rote Bauplatte mit drei Steinen und einer Überschrift. */
@Composable
private fun BaseplateHeader(title: String, height: Dp, titleTop: Dp, titleSize: TextUnit) {
    val textShadowOffset = with(LocalDensity.current) { 3.dp.toPx() }
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .background(BrickRed)
            .clipToBounds()
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val pitch = 40.dp.toPx()
            var y = 19.dp.toPx()
            while (y < size.height) {
                var x = 20.dp.toPx()
                while (x < size.width) {
                    drawCircle(StudShadowRed, 13.dp.toPx(), Offset(x, y + 3.dp.toPx()))
                    drawCircle(StudRed, 13.dp.toPx(), Offset(x, y))
                    x += pitch
                }
                y += pitch
            }
            brick(column = 1, row = 1, width = 2, height = 2, top = BrickYellow, edge = BrickYellowEdge)
            brick(column = 3, row = 2, width = 4, height = 1, top = BrickBlue, edge = BrickBlueEdge)
            brick(column = 6, row = 1, width = 2, height = 1, top = Color.White, edge = BrickWhiteEdge)
        }
        Text(
            title,
            modifier = Modifier.padding(start = 24.dp, top = titleTop),
            color = Color.White,
            style = TextStyle(
                fontFamily = Rubik,
                fontWeight = FontWeight.ExtraBold,
                fontSize = titleSize,
                lineHeight = titleSize,
                letterSpacing = (-0.5).sp,
                shadow = Shadow(DeepRed, Offset(0f, textShadowOffset), blurRadius = 0f)
            )
        )
        StudEdge(Modifier.align(Alignment.BottomCenter))
    }
}

/** Gemeinsamer Rahmen: Bauplatte oben, darunter das scrollbare Formular. */
@Composable
fun BrickAuthLayout(
    title: String,
    headerHeight: Dp,
    titleTop: Dp,
    titleSize: TextUnit,
    content: @Composable ColumnScope.() -> Unit
) {
    val scroll = rememberScrollState()
    val scrolled by remember { derivedStateOf { scroll.value > 0 } }

    LightStatusBarIcons()

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scroll)
        ) {
            BaseplateHeader(title, headerHeight, titleTop, titleSize)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
        // Sobald der rote Kopf weggescrollt ist, bleiben die weißen Symbole lesbar.
        if (scrolled) {
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(BrickRed)
            )
        }
    }
}

/** Stein von oben; Spalte, Zeile und Größe zählen in Noppen. */
private fun DrawScope.brick(column: Int, row: Int, width: Int, height: Int, top: Color, edge: Color) {
    val pitch = 40.dp.toPx()
    val one = 1.dp.toPx()
    val left = column * pitch
    val upper = row * pitch
    val brickSize = Size(width * pitch - 2 * one, height * pitch - 2 * one)
    val corner = CornerRadius(4 * one)

    drawRoundRect(Color(0x593C0000), Offset(left + one, upper + 5 * one), brickSize, corner)
    drawRoundRect(top, Offset(left + one, upper + one), brickSize, corner)
    for (i in 0 until width) {
        for (j in 0 until height) {
            val center = Offset(left + i * pitch + 20 * one, upper + j * pitch + 19 * one)
            drawCircle(Color(0x38000000), 13 * one, center + Offset(one, 3 * one))
            drawCircle(top, 13 * one, center)
            drawCircle(edge, 13 * one, center, style = Stroke(1.5f * one))
        }
    }
}

/** Weiße Noppen, die vom Formular in den roten Kopf ragen. */
@Composable
private fun StudEdge(modifier: Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        repeat(5) {
            Box(
                Modifier
                    .size(44.dp, 14.dp)
                    .background(Color.White, RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
            )
        }
    }
}

/** Knopf in Form eines Steins von der Seite: grau, solange er gesperrt ist. */
@Composable
fun BrickButton(text: String, enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
    val face = if (enabled) BrickRed else DisabledBrick
    val edge = if (enabled) DeepRed else DisabledBrickEdge

    Column(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            repeat(6) {
                Box(
                    Modifier
                        .size(28.dp, 9.dp)
                        .background(face, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                )
            }
        }
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BrickRed,
                contentColor = Color.White,
                disabledContainerColor = DisabledBrick,
                disabledContentColor = DisabledBrickText
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .drawBehind {
                    drawRoundRect(edge, Offset(0f, 6.dp.toPx()), size, CornerRadius(6.dp.toPx()))
                }
        ) {
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(text, fontFamily = Rubik, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }
    }
}

/** Weiße Symbole in der Statusleiste, solange dieser Bildschirm sichtbar ist. */
@Composable
private fun LightStatusBarIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.context as Activity).window
        val bars = WindowCompat.getInsetsController(window, view)
        val before = bars.isAppearanceLightStatusBars
        bars.isAppearanceLightStatusBars = false
        onDispose { bars.isAppearanceLightStatusBars = before }
    }
}

@Composable
fun BrickField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(8.dp)
    val borderColor = when {
        isError -> BrickRed
        focused -> InkDark
        else -> Color.Transparent
    }

    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        interactionSource = interaction,
        shape = shape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = ThumbBackground,
            errorContainerColor = ErrorSurface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            focusedLabelColor = InkMuted,
            unfocusedLabelColor = InkMuted,
            errorLabelColor = InkMuted,
            cursorColor = InkDark
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .border(2.dp, borderColor, shape)
    )
}
