package com.odevs.flowlio.data.importer.parser

import java.io.InputStream
import org.apache.poi.ss.usermodel.WorkbookFactory


data class ImportRow(
    val date: Long,
    val amount: Long,
    val note: String?
)

object StatementParsers {

    fun parseAny(fileName: String, input: InputStream): List<ImportRow> {
        val lower = fileName.lowercase()
        if (!lower.endsWith(".csv")) return emptyList()
        return parseCsv(input)
        }
    }

    private fun parseExcel(input: InputStream): List<ImportRow> {
        val workbook = WorkbookFactory.create(input)
        val sheet = workbook.getSheetAt(0)

        val out = mutableListOf<ImportRow>()

        for (r in 1..sheet.lastRowNum) {
            val row = sheet.getRow(r) ?: continue

            val dateStr = row.getCell(0)?.toString() ?: continue
            val amountStr = row.getCell(1)?.toString() ?: continue

            val date = parseDateToMillis(dateStr) ?: continue
            val amount = parseAmountToLong(amountStr) ?: continue
            val note = row.getCell(2)?.toString()?.trim()?.ifBlank { null }

            out.add(
                ImportRow(
                    date = date,
                    amount = amount,
                    note = note
                )
            )
        }
        return out
    }

private fun parseCsv(input: InputStream): List<ImportRow> {
    val text = input.bufferedReader(Charsets.UTF_8).readText()
    if (text.isBlank()) return emptyList()

    val lines = text
        .split('\n')
        .map { it.trimEnd('\r') }
        .filter { it.isNotBlank() }

    if (lines.size < 2) return emptyList()

    val header = lines.first()

    // delimiter autodetect: TAB / ; / ,
    val tabCount = header.count { it == '\t' }
    val semiCount = header.count { it == ';' }
    val commaCount = header.count { it == ',' }

    val delim = when {
        tabCount >= semiCount && tabCount >= commaCount -> '\t'
        semiCount >= commaCount -> ';'
        else -> ','
    }

    // Oszlopindexek a te fájlodhoz (TAB-os export):
    // 0: könyvelés dátuma
    // 7: összeg
    // 9: közlemény
    return lines.drop(1).mapNotNull { line ->
        val parts = line
            .split(delim)
            .map { it.trim().trim('"') }

        if (parts.size < 10) return@mapNotNull null

        val dateStr = parts[0]
        val amountStr = parts[7]
        val noteStr = parts[9]

        val date = parseDateToMillisFlexible(dateStr) ?: return@mapNotNull null
        val amount = parseAmountToLongFlexible(amountStr) ?: return@mapNotNull null
        val note = noteStr.ifBlank { null }

        ImportRow(date = date, amount = amount, note = note)
    }
}


private fun parseAmountToLongFlexible(raw: String): Long? {
    val cleaned = raw
        .replace("\u00A0", " ")
        .replace(" ", "")
        .replace(".", "")
        .replace(",", ".")
        .trim()
    return cleaned.toDoubleOrNull()?.toLong()
}

private fun parseDateToMillisFlexible(raw: String): Long? {
    val s = raw.trim()
    val normalized = s.replace("/", ".").replace("-", ".")
    val parts = normalized.split(".").filter { it.isNotBlank() }
    return try {
        val (y, m, d) = if (parts[0].length == 4) {
            Triple(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
        } else {
            Triple(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
        }
        java.time.LocalDate.of(y, m, d)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    } catch (_: Exception) {
        null
    }
}


private fun parseDateToMillis(raw: String): Long? = try {
        java.time.LocalDate.parse(raw.trim())
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    } catch (_: Exception) { null }

    private fun parseAmountToLong(raw: String): Long? =
        raw.replace(" ", "").replace(",", ".").toDoubleOrNull()?.times(100)?.toLong()

