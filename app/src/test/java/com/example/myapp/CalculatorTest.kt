package com.example.myapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {

    private val calculator = Calculator()

    @Test
    fun `sumar dos numeros positivos devuelve resultado correcto`() {
        assertEquals(5, calculator.sumar(2, 3))
    }

    @Test
    fun `sumar numero positivo y negativo devuelve resultado correcto`() {
        assertEquals(-1, calculator.sumar(2, -3))
    }

    @Test
    fun `restar dos numeros devuelve resultado correcto`() {
        assertEquals(2, calculator.restar(5, 3))
    }

    @Test
    fun `restar numeros iguales devuelve cero`() {
        assertEquals(0, calculator.restar(5, 5))
    }

    @Test
    fun `multiplicar dos numeros positivos devuelve resultado correcto`() {
        assertEquals(15, calculator.multiplicar(3, 5))
    }

    @Test
    fun `multiplicar por cero devuelve cero`() {
        assertEquals(0, calculator.multiplicar(10, 0))
    }

    @Test
    fun `dividir dos numeros devuelve resultado correcto`() {
        assertEquals(2, calculator.dividir(10, 5))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `dividir entre cero lanza excepcion`() {
        calculator.dividir(10, 0)
    }

    @Test
    fun `esPar con numero par devuelve true`() {
        assertTrue(calculator.esPar(4))
    }

    @Test
    fun `esPar con numero impar devuelve false`() {
        assertFalse(calculator.esPar(7))
    }

    @Test
    fun `esPar con cero devuelve true`() {
        assertTrue(calculator.esPar(0))
    }
}
