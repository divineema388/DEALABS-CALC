package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalculatorKeyColors(
  val digitSurface: Color,
  val digitContent: Color,
  val operatorSurface: Color,
  val operatorContent: Color,
  val utilitySurface: Color,
  val utilityContent: Color,
  val clearSurface: Color,
  val clearContent: Color,
  val equalsSurface: Color,
  val equalsContent: Color,
  val scientificSurface: Color,
  val scientificContent: Color,
  val displayWell: Color,
  val hairline: Color,
)

private val LightKeyColors = CalculatorKeyColors(
  digitSurface = CeramicWhite,
  digitContent = ObsidianInk,
  operatorSurface = VermilionSoft,
  operatorContent = VermilionDarkText,
  utilitySurface = SoftStone,
  utilityContent = ObsidianInk,
  clearSurface = ClearRoseSurface,
  clearContent = ClearRoseInk,
  equalsSurface = VermilionAccent,
  equalsContent = Color.White,
  scientificSurface = WarmSlateSurface,
  scientificContent = SlateMutedInk,
  displayWell = WarmSlateSurface,
  hairline = HairlineLight,
)

private val DarkKeyColors = CalculatorKeyColors(
  digitSurface = GraphiteKey,
  digitContent = IvoryInk,
  operatorSurface = DarkVermilionContainer,
  operatorContent = DarkVermilionInk,
  utilitySurface = ElevatedSlateKey,
  utilityContent = IvoryInk,
  clearSurface = DarkClearSurface,
  clearContent = DarkClearInk,
  equalsSurface = BrightVermilion,
  equalsContent = Color.White,
  scientificSurface = DisplayWellDark,
  scientificContent = CoolSilverInk,
  displayWell = DisplayWellDark,
  hairline = HairlineDark,
)

val LocalCalculatorKeyColors = staticCompositionLocalOf { LightKeyColors }

private val DarkColorScheme = darkColorScheme(
  primary = BrightVermilion,
  onPrimary = Color.White,
  primaryContainer = DarkVermilionContainer,
  onPrimaryContainer = DarkVermilionInk,
  secondary = ElevatedSlateKey,
  onSecondary = IvoryInk,
  background = CarbonCanvas,
  onBackground = IvoryInk,
  surface = CarbonCanvas,
  onSurface = IvoryInk,
  surfaceVariant = GraphiteKey,
  onSurfaceVariant = CoolSilverInk,
  outline = HairlineDark,
  error = DarkClearInk,
  errorContainer = DarkClearSurface,
  onErrorContainer = DarkClearInk,
)

private val LightColorScheme = lightColorScheme(
  primary = VermilionAccent,
  onPrimary = Color.White,
  primaryContainer = VermilionSoft,
  onPrimaryContainer = VermilionDarkText,
  secondary = SoftStone,
  onSecondary = ObsidianInk,
  background = AlabasterCanvas,
  onBackground = ObsidianInk,
  surface = AlabasterCanvas,
  onSurface = ObsidianInk,
  surfaceVariant = CeramicWhite,
  onSurfaceVariant = SlateMutedInk,
  outline = HairlineLight,
  error = ClearRoseInk,
  errorContainer = ClearRoseSurface,
  onErrorContainer = ClearRoseInk,
)

val CalculatorShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(28.dp),
)

@Composable
fun CalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val keyColors = if (darkTheme) DarkKeyColors else LightKeyColors

  androidx.compose.runtime.CompositionLocalProvider(
    LocalCalculatorKeyColors provides keyColors
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CalculatorTypography,
      shapes = CalculatorShapes,
      content = content,
    )
  }
}
