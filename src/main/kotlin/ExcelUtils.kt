package org.example

import org.apache.poi.common.usermodel.HyperlinkType
import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.Font
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileOutputStream

fun saveIssuesToExcel(issues: List<Issue>, fileName: String = "issues.xlsx", query: String) {
    val workbook = XSSFWorkbook()
    val sheet = workbook.createSheet("Issues")
    val linkStyle = workbook.hyperlinkStyle()




    // 1️⃣ Merged title row with tracker URL
    sheet.createTitleRow(
        text = "Performed on 02-Sep-2025 Query Used : ${query}",
        url = query,  // your tracker URL
        startCol = 0,
        endCol = 5,
        workbook = workbook
    )

    val headers = listOf("ID", "Title", "Type", "Priority", "Last Modified", "Analysis", "Performed By")

    // ✅ Create header row
    sheet.createRow(1).apply {
        headers.forEachIndexed { index, header ->
                createHeaderCell(index, header, workbook)
            }
    }

    //  Fill data rows

    issues.forEachIndexed { rowIndex, issue ->
         sheet.createRow(rowIndex + 2).apply {
            createCell(0, issue.id, issue.link, linkStyle, workbook)
            createCell(1, issue.title, issue.link, linkStyle, workbook)
            createCell(2, issue.type, workbook = workbook)
            createCell(3, issue.priority, workbook = workbook)
            createCell(4, issue.lastModified, workbook = workbook)
            createCell(5, "", workbook = workbook)
            createCell(6, "", workbook = workbook)
        }
    }

    // ✅ Auto-size columns
    (0 until headers.size).forEach(sheet::autoSizeColumn)

    // ✅ Write to file
    FileOutputStream(fileName).use { fos ->
        workbook.write(fos)
    }

    workbook.close()
    println("✅ Excel file saved as $fileName")
}



fun XSSFWorkbook.hyperlinkStyle(): CellStyle {
    val style = this.createCellStyle()
    val font: Font = this.createFont()
    font.color = IndexedColors.BLUE.index
    font.underline = Font.U_SINGLE
    style.setFont(font)
    return style
}

// Extension to create a cell with optional hyperlink
fun Row.createCell(
    index: Int,
    value: String,
    url: String? = null,
    style: CellStyle? = null,
    workbook: XSSFWorkbook
) {
    val cell = this.createCell(index)
    cell.setCellValue(value)

    url?.let {
        val link = workbook.creationHelper.createHyperlink(HyperlinkType.URL)
        link.address = it
        cell.hyperlink = link
    }

    style?.let { cell.cellStyle = it }
}

// Extension function for styled header cells with borders
fun Row.createHeaderCell(index: Int, text: String, workbook: XSSFWorkbook): Cell {
    val cell = createCell(index)
    cell.setCellValue(text)

    val style = workbook.createCellStyle().apply {
        fillForegroundColor = IndexedColors.GREY_40_PERCENT.index
        fillPattern = FillPatternType.SOLID_FOREGROUND
        alignment = HorizontalAlignment.CENTER

        // Add borders to show dividers
        borderTop = BorderStyle.THIN
        borderBottom = BorderStyle.THIN
        borderLeft = BorderStyle.THIN
        borderRight = BorderStyle.THIN

        val font = workbook.createFont().apply { bold = true }
        setFont(font)
    }

    cell.cellStyle = style
    return cell
}


// Extension function to create a merged title row with hyperlink and background fill
fun Sheet.createTitleRow(
    text: String,
    url: String,
    startCol: Int,
    endCol: Int,
    workbook: XSSFWorkbook,
    fillColor: IndexedColors = IndexedColors.YELLOW
) {
    val titleRow = createRow(0)

    // Create style for the title cell
    val style = workbook.createCellStyle().apply {
        alignment = HorizontalAlignment.CENTER
        fillForegroundColor = fillColor.index
        fillPattern = FillPatternType.SOLID_FOREGROUND
        val font = workbook.createFont().apply { bold = true }
        setFont(font)
    }

    // Create the first cell with hyperlink
    titleRow.createCell(startCol).apply {
        setCellValue(text)
        hyperlink = workbook.creationHelper.createHyperlink(HyperlinkType.URL).apply { address = url }
        cellStyle = style
    }

    // Merge cells across the specified range
    addMergedRegion(CellRangeAddress(0, 0, startCol, endCol))
}