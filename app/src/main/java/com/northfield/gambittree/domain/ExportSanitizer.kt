package com.northfield.gambittree.domain

object ExportSanitizer {
    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val trimmedStart = raw.trimStart()
        val needsPrefix = raw.isNotEmpty() && (
            raw[0] in formulaTriggers ||
                (trimmedStart.isNotEmpty() && trimmedStart[0] in formulaTriggers)
            )
        val safe = if (needsPrefix) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun buildCsvReport(bookTitle: String, nodes: List<ParsedPgnNode>): String {
        val sb = StringBuilder()
        sb.appendLine("Book,Ply,Move,Mainline,NAG,FEN,Comment")
        for (node in nodes) {
            val row = listOf(
                sanitizeCsvCell(bookTitle),
                node.ply.toString(),
                sanitizeCsvCell(node.san),
                node.isMainline.toString(),
                sanitizeCsvCell(node.nag),
                sanitizeCsvCell(node.fen),
                sanitizeCsvCell(node.comment),
            ).joinToString(",")
            sb.appendLine(row)
        }
        return sb.toString()
    }
}
