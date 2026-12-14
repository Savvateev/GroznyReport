package com.example.timonin

import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

const val HISTORY_FILE_NAME = "timonin-history.csv"
/** Имя файла отчёта для Yougile: Report_ГГГГ-ММ-ДД.docx (дата отправки). */
fun reportFileName(): String =
    "Report_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE) + ".docx"

data class MonthRecord(
    val month: YearMonth,
    val houses: Int,
    val accrued: BigDecimal,
    val paid: BigDecimal
)

val RU_MONTHS = listOf(
    "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
    "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
)

val REPORT_HEADERS = listOf("Месяц", "Домов", "Начислено, ₽", "Оплачено, ₽", "Оплата, %")

/** Итоги за январь–октябрь 2026, зафиксированные в коде. */
val HISTORY_SEED: List<MonthRecord> = listOf(
    MonthRecord(YearMonth.of(2026, 1), 4, BigDecimal("60263.87"), BigDecimal("20188.62")),
    MonthRecord(YearMonth.of(2026, 2), 4, BigDecimal("60260.00"), BigDecimal("28462.04")),
    MonthRecord(YearMonth.of(2026, 3), 4, BigDecimal("60260.00"), BigDecimal("22634.85")),
    MonthRecord(YearMonth.of(2026, 4), 5, BigDecimal("79925.00"), BigDecimal("43931.53")),
    MonthRecord(YearMonth.of(2026, 5), 5, BigDecimal("79925.00"), BigDecimal("39862.00")),
    MonthRecord(YearMonth.of(2026, 6), 5, BigDecimal("79736.50"), BigDecimal("52587.62")),
    MonthRecord(YearMonth.of(2026, 7), 5, BigDecimal("79730.00"), BigDecimal("80690.86")),
    MonthRecord(YearMonth.of(2026, 8), 5, BigDecimal("79730.00"), BigDecimal("59270.21")),
    MonthRecord(YearMonth.of(2026, 9), 5, BigDecimal("79730.00"), BigDecimal("68275.98")),
    MonthRecord(YearMonth.of(2026, 10), 6, BigDecimal("94220.00"), BigDecimal("74853.32"))
)

/** Константы, затем месяцы из CSV поверх них. */
fun loadHistory(file: File): MutableMap<YearMonth, MonthRecord> {
    val map = linkedMapOf<YearMonth, MonthRecord>()
    HISTORY_SEED.forEach { map[it.month] = it }
    if (file.exists()) {
        file.readLines().drop(1).filter { it.isNotBlank() }.forEach { line ->
            val p = line.split(",")
            val rec = MonthRecord(
                YearMonth.parse(p[0].trim()),
                p[1].trim().toInt(),
                BigDecimal(p[2].trim()),
                BigDecimal(p[3].trim())
            )
            map[rec.month] = rec
        }
    }
    return map
}

fun saveHistory(file: File, records: Collection<MonthRecord>) {
    file.writeText(buildString {
        appendLine("month,houses,accrued,paid")
        records.sortedBy { it.month }.forEach {
            appendLine("${it.month},${it.houses},${it.accrued.money2()},${it.paid.money2()}")
        }
    })
}

fun BigDecimal.money2(): String = setScale(2, RoundingMode.HALF_UP).toPlainString()

fun BigDecimal.percentOf(of: BigDecimal): String =
    if (of.signum() == 0) "0.00"
    else multiply(BigDecimal(100)).divide(of, 2, RoundingMode.HALF_UP).toPlainString()

/** Строки таблицы без заголовка: месяцы по порядку и последняя строка «Итого». */
fun monthlyTable(records: Collection<MonthRecord>): List<List<String>> {
    val sorted = records.sortedBy { it.month }
    val rows = sorted.map { r ->
        listOf(
            "${RU_MONTHS[r.month.monthValue - 1]} ${r.month.year}",
            r.houses.toString(),
            r.accrued.money2(),
            r.paid.money2(),
            r.paid.percentOf(r.accrued)
        )
    }
    val sumAccrued = sorted.fold(BigDecimal.ZERO) { a, r -> a + r.accrued }
    val sumPaid = sorted.fold(BigDecimal.ZERO) { a, r -> a + r.paid }
    return rows + listOf(
        listOf("Итого", "", sumAccrued.money2(), sumPaid.money2(), sumPaid.percentOf(sumAccrued))
    )
}
