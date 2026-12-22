package com.examont.core.content

import com.examont.core.model.Task
import com.examont.core.model.TaskCollection

private fun numberTextTask(id: String, topic: String, text: String, correct: String, wrongs: List<String>, hint: String, explanation: String): Task =
    choiceTask(
        id = id,
        exam = "ЕГЭ",
        subject = "Информатика",
        topic = topic,
        text = text,
        correct = correct,
        wrongs = distinctWrongs(correct, wrongs),
        hint = hint,
        explanation = explanation
    )

/** Информатика · ЕГЭ · Сборник 1: Системы счисления и логика (64 задания). */
internal fun buildInformaticsCollection1(): TaskCollection {
    val tasks = mutableListOf<Task>()

    for (t in 0..7) {
        for (j in 0..7) {
            val k = t * 8 + j
            val id = "inf1-${(k + 1).toString().padStart(3, '0')}"
            val task = when (t) {
                0 -> {
                    val bin = listOf("101101", "110010", "100111", "111010", "1010110", "1101011", "10011010", "11100101")[j]
                    val correct = bin.toInt(2)
                    val chunks = bin.reversed().mapIndexedNotNull { idx, ch -> if (ch == '1') "2^$idx" else null }.reversed()
                    numberTextTask(
                        id = id,
                        topic = "Двоичная система",
                        text = "Переведите двоичное число ${bin}₂ в десятичную систему счисления.",
                        correct = correct.toString(),
                        wrongs = listOf(correct + 1, correct - 1, correct + 2).map { it.toString() },
                        hint = "Пронумеруйте разряды справа налево, начиная с нуля, и сложите степени двойки, соответствующие единичным битам.",
                        explanation = "${bin}₂ = ${chunks.joinToString(" + ")} = $correct."
                    )
                }
                1 -> {
                    val n = listOf(45, 78, 100, 123, 157, 200, 213, 250)[j]
                    val correct = Integer.toBinaryString(n)
                    numberTextTask(
                        id = id,
                        topic = "Перевод в двоичную",
                        text = "Переведите десятичное число $n в двоичную систему счисления.",
                        correct = correct,
                        wrongs = listOf(n + 1, n - 2, n xor 4, n + 8).map { Integer.toBinaryString(it) },
                        hint = "Последовательно делите число на 2, записывая остатки, а затем запишите остатки в обратном порядке.",
                        explanation = "$n₁₀ = $correct₂."
                    )
                }
                2 -> {
                    val hex = listOf("1A", "2F", "3C", "4D", "5E", "6B", "7A", "8F")[j]
                    val correct = hex.toInt(16)
                    numberTextTask(
                        id = id,
                        topic = "Шестнадцатеричная система",
                        text = "Переведите шестнадцатеричное число ${hex}₁₆ в десятичную систему счисления.",
                        correct = correct.toString(),
                        wrongs = listOf(correct + 10, correct - 6, correct + 1, correct + 16).map { it.toString() },
                        hint = "Цифры A–F обозначают числа 10–15. Умножьте старшую цифру на 16 и прибавьте младшую.",
                        explanation = "${hex}₁₆ = ${hex[0].toString().toInt(16)}·16 + ${hex[1].toString().toInt(16)} = $correct."
                    )
                }
                3 -> {
                    val n = listOf(45, 78, 100, 123, 157, 200, 213, 250)[j]
                    val correct = Integer.bitCount(n)
                    val bin = Integer.toBinaryString(n)
                    numberTextTask(
                        id = id,
                        topic = "Двоичная запись",
                        text = "Сколько единиц в двоичной записи числа $n?",
                        correct = correct.toString(),
                        wrongs = listOf(correct + 1, correct - 1, correct + 2, correct - 2).map { it.toString() },
                        hint = "Переведите число в двоичную систему и посчитайте количество единичных разрядов.",
                        explanation = "$n₁₀ = ${bin}₂ — в записи $correct единиц."
                    )
                }
                4 -> {
                    val n = listOf(50, 100, 200, 300, 500, 700, 900, 1000)[j]
                    var power = 0
                    while ((1 shl power) <= n) power++
                    val lower = 1 shl (power - 1)
                    val upper = 1 shl power
                    numberTextTask(
                        id = id,
                        topic = "Степени двойки",
                        text = "Найдите наименьшее целое k, для которого выполняется неравенство 2^k > $n.",
                        correct = power.toString(),
                        wrongs = listOf(power - 1, power + 1, power + 2, power - 2).map { it.toString() },
                        hint = "Перебирайте степени двойки: 2^5 = 32, 2^6 = 64, 2^7 = 128, 2^8 = 256, 2^9 = 512, 2^10 = 1024. Найдите первую степень, которая больше $n.",
                        explanation = "2^${power - 1} = $lower ≤ $n, а 2^$power = $upper > $n, поэтому k = $power."
                    )
                }
                5 -> {
                    data class LogicCase(val expr: String, val fn: (Boolean, Boolean, Boolean) -> Boolean)
                    val cases = listOf(
                        LogicCase("A ∧ B ∧ C") { a, b, c -> a && b && c },
                        LogicCase("A ∨ B ∨ C") { a, b, c -> a || b || c },
                        LogicCase("A ∧ (B ∨ C)") { a, b, c -> a && (b || c) },
                        LogicCase("(A ∨ B) ∧ C") { a, b, c -> (a || b) && c },
                        LogicCase("(A → B) ∧ C") { a, b, c -> (!a || b) && c },
                        LogicCase("(A ∧ B) ∨ ¬C") { a, b, c -> (a && b) || !c },
                        LogicCase("A ⊕ B") { a, b, _ -> a != b },
                        LogicCase("¬(A ∧ B ∧ C)") { a, b, c -> !(a && b && c) }
                    )
                    val lc = cases[j]
                    var count = 0
                    for (a in listOf(false, true)) for (b in listOf(false, true)) for (c in listOf(false, true)) {
                        if (lc.fn(a, b, c)) count++
                    }
                    numberTextTask(
                        id = id,
                        topic = "Алгебра логики",
                        text = "Сколько существует различных наборов значений логических переменных A, B и C, при которых выражение ${lc.expr} истинно?",
                        correct = count.toString(),
                        wrongs = listOf(8 - count, count - 1, count + 1, count + 2).map { it.toString() },
                        hint = "Постройте таблицу истинности для трёх переменных (8 строк) или переберите наборы. Импликация A → B ложна только при A = 1, B = 0; «⊕» — исключающее ИЛИ.",
                        explanation = "В таблице истинности для A, B, C (8 наборов) выражение ${lc.expr} истинно ровно на $count наборах."
                    )
                }
                6 -> {
                    val a = 13 + j
                    val bits = 1 shl a
                    val correct = 1 shl (a - 3)
                    numberTextTask(
                        id = id,
                        topic = "Единицы информации",
                        text = "Информационное сообщение имеет объём 2^$a бит. Сколько байтов оно занимает?",
                        correct = correct.toString(),
                        wrongs = listOf(1 shl a, 1 shl (a - 2), 1 shl (a - 4), 1 shl (a - 1)).map { it.toString() },
                        hint = "В одном байте 8 бит, то есть 2^3 бит. Разделите объём в битах на 8, вычитая 3 из показателя степени двойки.",
                        explanation = "1 байт = 8 бит = 2^3 бит. Поэтому 2^$a бит = 2^$a / 2^3 = 2^${a - 3} = $correct байт."
                    )
                }
                else -> {
                    val oct = listOf("17", "26", "35", "44", "53", "62", "71", "106")[j]
                    val correct = oct.toInt(8)
                    val expansion = oct.mapIndexed { idx, ch -> "$ch·8^${oct.length - 1 - idx}" }.joinToString(" + ")
                    numberTextTask(
                        id = id,
                        topic = "Восьмеричная система",
                        text = "Переведите восьмеричное число ${oct}₈ в десятичную систему счисления.",
                        correct = correct.toString(),
                        wrongs = listOf(correct + 8, correct - 7, correct + 1, correct + 10).map { it.toString() },
                        hint = "Каждая цифра восьмеричного числа — это степень восьмёрки: старший разряд умножьте на 8, младший прибавьте.",
                        explanation = "${oct}₈ = $expansion = $correct."
                    )
                }
            }
            tasks += task
        }
    }

    return buildCollection(
        id = "inf-collection-1",
        exam = "ЕГЭ",
        subject = "Информатика",
        title = "Системы счисления и логика",
        description = "Сборник 1 · 64 задания: двоичная, восьмеричная и шестнадцатеричная системы, таблицы истинности.",
        icon = "💻",
        tasks = tasks
    )
}
