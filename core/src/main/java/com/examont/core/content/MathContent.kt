package com.examont.core.content

import com.examont.core.model.Task
import com.examont.core.model.TaskCollection
import com.examont.core.model.Variant
import java.time.LocalDate

private fun intPow(base: Int, exp: Int): Int {
    var result = 1
    repeat(exp) { result *= base }
    return result
}

private fun textNumericTask(
    id: String,
    topic: String,
    text: String,
    correct: String,
    wrongCandidates: List<String>,
    hint: String,
    explanation: String
): Task = choiceTask(
    id = id,
    exam = "ЕГЭ",
    subject = "Математика",
    topic = topic,
    text = text,
    correct = correct,
    wrongs = distinctWrongs(correct, wrongCandidates),
    hint = hint,
    explanation = explanation
)

/** Математика · ЕГЭ · Сборник 1: Производная и анализ функций (65 заданий). */
internal fun buildMathCollection1(): TaskCollection {
    val tasks = mutableListOf<Task>()

    // Первое задание — демонстрационный пример из открытого банка ФИПИ.
    tasks += Task(
        id = "task-math-001",
        exam = "ЕГЭ",
        subject = "Математика",
        year = 2025,
        topic = "Производная функции",
        text = "Найдите производную функции f(x) = x^3 + 2x в точке x = 2.",
        variants = listOf(
            Variant(id = "v1", text = "14"),
            Variant(id = "v2", text = "10"),
            Variant(id = "v3", text = "8"),
            Variant(id = "v4", text = "16")
        ),
        correctVariantId = "v1",
        staticHint = "Производная x^n равна n·x^(n−1). Производная 2x равна 2. Подставьте x = 2.",
        explanation = "Производная x^3 равна 3x^2, производная 2x равна 2. При x = 2 получаем 3·4 + 2 = 14.",
        source = "Открытый банк заданий ФИПИ (демонстрационный пример)",
        license = "ФИПИ — открытый доступ для образовательных целей",
        createdAt = LocalDate.of(2025, 1, 15),
        updatedAt = LocalDate.of(2025, 1, 15)
    )

    for (t in 0..7) {
        for (j in 0..7) {
            val k = t * 8 + j
            val id = "math1-${(k + 2).toString().padStart(3, '0')}"
            val task = when (t) {
                0 -> {
                    val n = listOf(2, 3, 4)[j % 3]
                    val coeff = 2 + (j % 5)
                    val x0 = 2 + (j % 4)
                    val deriv = n * intPow(x0, n - 1)
                    val correct = deriv + coeff
                    textNumericTask(
                        id = id,
                        topic = "Производная степенной функции",
                        text = "Найдите значение производной функции f(x) = x^$n + ${coeff}x в точке x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            deriv.toString(), (correct + 1).toString(), (correct - 1).toString(), (correct + coeff).toString()
                        ),
                        hint = "Производная суммы равна сумме производных: (x^$n)' = $n·x^${n - 1}, а (${coeff}x)' = $coeff. Подставьте x = $x0 в f'(x).",
                        explanation = "f'(x) = $n·x^${n - 1} + $coeff. При x = $x0: $n·$x0^${n - 1} + $coeff = $deriv + $coeff = $correct."
                    )
                }
                1 -> {
                    val a = 2 + (j % 3)
                    val b = 1 + (j % 5)
                    val c = 3 + j
                    val x0 = 2 + (j % 3)
                    val correct = 2 * a * x0 + b
                    textNumericTask(
                        id = id,
                        topic = "Производная квадратичной функции",
                        text = "Найдите значение производной функции f(x) = ${a}x^2 + ${b}x + $c в точке x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            (a * x0 + b).toString(),
                            (2 * a * x0).toString(),
                            (a * x0 * x0 + b * x0 + c).toString(),
                            (correct + 2).toString()
                        ),
                        hint = "Продифференцируйте каждое слагаемое: (${a}x^2)' = ${2 * a}x, (${b}x)' = $b, производная константы равна нулю. Затем подставьте x = $x0.",
                        explanation = "f'(x) = ${2 * a}x + $b. При x = $x0: ${2 * a}·$x0 + $b = ${2 * a * x0} + $b = $correct."
                    )
                }
                2 -> {
                    val a = 1 + (j % 4)
                    val b = 2 + 2 * (j % 3)
                    val c = 2 + j
                    val x0 = 1 + (j % 4)
                    val correct = 2 * a * x0 + b
                    textNumericTask(
                        id = id,
                        topic = "Касательная к графику",
                        text = "Найдите угловой коэффициент касательной к графику функции y = ${a}x^2 + ${b}x + $c в точке с абсциссой x0 = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            (a * x0 + b).toString(),
                            (2 * a * x0).toString(),
                            (a * x0 * x0 + b * x0 + c).toString(),
                            (correct + a).toString()
                        ),
                        hint = "Угловой коэффициент касательной равен значению производной в точке касания: k = f'(x0). Найдите f'(x) и подставьте x0 = $x0.",
                        explanation = "k = f'(x0). f'(x) = ${2 * a}x + $b. При x0 = $x0: k = ${2 * a}·$x0 + $b = $correct."
                    )
                }
                3 -> {
                    val a = 1 + (j % 5)
                    val x0 = 1 + (j % 4)
                    val sum = x0 + a
                    val correct = 2 * sum
                    textNumericTask(
                        id = id,
                        topic = "Производная сложной функции",
                        text = "Найдите значение производной функции f(x) = (x + $a)^2 в точке x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            sum.toString(),
                            (2 * x0 + a).toString(),
                            (sum * sum).toString(),
                            (2 * a).toString()
                        ),
                        hint = "Производная сложной функции: ((x + a)^2)' = 2(x + a)·(x + a)' = 2(x + a). Подставьте x = $x0.",
                        explanation = "f'(x) = 2(x + $a). При x = $x0: 2·($x0 + $a) = 2·$sum = $correct."
                    )
                }
                4 -> {
                    val a = 2 + j
                    val x0 = 2 + (j % 4)
                    val sq = x0 * x0
                    val correct = 3 * sq - a
                    textNumericTask(
                        id = id,
                        topic = "Производная в точке",
                        text = "Найдите значение производной функции f(x) = x^3 − ${a}x в точке x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            (3 * sq + a).toString(),
                            (sq - a).toString(),
                            (3 * x0 - a).toString(),
                            (correct + 2).toString()
                        ),
                        hint = "Производная x^3 равна 3x^2, производная ${a}x равна $a. Подставьте x = $x0 в выражение 3x^2 − $a.",
                        explanation = "f'(x) = 3x^2 − $a. При x = $x0: 3·$x0^2 − $a = ${3 * sq} − $a = $correct."
                    )
                }
                5 -> {
                    val a = 1 + (j % 3)
                    val b = 1 + (j % 4)
                    val x0 = 1 + (j % 4)
                    val sq = x0 * x0
                    val correct = 3 * a * sq + 2 * b * x0
                    textNumericTask(
                        id = id,
                        topic = "Производная многочлена",
                        text = "Найдите значение производной функции f(x) = ${a}x^3 + ${b}x^2 в точке x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            (a * sq + b * x0).toString(),
                            (3 * a * sq + b * x0).toString(),
                            (3 * a * x0 + 2 * b * x0).toString(),
                            (correct - 2 * b * x0).toString()
                        ),
                        hint = "Используйте правило (x^n)' = n·x^(n−1): f'(x) = ${3 * a}x^2 + ${2 * b}x. Подставьте x = $x0.",
                        explanation = "f'(x) = ${3 * a}x^2 + ${2 * b}x. При x = $x0: ${3 * a}·$sq + ${2 * b}·$x0 = ${3 * a * sq} + ${2 * b * x0} = $correct."
                    )
                }
                6 -> {
                    val a = 4 + 2 * j
                    val xRoot = a / 2
                    val b = 3 + j
                    textNumericTask(
                        id = id,
                        topic = "Критические точки",
                        text = "При каком значении x производная функции f(x) = x^2 − ${a}x + $b равна нулю?",
                        correct = xRoot.toString(),
                        wrongCandidates = listOf(a.toString(), (xRoot + 1).toString(), (xRoot - 1).toString(), (a / 4).toString()),
                        hint = "Найдите производную: f'(x) = 2x − $a. Приравняйте её к нулю и решите линейное уравнение.",
                        explanation = "f'(x) = 2x − $a. Уравнение 2x − $a = 0 даёт x = ${a}/2 = $xRoot."
                    )
                }
                else -> {
                    val a = 2 + j
                    val x0 = 2 + (j % 4)
                    val sq = x0 * x0
                    val correct = 3 * sq + a
                    textNumericTask(
                        id = id,
                        topic = "Скорость изменения функции",
                        text = "Найдите скорость изменения функции f(x) = x^3 + ${a}x при x = $x0.",
                        correct = correct.toString(),
                        wrongCandidates = listOf(
                            (3 * sq).toString(),
                            (sq + a).toString(),
                            (3 * x0 + a).toString(),
                            (correct + a).toString()
                        ),
                        hint = "Скорость изменения функции — это её производная. Найдите f'(x), продифференцировав x^3 и ${a}x, и подставьте x = $x0.",
                        explanation = "f'(x) = 3x^2 + $a. При x = $x0: 3·$sq + $a = ${3 * sq} + $a = $correct."
                    )
                }
            }
            tasks += task
        }
    }

    return buildCollection(
        id = "math-collection-1",
        exam = "ЕГЭ",
        subject = "Математика",
        title = "Производная и анализ функций",
        description = "Сборник 1 · 65 заданий: производная степени, многочлены, касательная, критические точки.",
        icon = "📐",
        tasks = tasks
    )
}

/** Математика · ЕГЭ · Сборник 2: Уравнения и вероятность (64 задания). */
internal fun buildMathCollection2(): TaskCollection {
    val tasks = mutableListOf<Task>()

    for (t in 0..7) {
        for (j in 0..7) {
            val k = t * 8 + j
            val id = "math2-${(k + 1).toString().padStart(3, '0')}"
            val task = when (t) {
                0 -> {
                    val x0 = 3 + j
                    val a = 2 + (j % 4)
                    val b = 5 + 2 * j
                    val c = a * x0 + b
                    textNumericTask(
                        id = id,
                        topic = "Линейные уравнения",
                        text = "Найдите корень уравнения: ${a}x + $b = $c.",
                        correct = x0.toString(),
                        wrongCandidates = listOf((x0 + 1).toString(), (x0 - 1).toString(), (x0 + 2).toString()),
                        hint = "Перенесите свободный член в правую часть с противоположным знаком и разделите обе части уравнения на коэффициент при x.",
                        explanation = "${a}x = $c − $b = ${c - b}; x = ${c - b}/$a = $x0."
                    )
                }
                1 -> {
                    val root = 4 + j
                    val n = root * root
                    textNumericTask(
                        id = id,
                        topic = "Квадратные корни",
                        text = "Решите уравнение x^2 = $n. Если корней несколько, в ответ запишите положительный.",
                        correct = root.toString(),
                        wrongCandidates = listOf((root + 1).toString(), (root - 1).toString(), n.toString(), (2 * root).toString()),
                        hint = "Извлеките квадратный корень из обеих частей уравнения. Не забудьте, что корней два: положительный и отрицательный.",
                        explanation = "x = ±√$n = ±$root. Положительный корень — $root."
                    )
                }
                2 -> {
                    val r1 = 2 + j
                    val r2 = 5 + 2 * j
                    val sum = r1 + r2
                    val product = r1 * r2
                    textNumericTask(
                        id = id,
                        topic = "Теорема Виета",
                        text = "Найдите больший корень уравнения x^2 − ${sum}x + $product = 0.",
                        correct = r2.toString(),
                        wrongCandidates = listOf(r1.toString(), sum.toString(), (r2 - r1).toString(), product.toString()),
                        hint = "По теореме Виета сумма корней равна $sum, а произведение — $product. Подберите два числа, которые в сумме дают $sum, а в произведении — $product.",
                        explanation = "Корни уравнения: $r1 и $r2 (по теореме Виета: $r1 + $r2 = $sum, $r1 · $r2 = $product). Больший корень — $r2."
                    )
                }
                3 -> {
                    val a = 3 + j
                    textNumericTask(
                        id = id,
                        topic = "Разность квадратов",
                        text = "Найдите положительный корень уравнения x^2 − ${a * a} = 0.",
                        correct = a.toString(),
                        wrongCandidates = listOf((a + 1).toString(), (a - 1).toString(), (2 * a).toString(), (a * a).toString()),
                        hint = "Разложите левую часть по формуле разности квадратов: x^2 − ${a * a} = (x − $a)(x + $a).",
                        explanation = "x^2 = ${a * a}, откуда x = ±$a. Положительный корень — $a."
                    )
                }
                4 -> {
                    val pairs = listOf(20 to 3, 25 to 8, 40 to 7, 50 to 13, 20 to 9, 25 to 9, 40 to 13, 50 to 17)
                    val (n, m) = pairs[j]
                    val correct = fraction(m, n)
                    choiceTask(
                        id = id,
                        exam = "ЕГЭ",
                        subject = "Математика",
                        topic = "Классическая вероятность",
                        text = "В коробке $n шаров, из них $m красных. Найдите вероятность того, что случайно выбранный шар окажется красным.",
                        correct = correct,
                        wrongs = distinctWrongs(
                            correct,
                            listOf(fraction(n - m, n), fraction(m, n - m), fraction(m + 1, n), fraction(m, n + 1))
                        ),
                        hint = "Вероятность равна отношению числа благоприятных исходов (красных шаров) к числу всех исходов (всех шаров). Полученную дробь сократите.",
                        explanation = "Благоприятных исходов — $m, всего исходов — $n. P = $m/$n = $correct."
                    )
                }
                5 -> {
                    data class DiceCase(val condition: String, val correct: String, val wrongs: List<String>)
                    val cases = listOf(
                        DiceCase("выпадет число больше 1", "5/6", listOf("1/6", "1/2", "2/3")),
                        DiceCase("выпадет число больше 2", "2/3", listOf("1/3", "1/2", "5/6")),
                        DiceCase("выпадет число больше 3", "1/2", listOf("1/3", "2/3", "1/6")),
                        DiceCase("выпадет число больше 4", "1/3", listOf("1/2", "2/3", "1/6")),
                        DiceCase("выпадет число больше 5", "1/6", listOf("1/3", "1/2", "5/6")),
                        DiceCase("выпадет число, кратное 2", "1/2", listOf("1/3", "2/3", "1/6")),
                        DiceCase("выпадет число меньше 3", "1/3", listOf("1/2", "2/3", "1/6")),
                        DiceCase("выпадет число меньше 4", "1/2", listOf("1/3", "2/3", "1/6"))
                    )
                    val c = cases[j]
                    val fav = c.correct.substringBefore('/').toInt() * 6 / c.correct.substringAfter('/').toInt()
                    choiceTask(
                        id = id,
                        exam = "ЕГЭ",
                        subject = "Математика",
                        topic = "Вероятность и кубик",
                        text = "Найдите вероятность того, что при броске игрального кубика ${c.condition}.",
                        correct = c.correct,
                        wrongs = c.wrongs,
                        hint = "У игрального кубика 6 равновозможных исходов. Посчитайте, сколько из них подходят под условие, и сократите дробь.",
                        explanation = "Подходящих исходов $fav из 6, поэтому вероятность равна ${c.correct}."
                    )
                }
                6 -> {
                    val p100 = 5 + 3 * j
                    val correct100 = 100 - p100
                    val correct = hundredths(correct100)
                    choiceTask(
                        id = id,
                        exam = "ЕГЭ",
                        subject = "Математика",
                        topic = "Противоположные события",
                        text = "Вероятность того, что новая шариковая ручка пишет плохо (или не пишет), равна ${hundredths(p100)}. Покупатель выбирает одну такую ручку. Найдите вероятность того, что эта ручка пишет хорошо.",
                        correct = correct,
                        wrongs = distinctWrongs(
                            correct,
                            listOf(hundredths(p100), hundredths(correct100 - 10), hundredths(correct100 + 3))
                        ),
                        hint = "События «ручка пишет плохо» и «ручка пишет хорошо» противоположны. Сумма их вероятностей равна 1.",
                        explanation = "P(пишет хорошо) = 1 − ${hundredths(p100)} = $correct."
                    )
                }
                else -> {
                    val x0 = 4 + j
                    val b = 3 + (j % 3)
                    val a = 2 + (j % 3)
                    val c = a * (x0 + b)
                    textNumericTask(
                        id = id,
                        topic = "Уравнения со скобками",
                        text = "Решите уравнение: $a(x + $b) = $c.",
                        correct = x0.toString(),
                        wrongCandidates = listOf((x0 + 1).toString(), (x0 - 1).toString(), (x0 + b).toString(), b.toString()),
                        hint = "Разделите обе части уравнения на $a, а затем перенесите $b в правую часть с противоположным знаком.",
                        explanation = "x + $b = ${c / a}; x = ${c / a} − $b = $x0."
                    )
                }
            }
            tasks += task
        }
    }

    return buildCollection(
        id = "math-collection-2",
        exam = "ЕГЭ",
        subject = "Математика",
        title = "Уравнения и вероятность",
        description = "Сборник 2 · 64 задания: линейные и квадратные уравнения, теорема Виета, вероятность.",
        icon = "🎲",
        tasks = tasks
    )
}
