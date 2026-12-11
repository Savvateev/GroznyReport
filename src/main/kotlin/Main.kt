import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.*
import javax.swing.filechooser.FileNameExtensionFilter
import javax.swing.table.DefaultTableModel

fun main() = SwingUtilities.invokeLater { createGui() }

private fun createGui() {
    val frame = JFrame("Отчёт по месяцам")
    frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE

    val historyFile = defaultHistoryFile()
    val records = loadHistory(historyFile)

    // ---------- таблица по месяцам ----------
    val monthColumns = arrayOf("Месяц", "Домов", "Начислено, ₽", "Оплачено, ₽", "Оплата, %")
    val monthModel = object : DefaultTableModel(monthColumns, 0) {
        override fun isCellEditable(row: Int, column: Int) = false
    }

    fun showMonths() {
        monthModel.rowCount = 0
        monthlyTableRows(records.values).forEach { monthModel.addRow(it) }
    }

    val status = JLabel("Нажмите «Добавить файл» и выберите ведомость .xls или .xlsx")

    // ---------- кнопка: добавить файл ----------
    val addButton = JButton("Добавить файл...")
    addButton.addActionListener {
        val chooser = JFileChooser().apply {
            fileFilter = FileNameExtensionFilter("Excel", "xls", "xlsx")
        }
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return@addActionListener

        val file = chooser.selectedFile
        addButton.isEnabled = false
        status.text = "Читаю ${file.name}..."

        object : SwingWorker<MonthRecord, Void>() {
            override fun doInBackground(): MonthRecord = recordFromFile(file)

            override fun done() {
                addButton.isEnabled = true
                try {
                    val rec = get()
                    records[rec.month] = rec
                    saveHistory(historyFile, records.values)
                    showMonths()

                    val reportFile = defaultReportFile()
                    saveMonthlyReportToWord(reportFile, records.values)

                    status.text = "Добавлен месяц ${RU_MONTHS[rec.month.monthValue - 1]} ${rec.month.year}. " +
                            "Отчёт сохранён: ${reportFile.absolutePath}"
                } catch (e: Exception) {
                    status.text = "Ошибка: ${e.cause?.message ?: e.message}"
                }
            }
        }.execute()
    }

    // ---------- компоновка ----------
    val top = JPanel(FlowLayout(FlowLayout.LEFT)).apply {
        add(addButton)
    }

    frame.layout = BorderLayout()
    frame.add(top, BorderLayout.NORTH)
    frame.add(JScrollPane(JTable(monthModel)), BorderLayout.CENTER)
    frame.add(status, BorderLayout.SOUTH)

    showMonths()

    frame.setSize(950, 520)
    frame.setLocationRelativeTo(null)
    frame.isVisible = true
}
