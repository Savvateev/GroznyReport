import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

const val HISTORY_FILE_NAME = "timonin-history.csv"

fun defaultHistoryFile(): File = File(System.getProperty("user.home"), HISTORY_FILE_NAME)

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

/** Итоги за январь–октябрь 2026 из timonin-history.csv, зафиксированные в коде. */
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

/** Сначала константы, затем месяцы из CSV (добавленные кнопкой) поверх них. */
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

/** Ищет в шапке файла «с 01.11.2026 по 30.11.2026» и возвращает 2026-11. */
fun periodFromFile(file: File): YearMonth? {
    val formatter = DataFormatter()
    val regex = Regex("с \\d{2}\\.(\\d{2})\\.(\\d{4})")
    WorkbookFactory.create(file).use { wb ->
        for (row in wb.getSheetAt(0).take(10)) {
            for (cell in row) {
                val text = formatter.formatCellValue(cell)
                regex.find(text)?.let { m ->
                    return YearMonth.of(m.groupValues[2].toInt(), m.groupValues[1].toInt())
                }
            }
        }
    }
    return null
}

/** Итоги месяца из файла ведомости. */
fun recordFromFile(file: File): MonthRecord {
    val month = periodFromFile(file) ?: error("В файле не найден период «с ... по ...»")
    val totals = groupByHouse(parseApartments(file))
    return MonthRecord(
        month = month,
        houses = totals.size,
        accrued = totals.fold(BigDecimal.ZERO) { a, t -> a + t.accrued },
        paid = totals.fold(BigDecimal.ZERO) { a, t -> a + t.paid }
    )
}

/** Процент оплаты: this / of * 100. */
fun BigDecimal.percentOf(of: BigDecimal): String =
    if (of.signum() == 0) "0.00"
    else multiply(BigDecimal(100)).divide(of, 2, RoundingMode.HALF_UP).toPlainString()

/** Строки таблицы: месяцы по порядку и итог внизу. */
fun monthlyTableRows(records: Collection<MonthRecord>): List<Array<Any>> {
    val sorted = records.sortedBy { it.month }
    val rows = sorted.map { r ->
        arrayOf<Any>(
            "${RU_MONTHS[r.month.monthValue - 1]} ${r.month.year}",
            r.houses,
            r.accrued.money2(),
            r.paid.money2(),
            r.paid.percentOf(r.accrued)
        )
    }.toMutableList()

    val sumAccrued = sorted.fold(BigDecimal.ZERO) { a, r -> a + r.accrued }
    val sumPaid = sorted.fold(BigDecimal.ZERO) { a, r -> a + r.paid }
    rows += arrayOf<Any>(
        "Итого", "",
        sumAccrued.money2(),
        sumPaid.money2(),
        sumPaid.percentOf(sumAccrued)
    )
    return rows
}
