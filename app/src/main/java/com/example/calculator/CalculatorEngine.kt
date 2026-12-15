package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode {
  DEG,
  RAD,
}

enum class CalcErrorType {
  DIVIDE_BY_ZERO,
  DOMAIN,
  OVERFLOW,
  INVALID,
}

sealed interface EvalResult {
  data object Empty : EvalResult
  data class Success(val value: Double, val formatted: String) : EvalResult
  data class Error(val type: CalcErrorType) : EvalResult
}

/**
 * Pure Kotlin recursive-descent mathematical expression parser and evaluator.
 * Supports standard arithmetic (+, -, *, /, ^, %), parentheses, implicit multiplication,
 * factorials (!), constants (pi, e), and scientific functions (sin, cos, tan, ln, log, sqrt).
 */
object CalculatorEngine {

  private val sciFormat = DecimalFormat("0.########E0", DecimalFormatSymbols(Locale.US))
  private const val EPSILON = 1e-12

  fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): EvalResult {
    val trimmed = expression.trim()
    if (trimmed.isEmpty()) return EvalResult.Empty

    return try {
      val tokens = tokenize(trimmed)
      if (tokens.isEmpty()) return EvalResult.Empty
      val balanced = autoCloseParentheses(tokens)
      val parser = Parser(balanced, angleMode)
      val value = parser.parseExpression()
      if (!parser.isAtEnd()) {
        return EvalResult.Error(CalcErrorType.INVALID)
      }
      if (value.isNaN()) return EvalResult.Error(CalcErrorType.DOMAIN)
      if (value.isInfinite()) return EvalResult.Error(CalcErrorType.OVERFLOW)
      val cleaned = if (abs(value) < EPSILON) 0.0 else value
      EvalResult.Success(cleaned, formatNumber(cleaned))
    } catch (_: DivideByZeroException) {
      EvalResult.Error(CalcErrorType.DIVIDE_BY_ZERO)
    } catch (_: DomainException) {
      EvalResult.Error(CalcErrorType.DOMAIN)
    } catch (_: OverflowException) {
      EvalResult.Error(CalcErrorType.OVERFLOW)
    } catch (_: ParseException) {
      EvalResult.Error(CalcErrorType.INVALID)
    }
  }

  /**
   * Formats raw numeric substrings inside an expression with grouping commas for display.
   */
  fun formatExpressionForDisplay(expression: String): String {
    if (expression.isEmpty()) return ""
    val sb = StringBuilder(expression.length + 8)
    var i = 0
    while (i < expression.length) {
      val ch = expression[i]
      if (ch.isDigit() || ch == '.') {
        val start = i
        while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) {
          i++
        }
        val numPart = expression.substring(start, i)
        sb.append(formatRawNumberWithCommas(numPart))
      } else {
        sb.append(ch)
        i++
      }
    }
    return sb.toString()
  }

  fun formatDisplayNumber(rawNumber: String): String {
    if (rawNumber.isEmpty()) return ""
    val negative = rawNumber.startsWith("-") || rawNumber.startsWith("−")
    val unsigned = if (negative) rawNumber.drop(1) else rawNumber
    if (unsigned.contains("E", ignoreCase = true)) return rawNumber
    val formattedUnsigned = formatRawNumberWithCommas(unsigned)
    return if (negative) "−$formattedUnsigned" else formattedUnsigned
  }

  private fun formatRawNumberWithCommas(numStr: String): String {
    val dotIndex = numStr.indexOf('.')
    val intPart = if (dotIndex >= 0) numStr.substring(0, dotIndex) else numStr
    val fracPart = if (dotIndex >= 0) numStr.substring(dotIndex) else ""
    if (intPart.length <= 3) return numStr

    val grouped = StringBuilder()
    var count = 0
    for (idx in intPart.length - 1 downTo 0) {
      grouped.append(intPart[idx])
      count++
      if (count % 3 == 0 && idx > 0) {
        grouped.append(',')
      }
    }
    return grouped.reverse().toString() + fracPart
  }

  fun formatNumber(value: Double): String {
    if (value == 0.0) return "0"
    val absVal = abs(value)
    if (absVal >= 1e12 || (absVal > 0.0 && absVal < 1e-9)) {
      return sciFormat.format(value)
    }
    return try {
      val bd = BigDecimal(value, MathContext(12)).stripTrailingZeros()
      val plain = bd.toPlainString()
      if (plain.length > 16) sciFormat.format(value) else plain
    } catch (_: NumberFormatException) {
      sciFormat.format(value)
    }
  }

  private sealed interface Token {
    data class Number(val value: Double) : Token
    data class Op(val symbol: Char) : Token
    data class Func(val name: String) : Token
    data object LParen : Token
    data object RParen : Token
    data object Percent : Token
    data object Factorial : Token
  }

  private fun tokenize(input: String): List<Token> {
    val raw = mutableListOf<Token>()
    var i = 0
    val len = input.length

    while (i < len) {
      val c = input[i]
      when {
        c.isWhitespace() || c == ',' -> i++
        c.isDigit() || c == '.' -> {
          val start = i
          var dotCount = 0
          while (i < len && (input[i].isDigit() || input[i] == '.')) {
            if (input[i] == '.') {
              dotCount++
              if (dotCount > 1) throw ParseException()
            }
            i++
          }
          // Handle scientific notation like 1.5E10 or 1.5E-3
          if (i < len && (input[i] == 'E' || input[i] == 'e') &&
            (i + 1 < len && (input[i + 1].isDigit() || input[i + 1] == '+' || input[i + 1] == '-'))
          ) {
            i++ // consume E
            if (i < len && (input[i] == '+' || input[i] == '-')) i++
            if (i >= len || !input[i].isDigit()) throw ParseException()
            while (i < len && input[i].isDigit()) i++
          }
          val numStr = input.substring(start, i)
          val parsed = if (numStr == ".") throw ParseException() else numStr.toDoubleOrNull()
            ?: throw ParseException()
          raw.add(Token.Number(parsed))
        }
        c == 'π' -> {
          raw.add(Token.Number(PI))
          i++
        }
        c == 'e' -> {
          raw.add(Token.Number(E))
          i++
        }
        c == '√' -> {
          raw.add(Token.Func("sqrt"))
          i++
        }
        c.isLetter() -> {
          val start = i
          while (i < len && input[i].isLetter()) i++
          val word = input.substring(start, i).lowercase(Locale.US)
          when (word) {
            "sin", "cos", "tan", "ln", "log", "sqrt" -> raw.add(Token.Func(word))
            "pi" -> raw.add(Token.Number(PI))
            else -> throw ParseException()
          }
        }
        c == '(' -> {
          raw.add(Token.LParen)
          i++
        }
        c == ')' -> {
          raw.add(Token.RParen)
          i++
        }
        c == '%' -> {
          raw.add(Token.Percent)
          i++
        }
        c == '!' -> {
          raw.add(Token.Factorial)
          i++
        }
        c == '+' -> {
          raw.add(Token.Op('+'))
          i++
        }
        c == '-' || c == '−' -> {
          raw.add(Token.Op('-'))
          i++
        }
        c == '*' || c == '×' -> {
          raw.add(Token.Op('*'))
          i++
        }
        c == '/' || c == '÷' -> {
          raw.add(Token.Op('/'))
          i++
        }
        c == '^' -> {
          raw.add(Token.Op('^'))
          i++
        }
        else -> throw ParseException()
      }
    }

    // Insert implicit multiplication tokens where appropriate
    val result = mutableListOf<Token>()
    for (idx in raw.indices) {
      val current = raw[idx]
      if (idx > 0) {
        val prev = raw[idx - 1]
        val prevEndsValue = prev is Token.Number ||
          prev is Token.RParen ||
          prev is Token.Percent ||
          prev is Token.Factorial
        val currStartsValue = current is Token.Number ||
          current is Token.LParen ||
          current is Token.Func
        if (prevEndsValue && currStartsValue) {
          result.add(Token.Op('*'))
        }
      }
      result.add(current)
    }
    return result
  }

  private fun autoCloseParentheses(tokens: List<Token>): List<Token> {
    var openCount = 0
    for (token in tokens) {
      when (token) {
        Token.LParen -> openCount++
        Token.RParen -> if (openCount > 0) openCount--
        else -> Unit
      }
    }
    if (openCount <= 0) return tokens
    return tokens + List(openCount) { Token.RParen }
  }

  private class Parser(
    private val tokens: List<Token>,
    private val angleMode: AngleMode,
  ) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= tokens.size
    private fun peek(): Token? = tokens.getOrNull(pos)
    private fun advance(): Token = tokens[pos++]

    fun parseExpression(): Double {
      var value = parseTerm()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
          advance()
          val right = parseTerm()
          value = if (next.symbol == '+') value + right else value - right
        } else {
          break
        }
      }
      return value
    }

    private fun parseTerm(): Double {
      var value = parsePower()
      while (true) {
        val next = peek()
        if (next is Token.Op && (next.symbol == '*' || next.symbol == '/')) {
          advance()
          val right = parsePower()
          if (next.symbol == '/') {
            if (right == 0.0) throw DivideByZeroException()
            value /= right
          } else {
            value *= right
          }
        } else {
          break
        }
      }
      return value
    }

    private fun parsePower(): Double {
      val base = parseUnary()
      val next = peek()
      if (next is Token.Op && next.symbol == '^') {
        advance()
        val exponent = parsePower() // right-associative
        val res = base.pow(exponent)
        if (res.isNaN()) throw DomainException()
        if (res.isInfinite()) throw OverflowException()
        return res
      }
      return base
    }

    private fun parseUnary(): Double {
      val next = peek()
      if (next is Token.Op && (next.symbol == '+' || next.symbol == '-')) {
        advance()
        val operand = parseUnary()
        return if (next.symbol == '-') -operand else operand
      }
      return parsePostfix()
    }

    private fun parsePostfix(): Double {
      var value = parsePrimary()
      while (true) {
        when (peek()) {
          Token.Percent -> {
            advance()
            value *= 0.01
          }
          Token.Factorial -> {
            advance()
            value = factorial(value)
          }
          else -> break
        }
      }
      return value
    }

    private fun parsePrimary(): Double {
      val token = peek() ?: throw ParseException()
      return when (token) {
        is Token.Number -> {
          advance()
          token.value
        }
        Token.LParen -> {
          advance()
          val inner = parseExpression()
          if (peek() != Token.RParen) throw ParseException()
          advance()
          inner
        }
        is Token.Func -> {
          advance()
          val arg = if (peek() == Token.LParen) {
            advance()
            val inner = parseExpression()
            if (peek() != Token.RParen) throw ParseException()
            advance()
            inner
          } else {
            parseUnary()
          }
          applyFunction(token.name, arg)
        }
        else -> throw ParseException()
      }
    }

    private fun applyFunction(name: String, arg: Double): Double {
      return when (name) {
        "sin" -> {
          val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
          val s = sin(rad)
          if (abs(s) < EPSILON) 0.0 else s
        }
        "cos" -> {
          val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
          val c = cos(rad)
          if (abs(c) < EPSILON) 0.0 else c
        }
        "tan" -> {
          val rad = if (angleMode == AngleMode.DEG) Math.toRadians(arg) else arg
          if (abs(cos(rad)) < EPSILON) throw DomainException()
          val t = tan(rad)
          if (abs(t) < EPSILON) 0.0 else t
        }
        "ln" -> {
          if (arg <= 0.0) throw DomainException()
          ln(arg)
        }
        "log" -> {
          if (arg <= 0.0) throw DomainException()
          log10(arg)
        }
        "sqrt" -> {
          if (arg < 0.0) throw DomainException()
          sqrt(arg)
        }
        else -> throw ParseException()
      }
    }

    private fun factorial(n: Double): Double {
      if (n < 0.0 || n != kotlin.math.floor(n)) throw DomainException()
      if (n > 170.0) throw OverflowException()
      var result = 1.0
      var k = 2
      val target = n.toInt()
      while (k <= target) {
        result *= k
        k++
      }
      return result
    }
  }

  private class ParseException : Exception()
  private class DivideByZeroException : Exception()
  private class DomainException : Exception()
  private class OverflowException : Exception()
}
