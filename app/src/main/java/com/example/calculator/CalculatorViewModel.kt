package com.example.calculator

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

@Immutable
data class HistoryEntry(
  val id: String = UUID.randomUUID().toString(),
  val expression: String,
  val displayExpression: String,
  val result: String,
  val displayResult: String,
)

@Immutable
data class CalculatorUiState(
  val expression: String = "",
  val displayExpression: String = "",
  val previewResult: String = "",
  val errorType: CalcErrorType? = null,
  val justEvaluated: Boolean = false,
  val isScientificExpanded: Boolean = false,
  val angleMode: AngleMode = AngleMode.DEG,
  val isDarkOverride: Boolean? = null,
  val history: List<HistoryEntry> = emptyList(),
  val isHistoryOpen: Boolean = false,
)

class CalculatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  private val binaryOperators = setOf('+', '−', '×', '÷', '^')
  private val functionTokens = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")

  fun onDigit(digit: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val next = when {
        base.isEmpty() -> digit
        else -> {
          val lastSegment = currentNumberSegment(base)
          if (lastSegment == "0" && digit == "0") {
            base // avoid 00
          } else if (lastSegment == "0" && digit != "0") {
            base.dropLast(1) + digit // replace leading 0 with digit
          } else {
            val lastChar = base.last()
            if (lastChar == ')' || lastChar == 'π' || lastChar == 'e' || lastChar == '%' || lastChar == '!') {
              "$base×$digit"
            } else {
              base + digit
            }
          }
        }
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val segment = currentNumberSegment(base)
      if (segment.contains('.')) return@update state

      val next = when {
        base.isEmpty() -> "0."
        base.last().isDigit() -> "$base."
        base.last() == ')' || base.last() == 'π' || base.last() == 'e' || base.last() == '%' || base.last() == '!' ->
          "$base×0."
        else -> "${base}0."
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onOperator(op: String) {
    _uiState.update { state ->
      val expr = state.expression
      val opChar = op.first()
      if (expr.isEmpty()) {
        // Allow unary minus at start
        return@update if (opChar == '−') {
          recalculateState(state, "−", justEvaluated = false)
        } else {
          state
        }
      }

      val last = expr.last()
      val next = when {
        last == '(' || last == '^' -> {
          if (opChar == '−') expr + op else expr
        }
        last in binaryOperators -> {
          // Allow unary minus after ×, ÷, or ^? No, replace binary operator cleanly unless changing to unary minus after × or ÷
          if (opChar == '−' && (last == '×' || last == '÷')) {
            expr + op
          } else if (expr.length >= 2 && expr[expr.length - 1] == '−' && expr[expr.length - 2] in binaryOperators) {
            // Replace both unary minus and preceding operator
            expr.dropLast(2) + op
          } else if (expr == "−") {
            if (opChar == '−') expr else ""
          } else {
            expr.dropLast(1) + op
          }
        }
        last == '.' -> expr.dropLast(1) + op
        else -> expr + op
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onParenthesis() {
    _uiState.update { state ->
      val expr = if (state.justEvaluated) "" else state.expression
      val openCount = expr.count { it == '(' } - expr.count { it == ')' }
      val last = expr.lastOrNull()
      val canClose = openCount > 0 && last != null &&
        (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!')

      val next = when {
        canClose -> "$expr)"
        last == null || last == '(' || last in binaryOperators -> "$expr("
        else -> "$expr×("
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      val expr = state.expression
      val last = expr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!') {
        recalculateState(state, "$expr%", justEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onFunction(funcPrefix: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val last = base.lastOrNull()
      val next = when {
        last == null || last == '(' || last in binaryOperators -> "$base$funcPrefix"
        else -> "$base×$funcPrefix"
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onConstant(symbol: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated) "" else state.expression
      val last = base.lastOrNull()
      val next = when {
        last == null || last == '(' || last in binaryOperators -> "$base$symbol"
        else -> "$base×$symbol"
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onSquare() {
    _uiState.update { state ->
      val expr = state.expression
      val last = expr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!') {
        recalculateState(state, "$expr^2", justEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onFactorial() {
    _uiState.update { state ->
      val expr = state.expression
      val last = expr.lastOrNull() ?: return@update state
      if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
        recalculateState(state, "$expr!", justEvaluated = false)
      } else {
        state
      }
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) return@update state.copy(errorType = null, justEvaluated = false)
      val matchedFunc = functionTokens.firstOrNull { expr.endsWith(it) }
      val next = if (matchedFunc != null) {
        expr.dropLast(matchedFunc.length)
      } else {
        expr.dropLast(1)
      }
      recalculateState(state, next, justEvaluated = false)
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "",
        displayExpression = "",
        previewResult = "",
        errorType = null,
        justEvaluated = false,
      )
    }
  }

  fun onEquals() {
    _uiState.update { state ->
      val expr = state.expression
      if (expr.isEmpty()) return@update state

      when (val result = CalculatorEngine.evaluate(expr, state.angleMode)) {
        is EvalResult.Success -> {
          val formattedDisplayResult = CalculatorEngine.formatDisplayNumber(result.formatted)
          val displayExpr = CalculatorEngine.formatExpressionForDisplay(expr)
          val shouldAddHistory = expr != result.formatted &&
            (state.history.firstOrNull()?.let {
              it.expression != expr || it.result != result.formatted
            } ?: true)

          val updatedHistory = if (shouldAddHistory) {
            listOf(
              HistoryEntry(
                expression = expr,
                displayExpression = displayExpr,
                result = result.formatted,
                displayResult = formattedDisplayResult,
              )
            ) + state.history.take(49)
          } else {
            state.history
          }

          state.copy(
            expression = result.formatted,
            displayExpression = formattedDisplayResult,
            previewResult = "",
            errorType = null,
            justEvaluated = true,
            history = updatedHistory,
          )
        }
        is EvalResult.Error -> {
          state.copy(errorType = result.type, justEvaluated = false)
        }
        EvalResult.Empty -> state
      }
    }
  }

  fun onToggleScientific() {
    _uiState.update { it.copy(isScientificExpanded = !it.isScientificExpanded) }
  }

  fun onToggleAngleMode() {
    _uiState.update { state ->
      val newMode = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
      recalculateState(
        state.copy(angleMode = newMode),
        state.expression,
        justEvaluated = state.justEvaluated,
      )
    }
  }

  fun onToggleTheme(currentlyDark: Boolean) {
    _uiState.update { it.copy(isDarkOverride = !currentlyDark) }
  }

  fun onOpenHistory() {
    _uiState.update { it.copy(isHistoryOpen = true) }
  }

  fun onCloseHistory() {
    _uiState.update { it.copy(isHistoryOpen = false) }
  }

  fun onClearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  fun onSelectHistoryItem(entry: HistoryEntry) {
    _uiState.update { state ->
      val nextExpr = entry.expression
      recalculateState(
        state.copy(isHistoryOpen = false),
        nextExpr,
        justEvaluated = false,
      )
    }
  }

  private fun recalculateState(
    state: CalculatorUiState,
    newExpression: String,
    justEvaluated: Boolean,
  ): CalculatorUiState {
    val displayExpr = CalculatorEngine.formatExpressionForDisplay(newExpression)
    val preview = if (newExpression.isEmpty() || justEvaluated) {
      ""
    } else {
      val trimmed = trimTrailingIncompleteOperators(newExpression)
      if (trimmed.isEmpty() || trimmed == newExpression && isPlainNumber(trimmed)) {
        ""
      } else {
        when (val res = CalculatorEngine.evaluate(trimmed, state.angleMode)) {
          is EvalResult.Success -> {
            val formatted = CalculatorEngine.formatDisplayNumber(res.formatted)
            if (formatted == displayExpr) "" else formatted
          }
          else -> ""
        }
      }
    }
    return state.copy(
      expression = newExpression,
      displayExpression = displayExpr,
      previewResult = preview,
      errorType = null,
      justEvaluated = justEvaluated,
    )
  }

  private fun trimTrailingIncompleteOperators(expr: String): String {
    var current = expr
    while (current.isNotEmpty() && (current.last() in binaryOperators || current.last() == '(' || current.last() == '.')) {
      val matchedFunc = functionTokens.firstOrNull { current.endsWith(it) }
      current = if (matchedFunc != null) {
        current.dropLast(matchedFunc.length)
      } else {
        current.dropLast(1)
      }
    }
    return current
  }

  private fun isPlainNumber(expr: String): Boolean {
    return expr.all { it.isDigit() || it == '.' || it == '−' || it == '-' }
  }

  private fun currentNumberSegment(expr: String): String {
    if (expr.isEmpty()) return ""
    var idx = expr.length - 1
    while (idx >= 0 && (expr[idx].isDigit() || expr[idx] == '.')) {
      idx--
    }
    return expr.substring(idx + 1)
  }
}
