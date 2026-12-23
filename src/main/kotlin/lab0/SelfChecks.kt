package lab0

import kotlin.math.abs

private var passedChecks = 0
private var failedChecks = 0

private fun check(name: String, block: () -> Unit) {
    try {
        block()
        passedChecks++
    } catch (error: Throwable) {
        failedChecks++
        println("ОШИБКА: $name -> ${error.message}")
    }
}

private fun assertEqual(expected: Any?, actual: Any?, message: String = "") {
    if (expected != actual) {
        throw AssertionError("${message}Ожидалось: $expected; получено: $actual")
    }
}

private fun assertDouble(expected: Double, actual: Double, message: String = "") {
    if (abs(expected - actual) > 1e-9) {
        throw AssertionError("${message}Ожидалось: $expected; получено: $actual")
    }
}

private fun assertThrows(block: () -> Unit) {
    var thrown = false
    try {
        block()
    } catch (_: IllegalArgumentException) {
        thrown = true
    }
    if (!thrown) throw AssertionError("Ожидалось исключение IllegalArgumentException")
}

fun runSelfChecks(): Boolean {
    passedChecks = 0
    failedChecks = 0

    // Задание 1.
    check("1: 12345 -> 6") { assertEqual(6, firstLastDigitSum(12345)) }
    check("1: 7 -> 14") { assertEqual(14, firstLastDigitSum(7)) }
    check("1: строковый способ") { assertEqual(6, firstLastDigitSumByChars(12345)) }
    check("1: неположительное число") { assertThrows { firstLastDigitSum(0) } }

    // Задание 2.
    check("2: статистика 1, 2, 3") {
        val stats = calculateSequenceStatistics(listOf(1.0, 2.0, 3.0))
        assertEqual(3, stats.count)
        assertDouble(6.0, stats.sum)
        assertDouble(2.0, stats.average)
    }
    check("2: пустая последовательность") {
        val stats = calculateSequenceStatistics(emptyList())
        assertEqual(0, stats.count)
        assertDouble(0.0, stats.sum)
        assertDouble(0.0, stats.average)
    }
    check("2: дробные и отрицательные") {
        val stats = calculateSequenceStatistics(listOf(-2.0, 2.5, 1.5))
        assertDouble(2.0, stats.sum)
        assertDouble(2.0 / 3.0, stats.average)
    }

    // Задание 3.
    check("3: много") { assertEqual(GuessResult.TOO_HIGH, compareGuess(5, 8)) }
    check("3: мало") { assertEqual(GuessResult.TOO_LOW, compareGuess(5, 2)) }
    check("3: угадал") { assertEqual(GuessResult.CORRECT, compareGuess(5, 5)) }
    check("3: границы диапазона") {
        assertEqual(0, GUESS_RANGE.first)
        assertEqual(10, GUESS_RANGE.last)
    }

    // Задание 4.
    check("4: простые числа") {
        assertEqual(false, isPrime(1))
        assertEqual(true, isPrime(2))
        assertEqual(true, isPrime(29))
        assertEqual(false, isPrime(30))
    }
    check("4: первые 10 простых") {
        assertEqual(listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29), firstNPrimes(10))
    }
    check("4: одно число") { assertEqual(listOf(2), firstNPrimes(1)) }
    check("4: n >= 1") { assertThrows { firstNPrimes(0) } }

    // Задание 5.
    val peaksSample = intArrayOf(1, 3, 2, 5, 4, 9, 1, 7)
    check("5: for") { assertEqual(listOf(3, 5, 9), peaksWithFor(peaksSample)) }
    check("5: while") { assertEqual(listOf(3, 5, 9), peaksWithWhile(peaksSample)) }
    check("5: forEach") { assertEqual(listOf(3, 5, 9), peaksWithForEach(peaksSample)) }
    check("5: короткий массив") {
        assertEqual(emptyList<Int>(), peaksWithFor(intArrayOf(1, 2)))
        assertEqual(emptyList<Int>(), peaksWithWhile(intArrayOf(1, 2)))
        assertEqual(emptyList<Int>(), peaksWithForEach(intArrayOf(1, 2)))
    }

    // Задание 6.
    val arraySample = intArrayOf(2, 3, 4, 5)
    check("6: агрегаты for") {
        assertEqual(ArrayAggregates(120L, 2, 5), aggregatesWithFor(arraySample))
    }
    check("6: агрегаты while") {
        assertEqual(ArrayAggregates(120L, 2, 5), aggregatesWithWhile(arraySample))
    }
    check("6: агрегаты forEach") {
        assertEqual(ArrayAggregates(120L, 2, 5), aggregatesWithForEach(arraySample))
    }
    check("6: reduce") { assertEqual(120L, productWithReduce(arraySample)) }
    check("6: min/max и отрицательные") {
        val values = intArrayOf(2, -3, 4)
        assertEqual(-3, minWithMin(values))
        assertEqual(4, maxWithMax(values))
        assertEqual(-24L, productWithReduce(values))
        assertEqual(ArrayAggregates(-24L, -3, 4), aggregatesWithFor(values))
    }

    // Задание 7.
    check("7: sqr") { assertDouble(25.0, sqr(5.0)) }
    check("7: дискриминант") { assertDouble(1.0, discriminant(1.0, -3.0, 2.0)) }
    check("7: количество корней") {
        assertEqual(2, rootsNumber(1.0, -3.0, 2.0))
        assertEqual(1, rootsNumber(1.0, -2.0, 1.0))
        assertEqual(0, rootsNumber(1.0, 0.0, 1.0))
    }
    check("7: корни x^2 - 3x + 2") {
        val roots = quadraticRoot(1.0, -3.0, 2.0).sorted()
        assertEqual(2, roots.size)
        assertDouble(1.0, roots[0])
        assertDouble(2.0, roots[1])
    }
    check("7: a != 0") { assertThrows { rootsNumber(0.0, 1.0, 1.0) } }

    // Задание 8.
    val numericArray = NumericArray(intArrayOf(-2, 4, 3, 7, -1))
    check("8: сумма положительных") { assertEqual(14L, numericArray.sumPositive()) }
    check("8: произведение") { assertEqual(168L, numericArray.product()) }
    check("8: среднее") { assertDouble(2.2, numericArray.average()) }

    // Задание 9.
    val firstVector = Vector(1.0, 2.0, 3.0)
    val secondVector = Vector(3.0, 2.0, 1.0)
    check("9: длина") { assertDouble(3.0, Vector(1.0, 2.0, 2.0).length()) }
    check("9: инфиксный метод") { assertDouble(10.0, firstVector scalarProduct secondVector) }
    check("9: оператор *") { assertDouble(10.0, firstVector * secondVector) }
    check("9: внешняя функция") {
        assertDouble(10.0, scalarProduct(firstVector, secondVector))
    }

    // Задание 10.
    check("10: значения по умолчанию") {
        val vehicle = Vehicle()
        assertEqual("Транспортное средство", vehicle.name)
        assertEqual(0, vehicle.speed)
    }
    check("10: лодка") {
        val boat = Boat()
        assertEqual("Лодка", boat.name)
        assertEqual(60, boat.speed)
    }
    check("10: самолёт") {
        val airplane = Airplane()
        assertEqual("Самолёт", airplane.name)
        assertEqual(900, airplane.speed)
    }
    check("10: танк") {
        val tank = Tank()
        assertEqual("Танк", tank.name)
        assertEqual(70, tank.speed)
    }

    println("Самопроверка: пройдено $passedChecks, ошибок $failedChecks.")
    return failedChecks == 0
}
