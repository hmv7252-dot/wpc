package com.example.export

import com.example.model.CalculatedSheetRow
import com.example.model.GrandTotals
import java.io.OutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Generates a lightweight, standards-compliant Microsoft Excel (.xlsx) OpenXML workbook
 * using pure JDK ZipOutputStream — zero external library dependencies.
 *
 * Includes styled headers, live Excel formulas for area/weight/totals, and pre-calculated cached values.
 */
object SheetExcelExporter {

    fun exportToStream(
        rows: List<CalculatedSheetRow>,
        totals: GrandTotals,
        outputStream: OutputStream
    ) {
        ZipOutputStream(outputStream).use { zip ->
            writeEntry(zip, "[Content_Types].xml", contentTypesXml())
            writeEntry(zip, "_rels/.rels", rootRelsXml())
            writeEntry(zip, "xl/workbook.xml", workbookXml())
            writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelsXml())
            writeEntry(zip, "xl/styles.xml", stylesXml())
            writeEntry(zip, "xl/worksheets/sheet1.xml", worksheetXml(rows, totals))
        }
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun contentTypesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private fun workbookXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="WPC Sheet Weight" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>"""

    private fun workbookRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    /**
     * Style indices:
     * 0 = Default text/number
     * 1 = Header (Bold white on Cobalt Blue #0B5ED7)
     * 2 = Standard 2-decimal number
     * 3 = 3-decimal density number
     * 4 = Highlighted Total Weight cell (Bold cobalt on Ice Blue #EBF3FF, 2 decimals)
     * 5 = Grand Total label (Bold white on Deep Navy #0A2540)
     * 6 = Grand Total 2-decimal value (Bold white on Deep Navy #0A2540)
     * 7 = Grand Total integer value (Bold white on Deep Navy #0A2540)
     * 8 = Grand Total 3-decimal density (Bold white on Deep Navy #0A2540)
     */
    private fun stylesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <numFmts count="3">
    <numFmt numFmtId="164" formatCode="#,##0.00"/>
    <numFmt numFmtId="165" formatCode="0.000"/>
    <numFmt numFmtId="166" formatCode="#,##0"/>
  </numFmts>
  <fonts count="4">
    <font><sz val="11"/><color rgb="FF0F172A"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FF0B5ED7"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="5">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0B5ED7"/><bgColor indexed="64"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FFEBF3FF"/><bgColor indexed="64"/></patternFill></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF0A2540"/><bgColor indexed="64"/></patternFill></fill>
  </fills>
  <borders count="2">
    <border><left/><right/><top/><bottom/><diagonal/></border>
    <border>
      <left style="thin"><color rgb="FFD6E2F0"/></left>
      <right style="thin"><color rgb="FFD6E2F0"/></right>
      <top style="thin"><color rgb="FFD6E2F0"/></top>
      <bottom style="thin"><color rgb="FFD6E2F0"/></bottom>
      <diagonal/>
    </border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="9">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="1" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="1" xfId="0" applyFont="1" applyFill="1" applyAlignment="1"><alignment horizontal="center" vertical="center" wrapText="1"/></xf>
    <xf numFmtId="164" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1"/>
    <xf numFmtId="165" fontId="0" fillId="0" borderId="1" xfId="0" applyNumberFormat="1"/>
    <xf numFmtId="164" fontId="2" fillId="3" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1"/>
    <xf numFmtId="0" fontId="3" fillId="4" borderId="1" xfId="0" applyFont="1" applyFill="1"/>
    <xf numFmtId="164" fontId="3" fillId="4" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1"/>
    <xf numFmtId="166" fontId="3" fillId="4" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1"/>
    <xf numFmtId="165" fontId="3" fillId="4" borderId="1" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>"""

    private fun worksheetXml(rows: List<CalculatedSheetRow>, totals: GrandTotals): String {
        val sb = StringBuilder(4096)
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <cols>
    <col min="1" max="1" width="9" customWidth="1"/>
    <col min="2" max="5" width="15" customWidth="1"/>
    <col min="6" max="6" width="15" customWidth="1"/>
    <col min="7" max="10" width="18" customWidth="1"/>
  </cols>
  <sheetData>
""")

        val headers = listOf(
            "Sr. No.",
            "Length (Inches)",
            "Width (Inches)",
            "Thickness (mm)",
            "Density (g/cm3)",
            "Quantity (Sheets)",
            "Sq. Ft / Sheet",
            "Total Sq. Ft",
            "Weight / Sheet (kg)",
            "Total Weight (kg)"
        )

        // Row 1: Column headers
        sb.append("""    <row r="1" ht="26" customHeight="1">""")
        headers.forEachIndexed { idx, title ->
            val col = colLetter(idx)
            sb.append("""<c r="${col}1" t="inlineStr" s="1"><is><t>${escapeXml(title)}</t></is></c>""")
        }
        sb.append("</row>\n")

        // Rows 2..(rows.size + 1): Sheet data
        rows.forEachIndexed { idx, row ->
            val r = idx + 2
            sb.append("""    <row r="$r">""")
            sb.append("""<c r="A$r" s="0"><v>${row.serialNumber}</v></c>""")
            appendNumericOrEmpty(sb, "B$r", row.input.lengthText.toBigDecimalOrNull(), 2)
            appendNumericOrEmpty(sb, "C$r", row.input.widthText.toBigDecimalOrNull(), 2)
            appendNumericOrEmpty(sb, "D$r", row.input.thicknessText.toBigDecimalOrNull(), 2)
            appendNumericOrEmpty(sb, "E$r", row.parsedDensity, 3)
            appendNumericOrEmpty(sb, "F$r", row.parsedQuantity, 0)

            // Calculated columns with live Excel formulas + cached results
            appendFormulaOrEmpty(sb, "G$r", "IF(AND(B$r>0,C$r>0),(B$r*C$r)/144,0)", row.sqFtPerSheet, 2)
            appendFormulaOrEmpty(sb, "H$r", "IF(AND(G$r>0,F$r>0),G$r*F$r,0)", row.totalSqFt, 2)
            appendFormulaOrEmpty(sb, "I$r", "IF(AND(B$r>0,C$r>0,D$r>0,E$r>0),B$r*C$r*D$r*E$r*0.00064516,0)", row.weightPerSheetKg, 2)
            appendFormulaOrEmpty(sb, "J$r", "IF(AND(I$r>0,F$r>0),I$r*F$r,0)", row.totalWeightKg, 4)

            sb.append("</row>\n")
        }

        // Grand Total Row
        val lastDataRow = maxOf(2, rows.size + 1)
        val totalRowIdx = rows.size + 2
        sb.append("""    <row r="$totalRowIdx" ht="24" customHeight="1">""")
        sb.append("""<c r="A$totalRowIdx" t="inlineStr" s="5"><is><t>TOTAL</t></is></c>""")
        sb.append("""<c r="B$totalRowIdx" t="inlineStr" s="5"><is><t></t></is></c>""")
        sb.append("""<c r="C$totalRowIdx" t="inlineStr" s="5"><is><t></t></is></c>""")
        sb.append("""<c r="D$totalRowIdx" t="inlineStr" s="5"><is><t>Avg Density:</t></is></c>""")

        val avgDensityVal = totals.averageDensity?.setScale(4, RoundingMode.HALF_UP)?.toPlainString() ?: "0"
        if (rows.isNotEmpty()) {
            sb.append("""<c r="E$totalRowIdx" s="8"><f>IFERROR(AVERAGE(E2:E$lastDataRow),0)</f><v>$avgDensityVal</v></c>""")
            sb.append("""<c r="F$totalRowIdx" s="7"><f>SUM(F2:F$lastDataRow)</f><v>${totals.totalSheets.setScale(0, RoundingMode.HALF_UP).toPlainString()}</v></c>""")
            sb.append("""<c r="G$totalRowIdx" t="inlineStr" s="5"><is><t></t></is></c>""")
            sb.append("""<c r="H$totalRowIdx" s="6"><f>SUM(H2:H$lastDataRow)</f><v>${totals.totalSqFt.setScale(4, RoundingMode.HALF_UP).toPlainString()}</v></c>""")
            sb.append("""<c r="I$totalRowIdx" t="inlineStr" s="5"><is><t></t></is></c>""")
            sb.append("""<c r="J$totalRowIdx" s="6"><f>SUM(J2:J$lastDataRow)</f><v>${totals.totalWeightKg.setScale(4, RoundingMode.HALF_UP).toPlainString()}</v></c>""")
        } else {
            for (col in listOf("E", "F", "G", "H", "I", "J")) {
                sb.append("""<c r="$col$totalRowIdx" s="5"><v>0</v></c>""")
            }
        }
        sb.append("</row>\n")

        sb.append("  </sheetData>\n</worksheet>")
        return sb.toString()
    }

    private fun appendNumericOrEmpty(sb: StringBuilder, ref: String, value: BigDecimal?, styleIndex: Int) {
        if (value != null && value.compareTo(BigDecimal.ZERO) > 0) {
            sb.append("""<c r="$ref" s="$styleIndex"><v>${value.stripTrailingZeros().toPlainString()}</v></c>""")
        } else {
            sb.append("""<c r="$ref" s="$styleIndex"/>""")
        }
    }

    private fun appendFormulaOrEmpty(sb: StringBuilder, ref: String, formula: String, value: BigDecimal?, styleIndex: Int) {
        val cached = value?.setScale(4, RoundingMode.HALF_UP)?.toPlainString() ?: "0"
        sb.append("""<c r="$ref" s="$styleIndex"><f>${escapeXml(formula)}</f><v>$cached</v></c>""")
    }

    private fun colLetter(zeroBasedIndex: Int): String = ('A'.code + zeroBasedIndex).toChar().toString()

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
