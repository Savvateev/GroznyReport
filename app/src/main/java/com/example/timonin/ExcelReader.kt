package com.example.timonin

import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream
import java.math.BigDecimal
import java.time.YearMonth

private const val COL_ACCOUNT_NO = 0
private const val COL_ADDRESS = 5
private const val COL_ACCRUED = 11
private const val COL_PAID = 12

/** Читает ведомость из потока и возвращает итоги месяца. */
fun readMonthFromStream(input: InputStream): MonthRecord {
    val formatter = DataFormatter()
    WorkbookFactory.create(input).use { wb ->
        val sheet = wb.getSheetAt(0)

        val periodRegex = Regex("с \\d{2}\\.(\\d{2})\\.(\\d{4})")
        var month: YearMonth? = null
        for (row in sheet.take(10)) {
            for (cell in row) {
                if (month == null) {
                    periodRegex.find(formatter.formatCellValue(cell))?.let { m ->
                        month = YearMonth.of(m.groupValues[2].toInt(), m.groupValues[1].toInt())
                    }
                }
            }
        }
        val period = month ?: error("В файле не найден период «с ... по ...»")

        val houses = mutableSetOf<String>()
        var accrued = BigDecimal.ZERO
        var paid = BigDecimal.ZERO

        for (row in sheet) {
            val numCell = row.getCell(COL_ACCOUNT_NO) ?: continue
            if (!isRowNumber(numCell)) continue

            val address = formatter.formatCellValue(row.getCell(COL_ADDRESS)).trim()
            if (!address.contains(',')) continue

            houses += address.substringBeforeLast(',').trim()
            accrued += money(row.getCell(COL_ACCRUED))
            paid += money(row.getCell(COL_PAID))
        }
        return MonthRecord(period, houses.size, accrued, paid)
    }
}

private fun isRowNumber(cell: Cell): Boolean = when (cell.cellType) {
    CellType.NUMERIC -> true
    CellType.STRING -> cell.stringCellValue.trim().matches(Regex("\\d+"))
    else -> false
}

private fun money(cell: Cell?): BigDecimal {
    if (cell == null) return BigDecimal.ZERO
    return when (cell.cellType) {
        CellType.NUMERIC -> BigDecimal.valueOf(cell.numericCellValue)
        CellType.STRING -> cell.stringCellValue
            .replace(Regex("[\\s\\u00A0,]"), "")
            .toBigDecimalOrNull() ?: BigDecimal.ZERO
        else -> BigDecimal.ZERO
    }
}
