package com.example.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalCalculatorKeyColors
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val isDarkActive = state.isDarkOverride ?: isSystemInDarkTheme()
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current
  val copiedLabel = stringResource(R.string.label_copied)

  fun copyValueToClipboard(text: String) {
    if (text.isBlank()) return
    clipboardManager.setText(AnnotatedString(text))
    coroutineScope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(copiedLabel)
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(horizontal = 16.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center,
    ) {
      val isWideLayout = maxWidth >= 600.dp

      if (isWideLayout) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1040.dp),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          Column(
            modifier = Modifier
              .weight(1.05f)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            TopUtilityBar(
              isScientificExpanded = true,
              showScientificToggle = false,
              angleMode = state.angleMode,
              isDarkActive = isDarkActive,
              hasHistory = state.history.isNotEmpty(),
              onToggleScientific = viewModel::onToggleScientific,
              onToggleAngleMode = viewModel::onToggleAngleMode,
              onToggleTheme = { viewModel.onToggleTheme(isDarkActive) },
              onOpenHistory = viewModel::onOpenHistory,
            )
            DisplayWell(
              state = state,
              onCopy = {
                val target = state.previewResult.ifEmpty { state.displayExpression }
                copyValueToClipboard(target)
              },
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            )
            ScientificKeypad(
              angleMode = state.angleMode,
              onToggleAngleMode = viewModel::onToggleAngleMode,
              onFunction = viewModel::onFunction,
              onConstant = viewModel::onConstant,
              onSquare = viewModel::onSquare,
              onPower = { viewModel.onOperator("^") },
              onFactorial = viewModel::onFactorial,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          StandardKeypad(
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onParenthesis = viewModel::onParenthesis,
            onPercent = viewModel::onPercent,
            onBackspace = viewModel::onBackspace,
            onClear = viewModel::onClear,
            onEquals = viewModel::onEquals,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          TopUtilityBar(
            isScientificExpanded = state.isScientificExpanded,
            showScientificToggle = true,
            angleMode = state.angleMode,
            isDarkActive = isDarkActive,
            hasHistory = state.history.isNotEmpty(),
            onToggleScientific = viewModel::onToggleScientific,
            onToggleAngleMode = viewModel::onToggleAngleMode,
            onToggleTheme = { viewModel.onToggleTheme(isDarkActive) },
            onOpenHistory = viewModel::onOpenHistory,
          )

          DisplayWell(
            state = state,
            onCopy = {
              val target = state.previewResult.ifEmpty { state.displayExpression }
              copyValueToClipboard(target)
            },
            modifier = Modifier
              .fillMaxWidth()
              .weight(if (state.isScientificExpanded) 0.78f else 1f),
          )

          AnimatedVisibility(
            visible = state.isScientificExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
          ) {
            ScientificKeypad(
              angleMode = state.angleMode,
              onToggleAngleMode = viewModel::onToggleAngleMode,
              onFunction = viewModel::onFunction,
              onConstant = viewModel::onConstant,
              onSquare = viewModel::onSquare,
              onPower = { viewModel.onOperator("^") },
              onFactorial = viewModel::onFactorial,
              modifier = Modifier.fillMaxWidth(),
            )
          }

          StandardKeypad(
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onParenthesis = viewModel::onParenthesis,
            onPercent = viewModel::onPercent,
            onBackspace = viewModel::onBackspace,
            onClear = viewModel::onClear,
            onEquals = viewModel::onEquals,
            modifier = Modifier
              .fillMaxWidth()
              .weight(if (state.isScientificExpanded) 1.55f else 1.72f),
          )
        }
      }
    }
  }

  if (state.isHistoryOpen) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = viewModel::onCloseHistory,
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
      HistorySheetContent(
        history = state.history,
        onSelectEntry = viewModel::onSelectHistoryItem,
        onClearHistory = viewModel::onClearHistory,
        onClose = viewModel::onCloseHistory,
      )
    }
  }
}

@Composable
private fun TopUtilityBar(
  isScientificExpanded: Boolean,
  showScientificToggle: Boolean,
  angleMode: AngleMode,
  isDarkActive: Boolean,
  hasHistory: Boolean,
  onToggleScientific: () -> Unit,
  onToggleAngleMode: () -> Unit,
  onToggleTheme: () -> Unit,
  onOpenHistory: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (showScientificToggle) {
        CompactPillButton(
          label = if (isScientificExpanded) {
            stringResource(R.string.label_sci)
          } else {
            stringResource(R.string.label_std)
          },
          selected = isScientificExpanded,
          testTag = "toggle_scientific",
          contentDescription = stringResource(R.string.cd_scientific_mode),
          onClick = onToggleScientific,
        )
      } else {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.padding(horizontal = 4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Functions,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      AnimatedVisibility(visible = isScientificExpanded) {
        CompactPillButton(
          label = if (angleMode == AngleMode.DEG) {
            stringResource(R.string.label_deg)
          } else {
            stringResource(R.string.label_rad)
          },
          selected = false,
          testTag = "toggle_angle_mode",
          contentDescription = "Angle unit ${angleMode.name}",
          onClick = onToggleAngleMode,
        )
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier.testTag("toggle_theme"),
      ) {
        Icon(
          imageVector = if (isDarkActive) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
          contentDescription = stringResource(R.string.cd_theme_toggle),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Box {
        IconButton(
          onClick = onOpenHistory,
          modifier = Modifier.testTag("toggle_history"),
        ) {
          Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = stringResource(R.string.cd_history),
            tint = if (hasHistory) {
              MaterialTheme.colorScheme.onSurface
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
        if (hasHistory) {
          Box(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(top = 10.dp, end = 10.dp)
              .size(8.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
          )
        }
      }
    }
  }
}

@Composable
private fun DisplayWell(
  state: CalculatorUiState,
  onCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val keyColors = LocalCalculatorKeyColors.current
  val scrollState = rememberScrollState()
  val accentColor = MaterialTheme.colorScheme.primary
  val textColor = MaterialTheme.colorScheme.onSurface
  val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

  LaunchedEffect(state.displayExpression) {
    scrollState.scrollTo(scrollState.maxValue)
  }

  val expressionTextSize = when {
    state.displayExpression.length <= 9 -> 54.sp
    state.displayExpression.length <= 13 -> 42.sp
    state.displayExpression.length <= 18 -> 34.sp
    else -> 28.sp
  }

  val styledExpression = remember(state.displayExpression, accentColor, textColor) {
    buildAnnotatedString {
      val ops = setOf('+', '−', '×', '÷', '^', '%', '(', ')')
      state.displayExpression.forEach { ch ->
        if (ch in ops) {
          withStyle(SpanStyle(color = accentColor)) {
            append(ch)
          }
        } else {
          withStyle(SpanStyle(color = textColor)) {
            append(ch)
          }
        }
      }
    }
  }

  val errorMessage = when (state.errorType) {
    CalcErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
    CalcErrorType.DOMAIN -> stringResource(R.string.error_domain)
    CalcErrorType.OVERFLOW -> stringResource(R.string.error_overflow)
    CalcErrorType.INVALID -> stringResource(R.string.error_invalid)
    null -> null
  }

  Surface(
    modifier = modifier.testTag("display_well"),
    shape = RoundedCornerShape(28.dp),
    color = keyColors.displayWell,
    border = BorderStroke(1.dp, keyColors.hairline),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .drawBehind {
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(
                accentColor.copy(alpha = 0.05f),
                keyColors.displayWell.copy(alpha = 0f),
              ),
              center = Offset(size.width * 0.85f, size.height * 0.15f),
              radius = size.maxDimension * 0.8f,
            )
          )
        }
        .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
      // Subtle top-left copy button when value is present
      if (state.displayExpression.isNotEmpty()) {
        IconButton(
          onClick = onCopy,
          modifier = Modifier
            .align(Alignment.TopStart)
            .size(48.dp)
            .testTag("copy_result_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.cd_copy_result),
            tint = mutedColor.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Column(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
          contentAlignment = Alignment.CenterEnd,
        ) {
          if (state.displayExpression.isEmpty()) {
            Text(
              text = "0",
              fontFamily = SpaceGroteskFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 54.sp,
              color = mutedColor.copy(alpha = 0.4f),
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier.testTag("display_expression"),
            )
          } else {
            Text(
              text = styledExpression,
              fontFamily = SpaceGroteskFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = expressionTextSize,
              lineHeight = expressionTextSize * 1.12f,
              letterSpacing = (-1.0).sp,
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier.testTag("display_expression"),
            )
          }
        }

        AnimatedContent(
          targetState = Pair(errorMessage, state.previewResult),
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "preview_or_error",
        ) { (err, preview) ->
          when {
            err != null -> {
              Text(
                text = err,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("display_error"),
              )
            }
            preview.isNotEmpty() -> {
              Text(
                text = "= $preview",
                style = MaterialTheme.typography.headlineMedium,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                  .clickable(onClick = onCopy)
                  .testTag("display_preview"),
              )
            }
            else -> {
              Spacer(modifier = Modifier.height(32.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScientificKeypad(
  angleMode: AngleMode,
  onToggleAngleMode: () -> Unit,
  onFunction: (String) -> Unit,
  onConstant: (String) -> Unit,
  onSquare: () -> Unit,
  onPower: () -> Unit,
  onFactorial: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalculatorKeyButton(
        label = angleMode.name,
        testTag = "key_angle_mode",
        variant = KeyVariant.SCIENTIFIC,
        isHighlighted = angleMode == AngleMode.RAD,
        fontSize = 14.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = onToggleAngleMode,
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "sin",
        testTag = "key_sin",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("sin(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "cos",
        testTag = "key_cos",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("cos(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "tan",
        testTag = "key_tan",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("tan(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "π",
        testTag = "key_pi",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 17.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onConstant("π") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "e",
        testTag = "key_e",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 16.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onConstant("e") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CalculatorKeyButton(
        label = "ln",
        testTag = "key_ln",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("ln(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "log",
        testTag = "key_log",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("log(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "√",
        testTag = "key_sqrt",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 18.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = { onFunction("√(") },
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "x²",
        testTag = "key_square",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = onSquare,
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "xʸ",
        testTag = "key_power",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 15.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = onPower,
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
      CalculatorKeyButton(
        label = "!",
        testTag = "key_factorial",
        variant = KeyVariant.SCIENTIFIC,
        fontSize = 17.sp,
        shape = RoundedCornerShape(16.dp),
        onClick = onFactorial,
        modifier = Modifier
          .weight(1f)
          .height(48.dp),
      )
    }
  }
}

@Composable
private fun StandardKeypad(
  onDigit: (String) -> Unit,
  onDecimal: () -> Unit,
  onOperator: (String) -> Unit,
  onParenthesis: () -> Unit,
  onPercent: () -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CalculatorKeyButton(
        label = "AC",
        testTag = "key_clear",
        variant = KeyVariant.CLEAR,
        fontSize = 22.sp,
        onClick = onClear,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "( )",
        testTag = "key_paren",
        variant = KeyVariant.UTILITY,
        fontSize = 22.sp,
        onClick = onParenthesis,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "%",
        testTag = "key_percent",
        variant = KeyVariant.UTILITY,
        fontSize = 24.sp,
        onClick = onPercent,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "÷",
        testTag = "key_divide",
        variant = KeyVariant.OPERATOR,
        fontSize = 30.sp,
        onClick = { onOperator("÷") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CalculatorKeyButton(
        label = "7",
        testTag = "key_7",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("7") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "8",
        testTag = "key_8",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("8") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "9",
        testTag = "key_9",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("9") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "×",
        testTag = "key_multiply",
        variant = KeyVariant.OPERATOR,
        fontSize = 30.sp,
        onClick = { onOperator("×") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CalculatorKeyButton(
        label = "4",
        testTag = "key_4",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("4") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "5",
        testTag = "key_5",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("5") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "6",
        testTag = "key_6",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("6") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "−",
        testTag = "key_minus",
        variant = KeyVariant.OPERATOR,
        fontSize = 30.sp,
        onClick = { onOperator("−") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CalculatorKeyButton(
        label = "1",
        testTag = "key_1",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("1") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "2",
        testTag = "key_2",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("2") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "3",
        testTag = "key_3",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("3") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "+",
        testTag = "key_plus",
        variant = KeyVariant.OPERATOR,
        fontSize = 30.sp,
        onClick = { onOperator("+") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      CalculatorKeyButton(
        label = "0",
        testTag = "key_0",
        variant = KeyVariant.DIGIT,
        onClick = { onDigit("0") },
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = ".",
        testTag = "key_decimal",
        variant = KeyVariant.DIGIT,
        onClick = onDecimal,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "",
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescription = stringResource(R.string.cd_backspace),
        testTag = "key_backspace",
        variant = KeyVariant.UTILITY,
        onClick = onBackspace,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
      CalculatorKeyButton(
        label = "=",
        testTag = "key_equals",
        variant = KeyVariant.EQUALS,
        fontSize = 32.sp,
        onClick = onEquals,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      )
    }
  }
}

@Composable
private fun HistorySheetContent(
  history: List<HistoryEntry>,
  onSelectEntry: (HistoryEntry) -> Unit,
  onClearHistory: () -> Unit,
  onClose: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .padding(bottom = 24.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.label_history_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (history.isNotEmpty()) {
          TextButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.cd_clear_history))
          }
        }
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("close_history_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.cd_close_history),
          )
        }
      }
    }

    HorizontalDivider(
      modifier = Modifier.padding(vertical = 8.dp),
      color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
    )

    if (history.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 40.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.History,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.size(44.dp),
        )
        Text(
          text = stringResource(R.string.label_history_empty),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.label_history_empty_tip),
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .height(340.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(history, key = { it.id }) { entry ->
          Surface(
            onClick = { onSelectEntry(entry) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("history_item_${entry.id}"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = entry.displayExpression,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "= ${entry.displayResult}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
