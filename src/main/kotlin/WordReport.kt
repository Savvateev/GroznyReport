import org.apache.poi.xwpf.usermodel.ParagraphAlignment
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileOutputStream

/** Сохраняет таблицу «По месяцам» в файл Word (.docx). */
fun saveMonthlyReportToWord(file: File, records: Collection<MonthRecord>) {
    val headers = listOf("Месяц", "Домов", "Начислено, ₽", "Оплачено, ₽", "Оплата, %")
    val rows = monthlyTableRows(records)

    XWPFDocument().use { doc ->
        // Заголовок
        val title = doc.createParagraph()
        title.alignment = ParagraphAlignment.CENTER
        val titleRun = title.createRun()
        titleRun.setText("Отчёт по месяцам")
        titleRun.setBold(true)
        titleRun.setFontSize(14)

        // Таблица: строка заголовков + строки данных (последняя строка — «Итого»)
        val table = doc.createTable(rows.size + 1, headers.size)

        headers.forEachIndexed { col, text ->
            val cell = table.getRow(0).getCell(col)
            cell.setText(text)
            cell.paragraphs[0].runs.forEach { it.setBold(true) }
        }

        rows.forEachIndexed { rowIdx, values ->
            values.forEachIndexed { col, value ->
                table.getRow(rowIdx + 1).getCell(col).setText(value.toString())
            }
        }

        FileOutputStream(file).use { out -> doc.write(out) }
    }
}

const val REPORT_FILE_NAME = "Отчет_по_месяцам.docx"

/** Путь к отчёту в папке «Загрузки» текущего пользователя. */
fun defaultReportFile(): File {
    val downloads = File(System.getProperty("user.home"), "Downloads")
    downloads.mkdirs()
    return File(downloads, REPORT_FILE_NAME)
}

