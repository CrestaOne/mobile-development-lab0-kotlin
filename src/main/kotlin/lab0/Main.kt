package lab0

import java.util.Locale
import kotlin.math.sqrt
import kotlin.system.exitProcess

/*
 * Лабораторная работа 0. Основы Kotlin.
 *
 * Автор: Вовк Глеб Алексеевич.
 * Требование курса по Android: минимальная версия Android 8.0 (API 26).
 * Проект является консольным JVM-приложением на Kotlin и не использует
 * платформенные API Android; код совместим с Android 8.0+ при переносе
 * в Android-модуль с minSdk = 26.
 */

const val MIN_ANDROID_API = 26

// ---------------------------------------------------------------------------
// Вспомогательные функции ввода и вывода
// ---------------------------------------------------------------------------

private fun readInt(prompt: String): Int {
    while (true) {
        print(prompt)
        val raw = readln().trim()
        raw.toIntOrNull()?.let { return it }
        println("Ошибка: нужно ввести целое число. Повторите ввод.")
    }
}

private fun readPositiveInt(prompt: String): Int {
    while (true) {
        val value = readInt(prompt)
        if (value > 0) return value
        println("Ошибка: число должно быть целым положительным. Повторите ввод.")
    }
}

private fun readDouble(prompt: String): Double {
    while (true) {
        print(prompt)
        val raw = readln().trim().replace(',', '.')
        raw.toDoubleOrNull()?.let { return it }
        println("Ошибка: нужно ввести число. Повторите ввод.")
    }
}

private fun formatDecimal(value: Double, digits: Int = 2): String =
    String.format(Locale.ROOT, "%.${digits}f", value)

// ---------------------------------------------------------------------------
// Задание 1. Сумма первой и последней цифры числа
// ---------------------------------------------------------------------------

fun firstLastDigitSum(number: Int): Int {
    require(number > 0) { "Число должно быть целым положительным." }
    var firstDigit = number
    while (firstDigit >= 10) {
        firstDigit /= 10
    }
    val lastDigit = number % 10
    return firstDigit + lastDigit
}

fun firstLastDigitSumByChars(number: Int): Int {
    require(number > 0) { "Число должно быть целым положительным." }
    val text = number.toString()
    return text.first().digitToInt() + text.last().digitToInt()
}

fun runTask01() {
    println("Задание 1. Сумма первой и последней цифры числа")
    val number = readPositiveInt("Введите целое положительное число: ")
    println("Способ 1 (toInt, % и /): ${firstLastDigitSum(number)}")
    println("Способ 2 (first и last): ${firstLastDigitSumByChars(number)}")
}

// ---------------------------------------------------------------------------
// Задание 2. Статистика последовательности до нуля
// ---------------------------------------------------------------------------

data class SequenceStatistics(
    val count: Int,
    val sum: Double,
    val average: Double
)

fun calculateSequenceStatistics(values: List<Double>): SequenceStatistics {
    val count = values.size
    val sum = values.sum()
    val average = if (count == 0) 0.0 else sum / count
    return SequenceStatistics(count, sum, average)
}

fun runTask02() {
    println("Задание 2. Количество, сумма и среднее арифметическое чисел")
    println("Вводите числа по одному. Ноль завершает ввод и не учитывается.")
    val numbers = mutableListOf<Double>()
    while (true) {
        val value = readDouble("Число: ")
        if (value == 0.0) break
        numbers.add(value)
    }
    val stats = calculateSequenceStatistics(numbers)
    println("Количество введённых чисел: ${stats.count}")
    println("Общая сумма: ${formatDecimal(stats.sum)}")
    if (stats.count == 0) {
        println("Среднее арифметическое: не определено (числа не введены)")
    } else {
        println("Среднее арифметическое: ${formatDecimal(stats.average)}")
    }
}

// ---------------------------------------------------------------------------
// Задание 3. Игра «Угадай число»
// ---------------------------------------------------------------------------

val GUESS_RANGE = 0..10

enum class GuessResult {
    TOO_HIGH,
    TOO_LOW,
    CORRECT
}

fun compareGuess(secret: Int, candidate: Int): GuessResult = when {
    candidate > secret -> GuessResult.TOO_HIGH
    candidate < secret -> GuessResult.TOO_LOW
    else -> GuessResult.CORRECT
}

fun runTask03() {
    println("Задание 3. Игра «Угадай число»")
    println("Программа загадала число от ${GUESS_RANGE.first} до ${GUESS_RANGE.last}.")
    val secret = GUESS_RANGE.random()
    var attempts = 0
    while (true) {
        val candidate = readInt("Введите вариант: ")
        attempts++
        when (compareGuess(secret, candidate)) {
            GuessResult.TOO_HIGH -> println("Много")
            GuessResult.TOO_LOW -> println("Мало")
            GuessResult.CORRECT -> {
                println("Угадал")
                println("Попыток: $attempts")
                break
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Задание 4. Первые n простых чисел
// ---------------------------------------------------------------------------

fun isPrime(number: Int): Boolean {
    if (number < 2) return false
    if (number % 2 == 0) return number == 2
    var divisor = 3
    while (divisor.toLong() * divisor <= number.toLong()) {
        if (number % divisor == 0) return false
        divisor += 2
    }
    return true
}

fun firstNPrimes(n: Int): List<Int> {
    require(n >= 1) { "Количество простых чисел должно быть не меньше 1." }
    val result = ArrayList<Int>(n)
    var candidate = 2
    while (result.size < n) {
        if (isPrime(candidate)) result.add(candidate)
        candidate++
    }
    return result
}

private fun ordinalLabel(number: Int): String {
    val suffix = when {
        number % 100 in 11..14 -> "ое"
        number % 10 == 3 -> "е"
        else -> "ое"
    }
    return "$number-$suffix"
}

fun runTask04() {
    println("Задание 4. Первые n простых чисел")
    val n = readPositiveInt("Введите количество простых чисел n (n >= 1): ")
    firstNPrimes(n).forEachIndexed { index, prime ->
        println("${ordinalLabel(index + 1)} число: $prime")
    }
}

// ---------------------------------------------------------------------------
// Задание 5. Элементы массива, большие обоих соседей
// ---------------------------------------------------------------------------

fun peaksWithFor(values: IntArray): List<Int> {
    val result = ArrayList<Int>()
    for (i in 1 until values.lastIndex) {
        if (values[i] > values[i - 1] && values[i] > values[i + 1]) {
            result.add(values[i])
        }
    }
    return result
}

fun peaksWithWhile(values: IntArray): List<Int> {
    val result = ArrayList<Int>()
    var i = 1
    while (i < values.lastIndex) {
        if (values[i] > values[i - 1] && values[i] > values[i + 1]) {
            result.add(values[i])
        }
        i++
    }
    return result
}

fun peaksWithForEach(values: IntArray): List<Int> {
    val result = ArrayList<Int>()
    values.forEachIndexed { index, value ->
        if (index > 0 && index < values.lastIndex &&
            value > values[index - 1] && value > values[index + 1]
        ) {
            result.add(value)
        }
    }
    return result
}

fun runTask05() {
    println("Задание 5. Элементы массива, которые больше соседних")
    val values = intArrayOf(1, 3, 2, 5, 4, 9, 1, 7)
    println("Исходный массив: ${values.contentToString()}")
    println("Цикл for: ${peaksWithFor(values)}")
    println("Цикл while: ${peaksWithWhile(values)}")
    println("Оператор forEach: ${peaksWithForEach(values)}")
    println("Крайние элементы массива не выводятся.")
}

// ---------------------------------------------------------------------------
// Задание 6. Произведение, минимум и максимум массива
// ---------------------------------------------------------------------------

data class ArrayAggregates(
    val product: Long,
    val min: Int,
    val max: Int
)

fun aggregatesWithFor(values: IntArray): ArrayAggregates {
    require(values.isNotEmpty()) { "Массив не должен быть пустым." }
    var product = 1L
    var min = values[0]
    var max = values[0]
    for (value in values) {
        product *= value
        if (value < min) min = value
        if (value > max) max = value
    }
    return ArrayAggregates(product, min, max)
}

fun aggregatesWithWhile(values: IntArray): ArrayAggregates {
    require(values.isNotEmpty()) { "Массив не должен быть пустым." }
    var product = 1L
    var min = values[0]
    var max = values[0]
    var i = 0
    while (i < values.size) {
        val value = values[i]
        product *= value
        if (value < min) min = value
        if (value > max) max = value
        i++
    }
    return ArrayAggregates(product, min, max)
}

fun aggregatesWithForEach(values: IntArray): ArrayAggregates {
    require(values.isNotEmpty()) { "Массив не должен быть пустым." }
    var product = 1L
    var min = values[0]
    var max = values[0]
    values.forEach { value ->
        product *= value
        if (value < min) min = value
        if (value > max) max = value
    }
    return ArrayAggregates(product, min, max)
}

fun productWithReduce(values: IntArray): Long {
    require(values.isNotEmpty()) { "Массив не должен быть пустым." }
    return values.map { it.toLong() }.reduce { accumulator, value -> accumulator * value }
}

fun minWithMin(values: IntArray): Int = values.min()

fun maxWithMax(values: IntArray): Int = values.max()

fun runTask06() {
    println("Задание 6. Произведение, минимум и максимум элементов массива")
    val values = intArrayOf(2, 3, 4, 5)
    println("Исходный массив: ${values.contentToString()}")
    println("for: ${aggregatesWithFor(values)}")
    println("while: ${aggregatesWithWhile(values)}")
    println("forEach: ${aggregatesWithForEach(values)}")
    println("reduce(): произведение = ${productWithReduce(values)}")
    println("min() = ${minWithMin(values)}, max() = ${maxWithMax(values)}")
}

// ---------------------------------------------------------------------------
// Задание 7. Квадратное уравнение
// ---------------------------------------------------------------------------

fun sqr(n: Double): Double = n * n

fun discriminant(a: Double, b: Double, c: Double): Double = sqr(b) - 4 * a * c

fun rootsNumber(a: Double, b: Double, c: Double): Int {
    require(a != 0.0) { "Коэффициент a не должен быть равен нулю." }
    val d = discriminant(a, b, c)
    return when {
        d > 0.0 -> 2
        d == 0.0 -> 1
        else -> 0
    }
}

fun quadraticRoot(a: Double, b: Double, c: Double): List<Double> {
    require(a != 0.0) { "Коэффициент a не должен быть равен нулю." }
    val d = discriminant(a, b, c)
    return when (rootsNumber(a, b, c)) {
        0 -> {
            println("Действительных корней нет.")
            emptyList()
        }
        1 -> {
            val root = -b / (2 * a)
            println("Один корень: x = ${formatDecimal(root, 4)}")
            listOf(root)
        }
        else -> {
            val squareRoot = sqrt(d)
            val first = (-b - squareRoot) / (2 * a)
            val second = (-b + squareRoot) / (2 * a)
            println("Корни: x1 = ${formatDecimal(first, 4)}, x2 = ${formatDecimal(second, 4)}")
            listOf(first, second)
        }
    }
}

fun runTask07() {
    println("Задание 7. Решение квадратного уравнения ax^2 + bx + c = 0")
    val a = readDouble("Введите a: ")
    if (a == 0.0) {
        println("Ошибка: для квадратного уравнения коэффициент a не должен быть равен нулю.")
        return
    }
    val b = readDouble("Введите b: ")
    val c = readDouble("Введите c: ")
    println("Дискриминант: ${formatDecimal(discriminant(a, b, c), 4)}")
    println("Количество корней: ${rootsNumber(a, b, c)}")
    quadraticRoot(a, b, c)
}

// ---------------------------------------------------------------------------
// Задание 8. Класс для операций над одномерным массивом
// ---------------------------------------------------------------------------

class NumericArray(private val elements: IntArray) {
    fun sumPositive(): Long = elements.filter { it > 0 }.sumOf { it.toLong() }

    fun product(): Long = elements.fold(1L) { accumulator, value -> accumulator * value }

    fun average(): Double {
        require(elements.isNotEmpty()) { "Массив не должен быть пустым." }
        return elements.average()
    }
}

fun runTask08() {
    println("Задание 8. Класс с массивом чисел")
    val numbers = NumericArray(intArrayOf(-2, 4, 3, 7, -1))
    println("Массив: [-2, 4, 3, 7, -1]")
    println("Сумма положительных элементов: ${numbers.sumPositive()}")
    println("Произведение элементов: ${numbers.product()}")
    println("Среднее арифметическое: ${formatDecimal(numbers.average())}")
}

// ---------------------------------------------------------------------------
// Задание 9. Класс Vector
// ---------------------------------------------------------------------------

class Vector(val x: Double, val y: Double, val z: Double) {
    fun length(): Double = sqrt(sqr(x) + sqr(y) + sqr(z))

    infix fun scalarProduct(other: Vector): Double =
        x * other.x + y * other.y + z * other.z

    operator fun times(other: Vector): Double = scalarProduct(other)

    override fun toString(): String = "Vector($x, $y, $z)"
}

fun scalarProduct(first: Vector, second: Vector): Double = first.scalarProduct(second)

fun runTask09() {
    println("Задание 9. Класс Vector в трёхмерном пространстве")
    val first = Vector(1.0, 2.0, 3.0)
    val second = Vector(3.0, 2.0, 1.0)
    println("Вектор 1: $first")
    println("Вектор 2: $second")
    println("Длина первого вектора: ${formatDecimal(first.length(), 4)}")
    println("Инфиксная запись: ${first scalarProduct second}")
    println("Оператор *: ${first * second}")
    println("Внешняя функция: ${scalarProduct(first, second)}")
}

// ---------------------------------------------------------------------------
// Задание 10. Наследование: Vehicle и транспортные средства
// ---------------------------------------------------------------------------

open class Vehicle(
    open val name: String = "Транспортное средство",
    open val speed: Int = 0
) {
    open fun start() {
        println("$name начало движение со скоростью $speed км/ч")
    }

    open fun stop() {
        println("$name остановилось")
    }
}

class Boat : Vehicle() {
    override val name: String = "Лодка"
    override val speed: Int = 60

    override fun start() {
        println("$name начала движение со скоростью $speed км/ч")
    }

    override fun stop() {
        println("$name остановилась")
    }
}

class Airplane : Vehicle() {
    override val name: String = "Самолёт"
    override val speed: Int = 900

    override fun start() {
        println("$name начал движение со скоростью $speed км/ч")
    }

    override fun stop() {
        println("$name остановился")
    }
}

class Tank : Vehicle() {
    override val name: String = "Танк"
    override val speed: Int = 70

    override fun start() {
        println("$name начал движение со скоростью $speed км/ч")
    }

    override fun stop() {
        println("$name остановился")
    }
}

fun runTask10() {
    println("Задание 10. Суперкласс Vehicle и три наследника")
    val vehicles: List<Vehicle> = listOf(Boat(), Airplane(), Tank())
    for (vehicle in vehicles) {
        vehicle.start()
        vehicle.stop()
    }
}

// ---------------------------------------------------------------------------
// Меню и точка входа
// ---------------------------------------------------------------------------

private fun printMenu() {
    println("============================================================")
    println(" Лабораторная работа 0. Основы Kotlin")
    println(" Android: минимум 8.0 (API $MIN_ANDROID_API)")
    println("============================================================")
    println(" 1  - сумма первой и последней цифры числа")
    println(" 2  - количество, сумма и среднее до ввода нуля")
    println(" 3  - игра «Угадай число»")
    println(" 4  - первые n простых чисел")
    println(" 5  - элементы массива больше соседних")
    println(" 6  - произведение, min и max массива")
    println(" 7  - квадратное уравнение")
    println(" 8  - класс для операций над массивом")
    println(" 9  - класс Vector")
    println(" 10 - класс Vehicle и наследники")
    println(" 0  - выход")
    println("------------------------------------------------------------")
}

fun main(args: Array<String>) {
    if (args.firstOrNull() == "--check") {
        val ok = runSelfChecks()
        if (!ok) exitProcess(1)
        return
    }

    while (true) {
        printMenu()
        print("Выберите номер задания: ")
        when (readlnOrNull()?.trim()) {
            "1" -> runTask01()
            "2" -> runTask02()
            "3" -> runTask03()
            "4" -> runTask04()
            "5" -> runTask05()
            "6" -> runTask06()
            "7" -> runTask07()
            "8" -> runTask08()
            "9" -> runTask09()
            "10" -> runTask10()
            "0" -> {
                println("Работа завершена.")
                return
            }
            null -> {
                println()
                println("Ввод завершён.")
                return
            }
            else -> println("Нет такого пункта меню. Введите число от 0 до 10.")
        }
        println()
    }
}
