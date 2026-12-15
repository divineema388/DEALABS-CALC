package com.example.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

  @Test
  fun `operator precedence and parentheses`() {
    val res = CalculatorEngine.evaluate("2+3×4−(6÷2)")
    assertTrue(res is EvalResult.Success)
    assertEquals("11", (res as EvalResult.Success).formatted)
  }

  @Test
  fun `implicit multiplication works with parentheses and constants`() {
    val res = CalculatorEngine.evaluate("2(3+4)")
    assertTrue(res is EvalResult.Success)
    assertEquals("14", (res as EvalResult.Success).formatted)
  }

  @Test
  fun `percent and factorial evaluate accurately`() {
    val pct = CalculatorEngine.evaluate("200×15%")
    assertEquals("30", (pct as EvalResult.Success).formatted)

    val fact = CalculatorEngine.evaluate("5!")
    assertEquals("120", (fact as EvalResult.Success).formatted)
  }

  @Test
  fun `trig respects degree and radian modes`() {
    val degSin = CalculatorEngine.evaluate("sin(30)", AngleMode.DEG)
    assertEquals("0.5", (degSin as EvalResult.Success).formatted)

    val degCos = CalculatorEngine.evaluate("cos(90)", AngleMode.DEG)
    assertEquals("0", (degCos as EvalResult.Success).formatted)

    val radCos = CalculatorEngine.evaluate("cos(π)", AngleMode.RAD)
    assertEquals("-1", (radCos as EvalResult.Success).formatted)
  }

  @Test
  fun `divide by zero and domain errors are reported cleanly`() {
    val divZero = CalculatorEngine.evaluate("10÷0")
    assertEquals(EvalResult.Error(CalcErrorType.DIVIDE_BY_ZERO), divZero)

    val sqrtNeg = CalculatorEngine.evaluate("√(-4)")
    assertEquals(EvalResult.Error(CalcErrorType.DOMAIN), sqrtNeg)
  }

  @Test
  fun `view model handles editing equals and history`() {
    val vm = CalculatorViewModel()
    vm.onDigit("1")
    vm.onDigit("2")
    vm.onOperator("+")
    vm.onDigit("8")
    assertEquals("20", vm.uiState.value.previewResult)

    vm.onEquals()
    assertEquals("20", vm.uiState.value.expression)
    assertEquals(1, vm.uiState.value.history.size)

    // Chaining operator after equals continues from result
    vm.onOperator("×")
    vm.onDigit("3")
    vm.onEquals()
    assertEquals("60", vm.uiState.value.expression)
    assertEquals(2, vm.uiState.value.history.size)
  }
}
