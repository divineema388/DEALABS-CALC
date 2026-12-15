package com.example.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFamily

enum class KeyVariant {
  DIGIT,
  OPERATOR,
  UTILITY,
  CLEAR,
  EQUALS,
  SCIENTIFIC,
}

@Composable
fun CalculatorKeyButton(
  label: String,
  testTag: String,
  variant: KeyVariant,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  contentDescription: String? = null,
  fontSize: TextUnit = 26.sp,
  shape: Shape = RoundedCornerShape(22.dp),
  isHighlighted: Boolean = false,
) {
  val keyColors = LocalCalculatorKeyColors.current
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.93f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessHigh,
    ),
    label = "key_scale",
  )

  val (targetContainer, targetContent) = when (variant) {
    KeyVariant.DIGIT -> keyColors.digitSurface to keyColors.digitContent
    KeyVariant.OPERATOR -> keyColors.operatorSurface to keyColors.operatorContent
    KeyVariant.UTILITY -> keyColors.utilitySurface to keyColors.utilityContent
    KeyVariant.CLEAR -> keyColors.clearSurface to keyColors.clearContent
    KeyVariant.EQUALS -> keyColors.equalsSurface to keyColors.equalsContent
    KeyVariant.SCIENTIFIC ->
      if (isHighlighted) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
      } else {
        keyColors.scientificSurface to keyColors.scientificContent
      }
  }

  val animatedContainer by animateColorAsState(
    targetValue = targetContainer,
    label = "key_container",
  )
  val animatedContent by animateColorAsState(
    targetValue = targetContent,
    label = "key_content",
  )

  val border = when (variant) {
    KeyVariant.DIGIT -> BorderStroke(1.dp, keyColors.hairline.copy(alpha = 0.45f))
    KeyVariant.SCIENTIFIC -> BorderStroke(1.dp, keyColors.hairline.copy(alpha = 0.6f))
    else -> null
  }

  val elevation = when (variant) {
    KeyVariant.EQUALS -> 4.dp
    KeyVariant.DIGIT -> 1.dp
    else -> 0.dp
  }

  Surface(
    onClick = {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onClick()
    },
    modifier = modifier
      .minimumInteractiveComponentSize()
      .heightIn(min = 48.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .testTag(testTag)
      .semantics {
        role = Role.Button
        if (contentDescription != null) {
          this.contentDescription = contentDescription
        }
      },
    shape = shape,
    color = animatedContainer,
    contentColor = animatedContent,
    border = border,
    shadowElevation = elevation,
    interactionSource = interactionSource,
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(PaddingValues(horizontal = 4.dp, vertical = 2.dp)),
      contentAlignment = Alignment.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          modifier = Modifier.size(24.dp),
        )
      } else {
        Text(
          text = label,
          fontFamily = if (variant == KeyVariant.SCIENTIFIC) JetBrainsMonoFamily else SpaceGroteskFamily,
          fontWeight = when (variant) {
            KeyVariant.EQUALS, KeyVariant.OPERATOR -> FontWeight.SemiBold
            KeyVariant.SCIENTIFIC -> FontWeight.Medium
            else -> FontWeight.Medium
          },
          fontSize = fontSize,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Clip,
        )
      }
    }
  }
}

@Composable
fun CompactPillButton(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
) {
  val keyColors = LocalCalculatorKeyColors.current
  val containerColor by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      keyColors.scientificSurface
    },
    label = "pill_bg",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.onPrimaryContainer
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    },
    label = "pill_fg",
  )

  Surface(
    onClick = onClick,
    modifier = modifier
      .minimumInteractiveComponentSize()
      .heightIn(min = 36.dp)
      .testTag(testTag)
      .semantics {
        role = Role.Button
        if (contentDescription != null) {
          this.contentDescription = contentDescription
        }
      },
    shape = RoundedCornerShape(50),
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else keyColors.hairline,
    ),
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}
