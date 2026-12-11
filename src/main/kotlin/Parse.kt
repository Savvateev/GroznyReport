import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode

data class ApartmentRow(
    val house: String,          // дом без номера квартиры
    val apartment: String,      // номер квартиры
    val debtStart: BigDecimal,  // сальдо на 01.11 (>0 долг, <0 переплата)
    val accrued: BigDecimal,    // начислено фактически
    val paid: BigDecimal        // оплачено
)

data class HouseTotal(
    val house: String,
    val apartments: Int,
    val debtStart: BigDecimal,
    val accrued: BigDecimal,
    val paid: BigDecimal
)

private const val COL_ACCOUNT_NO = 0
private const val COL_ADDRESS = 5
private const val COL_DEBT_START = 9
private const val COL_ACCRUED = 11
private const val COL_PAID = 12

fun parseApartments(file: File): List<ApartmentRow> {
    val formatter = DataFormatter()
    WorkbookFactory.create(file).use { wb ->
        val sheet = wb.getSheetAt(0)
        val result = mutableListOf<ApartmentRow>()

        for (row in sheet) {
            val numCell = row.getCell(COL_ACCOUNT_NO) ?: continue
            if (!isRowNumber(numCell)) continue   // заголовки, «Всего по дому», «Итого»

            val address = formatter.formatCellValue(row.getCell(COL_ADDRESS)).trim()
            if (!address.contains(',')) continue

            result += ApartmentRow(
                house = address.substringBeforeLast(',').trim(),
                apartment = address.substringAfterLast(',').trim(),
                debtStart = money(row.getCell(COL_DEBT_START)),
                accrued = money(row.getCell(COL_ACCRUED)),
                paid = money(row.getCell(COL_PAID))
            )
        }
        return result
    }
}

fun groupByHouse(rows: List<ApartmentRow>): List<HouseTotal> =
    rows.groupBy { it.house }.map { (house, list) ->
        HouseTotal(
            house = house,
            apartments = list.size,
            debtStart = list.sumOfMoney { it.debtStart },
            accrued = list.sumOfMoney { it.accrued },
            paid = list.sumOfMoney { it.paid }
        )
    }

fun BigDecimal.money2(): String = setScale(2, RoundingMode.HALF_UP).toPlainString()

// ---------- helpers ----------

private inline fun <T> List<T>.sumOfMoney(selector: (T) -> BigDecimal): BigDecimal =
    fold(BigDecimal.ZERO) { acc, item -> acc + selector(item) }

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
            .replace(Regex("[\\s\\u00A0,]"), "")   // "2,080.00" -> "2080.00"
            .toBigDecimalOrNull() ?: BigDecimal.ZERO
        else -> BigDecimal.ZERO
    }
}
