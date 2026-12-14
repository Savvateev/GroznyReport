package com.example.timonin

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

private const val XML_HEADER = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>"""
private const val W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"

private const val CONTENT_TYPES = XML_HEADER +
    """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""" +
    """<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""" +
    """<Default Extension="xml" ContentType="application/xml"/>""" +
    """<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>""" +
    """</Types>"""

private const val RELS = XML_HEADER +
    """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
    """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>""" +
    """</Relationships>"""

/** Собирает .docx: заголовок и таблица с рамками. */
fun buildReportDocx(title: String, headers: List<String>, rows: List<List<String>>): ByteArray {
    val out = ByteArrayOutputStream()
    ZipOutputStream(out).use { zip ->
        zip.addText("[Content_Types].xml", CONTENT_TYPES)
        zip.addText("_rels/.rels", RELS)
        zip.addText("word/document.xml", documentXml(title, headers, rows))
    }
    return out.toByteArray()
}

private fun ZipOutputStream.addText(name: String, text: String) {
    putNextEntry(ZipEntry(name))
    write(text.toByteArray(Charsets.UTF_8))
    closeEntry()
}

private fun documentXml(title: String, headers: List<String>, rows: List<List<String>>): String {
    val cols = headers.size
    val colWidth = 9000 / cols
    val sb = StringBuilder()
    sb.append(XML_HEADER)
    sb.append("<w:document xmlns:w=\"$W_NS\"><w:body>")
    sb.append(
        "<w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr>" +
            "<w:r><w:rPr><w:b/><w:sz w:val=\"28\"/></w:rPr>" +
            "<w:t xml:space=\"preserve\">${esc(title)}</w:t></w:r></w:p>"
    )
    sb.append("<w:tbl><w:tblPr><w:tblW w:w=\"5000\" w:type=\"pct\"/><w:tblBorders>")
    for (side in listOf("top", "left", "bottom", "right", "insideH", "insideV")) {
        sb.append("<w:$side w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"000000\"/>")
    }
    sb.append("</w:tblBorders></w:tblPr><w:tblGrid>")
    repeat(cols) { sb.append("<w:gridCol w:w=\"$colWidth\"/>") }
    sb.append("</w:tblGrid>")
    sb.append(tableRow(headers, colWidth, bold = true))
    rows.forEach { sb.append(tableRow(it, colWidth, bold = it.firstOrNull() == "Итого")) }
    sb.append("</w:tbl><w:sectPr/></w:body></w:document>")
    return sb.toString()
}

private fun tableRow(cells: List<String>, width: Int, bold: Boolean): String {
    val rPr = if (bold) "<w:rPr><w:b/></w:rPr>" else ""
    return buildString {
        append("<w:tr>")
        cells.forEach { text ->
            append("<w:tc><w:tcPr><w:tcW w:w=\"$width\" w:type=\"dxa\"/></w:tcPr>")
            append("<w:p><w:r>$rPr<w:t xml:space=\"preserve\">${esc(text)}</w:t></w:r></w:p></w:tc>")
        }
        append("</w:tr>")
    }
}

private fun esc(s: String): String = s
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")
