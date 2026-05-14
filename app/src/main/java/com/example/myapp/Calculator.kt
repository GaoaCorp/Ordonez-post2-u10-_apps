package com.example.myapp

/**
 * Clase Calculator de ejemplo para demostrar pruebas unitarias
 * y generar cobertura de codigo para el quality gate de JaCoCo.
 */
class Calculator {

    fun sumar(a: Int, b: Int): Int {
        return a + b
    }

    fun restar(a: Int, b: Int): Int {
        return a - b
    }

    fun multiplicar(a: Int, b: Int): Int {
        return a * b
    }

    fun dividir(a: Int, b: Int): Int {
        if (b == 0) {
            throw IllegalArgumentException("No se puede dividir entre cero")
        }
        return a / b
    }

    fun esPar(numero: Int): Boolean {
        return numero % 2 == 0
    }
}
