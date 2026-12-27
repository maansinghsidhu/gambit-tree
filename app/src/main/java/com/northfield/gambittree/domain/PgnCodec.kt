package com.northfield.gambittree.domain

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ArrowRole {
    MAINLINE,
    SIDELINE,
    WARNING,
    USER,
}

@Serializable
data class BoardArrow(
    val fromUci: String,
    val toUci: String,
    val role: ArrowRole = ArrowRole.USER,
)

data class ParsedPgnNode(
    val id: String,
    val parentId: String?,
    val ply: Int,
    val uci: String,
    val san: String,
    val fen: String,
    val zobristHash: Long,
    val comment: String = "",
    val nag: String = "",
    val arrows: List<BoardArrow> = emptyList(),
    val isMainline: Boolean = true,
    val sortOrder: Int = 0,
)

data class ParsedPgnBook(
    val title: String,
    val ecoCode: String,
    val perspective: PieceColor,
    val rootFen: String,
    val headers: Map<String, String>,
    val nodes: List<ParsedPgnNode>,
)

object PgnCodec {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_NODES_PER_BOOK = 5000

    private val nagSymbolMap = mapOf(
        "!" to "$1",
        "?" to "$2",
        "!!" to "$3",
        "??" to "$4",
        "!?" to "$5",
        "?!" to "$6",
    )

    private val nagDisplayMap = mapOf(
        "$1" to "!",
        "$2" to "?",
        "$3" to "!!",
        "$4" to "??",
        "$5" to "!?",
        "$6" to "?!",
    )

    fun formatNagDisplay(nag: String): String = nagDisplayMap[nag] ?: nag

    fun parsePgn(rawText: String): List<ParsedPgnBook> {
        val bounded = if (rawText.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            rawText.take(MAX_IMPORT_BYTES / 2)
        } else {
            rawText
        }
        val tokens = tokenize(bounded)
        if (tokens.isEmpty()) return emptyList()

        val books = mutableListOf<ParsedPgnBook>()
        var cursor = 0
        while (cursor < tokens.size) {
            val headers = linkedMapOf<String, String>()
            while (cursor < tokens.size && tokens[cursor] is PgnToken.Header) {
                val h = tokens[cursor] as PgnToken.Header
                headers[h.key] = h.value
                cursor++
            }
            val bodyStart = cursor
            while (cursor < tokens.size && tokens[cursor] !is PgnToken.Header) {
                cursor++
            }
            val bodyTokens = tokens.subList(bodyStart, cursor)
            if (headers.isNotEmpty() || bodyTokens.any { it is PgnToken.MoveText }) {
                books.add(buildBook(headers, bodyTokens))
            }
        }
        return books
    }

    private fun buildBook(
        headers: Map<String, String>,
        bodyTokens: List<PgnToken>,
    ): ParsedPgnBook {
        val rootFen = headers["FEN"]?.takeIf { it.isNotBlank() } ?: ChessPosition.STARTING_FEN
        val rootPos = runCatching { ChessPosition.fromFen(rootFen) }
            .getOrElse { ChessPosition.starting() }
        val nodes = mutableListOf<ParsedPgnNode>()
        parseBranch(
            tokens = bodyTokens,
            startIdx = 0,
            startPos = rootPos,
            startParentId = null,
            startPly = 0,
            isMainline = true,
            out = nodes,
        )
        val eco = headers["ECO"].orEmpty()
        val opening = headers["Opening"] ?: headers["Event"] ?: "Imported Repertoire"
        val perspective = when {
            headers["Perspective"]?.equals("BLACK", ignoreCase = true) == true -> PieceColor.BLACK
            headers["Black"]?.contains("Repertoire", ignoreCase = true) == true -> PieceColor.BLACK
            else -> PieceColor.WHITE
        }
        return ParsedPgnBook(
            title = opening.take(80),
            ecoCode = eco.take(12),
            perspective = perspective,
            rootFen = rootPos.toFen(),
            headers = headers,
            nodes = nodes,
        )
    }

    private fun parseBranch(
        tokens: List<PgnToken>,
        startIdx: Int,
        startPos: ChessPosition,
        startParentId: String?,
        startPly: Int,
        isMainline: Boolean,
        out: MutableList<ParsedPgnNode>,
    ): Int {
        var idx = startIdx
        var currentPos = startPos
        var currentParentId = startParentId
        var currentPly = startPly
        var prevPos = startPos
        var prevParentId = startParentId
        var prevPly = startPly
        var lastNodeIdx = -1
        var childCounter = 0

        while (idx < tokens.size) {
            when (val tok = tokens[idx]) {
                is PgnToken.OpenVar -> {
                    idx++
                    if (lastNodeIdx >= 0 && out.size < MAX_NODES_PER_BOOK) {
                        idx = parseBranch(
                            tokens = tokens,
                            startIdx = idx,
                            startPos = prevPos,
                            startParentId = prevParentId,
                            startPly = prevPly,
                            isMainline = false,
                            out = out,
                        )
                    } else {
                        idx = skipVariation(tokens, idx)
                    }
                }
                is PgnToken.CloseVar -> return idx + 1
                is PgnToken.Comment -> {
                    if (lastNodeIdx >= 0) {
                        val existing = out[lastNodeIdx]
                        val (cleanText, arrows) = extractCommentAndArrows(tok.text)
                        val merged = listOf(existing.comment, cleanText)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                        out[lastNodeIdx] = existing.copy(
                            comment = merged,
                            arrows = existing.arrows + arrows,
                        )
                    }
                    idx++
                }
                is PgnToken.Nag -> {
                    if (lastNodeIdx >= 0) {
                        out[lastNodeIdx] = out[lastNodeIdx].copy(nag = tok.code)
                    }
                    idx++
                }
                is PgnToken.MoveText -> {
                    val moveText = tok.text
                    if (isSkipToken(moveText)) {
                        idx++
                        continue
                    }
                    val (sanBody, inlineNag) = splitInlineNag(moveText)
                    val move = ChessBoardEngine.parseSan(currentPos, sanBody)
                    if (move != null && out.size < MAX_NODES_PER_BOOK) {
                        val canonicalSan = ChessBoardEngine.moveToSan(currentPos, move)
                        val nextPos = ChessBoardEngine.applyMove(currentPos, move)
                        val nodeId = UUID.randomUUID().toString()
                        prevPos = currentPos
                        prevParentId = currentParentId
                        prevPly = currentPly
                        val node = ParsedPgnNode(
                            id = nodeId,
                            parentId = currentParentId,
                            ply = currentPly + 1,
                            uci = move.uci,
                            san = canonicalSan,
                            fen = nextPos.toFen(),
                            zobristHash = ZobristHasher.hash(nextPos),
                            nag = inlineNag,
                            isMainline = isMainline,
                            sortOrder = childCounter++,
                        )
                        out.add(node)
                        lastNodeIdx = out.lastIndex
                        currentPos = nextPos
                        currentParentId = nodeId
                        currentPly++
                    }
                    idx++
                }
                is PgnToken.Header -> return idx
            }
        }
        return idx
    }

    private fun skipVariation(tokens: List<PgnToken>, startIdx: Int): Int {
        var idx = startIdx
        var depth = 1
        while (idx < tokens.size && depth > 0) {
            when (tokens[idx]) {
                is PgnToken.OpenVar -> depth++
                is PgnToken.CloseVar -> depth--
                else -> Unit
            }
            idx++
        }
        return idx
    }

    fun exportPgn(
        title: String,
        perspective: PieceColor,
        ecoCode: String,
        rootFen: String,
        nodes: List<ParsedPgnNode>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("[Event \"$title\"]")
        sb.appendLine("[Site \"GambitTree Offline Repertoire\"]")
        if (ecoCode.isNotBlank()) sb.appendLine("[ECO \"$ecoCode\"]")
        sb.appendLine("[Opening \"$title\"]")
        sb.appendLine("[Perspective \"${perspective.name}\"]")
        if (rootFen != ChessPosition.STARTING_FEN) {
            sb.appendLine("[SetUp \"1\"]")
            sb.appendLine("[FEN \"$rootFen\"]")
        }
        sb.appendLine("[Result \"*\"]")
        sb.appendLine()

        val childrenMap = nodes.groupBy { it.parentId }
            .mapValues { (_, list) ->
                list.sortedWith(compareByDescending<ParsedPgnNode> { it.isMainline }.thenBy { it.sortOrder })
            }
        val moveTokens = mutableListOf<String>()
        appendPgnSequence(
            parentId = null,
            childrenMap = childrenMap,
            forceMoveNum = true,
            out = moveTokens,
        )
        moveTokens.add("*")
        sb.appendLine(moveTokens.joinToString(" "))
        return sb.toString()
    }

    private fun appendPgnSequence(
        parentId: String?,
        childrenMap: Map<String?, List<ParsedPgnNode>>,
        forceMoveNum: Boolean,
        out: MutableList<String>,
    ) {
        var curParent = parentId
        var needNum = forceMoveNum
        while (true) {
            val kids = childrenMap[curParent] ?: return
            if (kids.isEmpty()) return
            val main = kids.first()
            val moveNumber = (main.ply + 1) / 2
            val isWhiteMove = main.ply % 2 == 1
            if (isWhiteMove) {
                out.add("$moveNumber.")
            } else if (needNum) {
                out.add("$moveNumber...")
            }
            out.add(main.san)
            if (main.nag.isNotBlank()) out.add(main.nag)
            val commentStr = encodeCommentAndArrows(main.comment, main.arrows)
            if (commentStr.isNotBlank()) out.add("{$commentStr}")

            val variations = kids.drop(1)
            for (alt in variations) {
                val altTokens = mutableListOf<String>()
                val altMoveNum = (alt.ply + 1) / 2
                val altWhite = alt.ply % 2 == 1
                altTokens.add(if (altWhite) "$altMoveNum." else "$altMoveNum...")
                altTokens.add(alt.san)
                if (alt.nag.isNotBlank()) altTokens.add(alt.nag)
                val altComment = encodeCommentAndArrows(alt.comment, alt.arrows)
                if (altComment.isNotBlank()) altTokens.add("{$altComment}")
                appendPgnSequence(alt.id, childrenMap, forceMoveNum = false, out = altTokens)
                out.add("(${altTokens.joinToString(" ")})")
            }

            needNum = variations.isNotEmpty() || commentStr.isNotBlank()
            curParent = main.id
        }
    }

    private fun isSkipToken(token: String): Boolean {
        if (token in listOf("*", "1-0", "0-1", "1/2-1/2")) return true
        return Regex("^\\d+\\.{1,3}$").matches(token)
    }

    private fun splitInlineNag(token: String): Pair<String, String> {
        val suffixes = listOf("!!", "??", "!?", "?!", "!", "?")
        for (suf in suffixes) {
            if (token.endsWith(suf)) {
                val clean = token.removeSuffix(suf)
                return clean to (nagSymbolMap[suf] ?: "")
            }
        }
        return token to ""
    }

    private fun extractCommentAndArrows(raw: String): Pair<String, List<BoardArrow>> {
        val arrows = mutableListOf<BoardArrow>()
        val calRegex = Regex("\\[%cal\\s+([^\\]]+)\\]")
        val clean = calRegex.replace(raw) { match ->
            match.groupValues[1].split(',').forEach { item ->
                val trimmed = item.trim()
                if (trimmed.length >= 5) {
                    val role = when (trimmed[0].uppercaseChar()) {
                        'G' -> ArrowRole.SIDELINE
                        'R' -> ArrowRole.WARNING
                        'Y' -> ArrowRole.MAINLINE
                        else -> ArrowRole.USER
                    }
                    val from = trimmed.substring(1, 3)
                    val to = trimmed.substring(3, 5)
                    if (Square.fromAlgebraic(from) != null && Square.fromAlgebraic(to) != null) {
                        arrows.add(BoardArrow(from, to, role))
                    }
                }
            }
            ""
        }.trim()
        return clean to arrows
    }

    private fun encodeCommentAndArrows(comment: String, arrows: List<BoardArrow>): String {
        val parts = mutableListOf<String>()
        if (comment.isNotBlank()) parts.add(comment.trim())
        if (arrows.isNotEmpty()) {
            val encoded = arrows.joinToString(",") { arrow ->
                val prefix = when (arrow.role) {
                    ArrowRole.SIDELINE -> 'G'
                    ArrowRole.WARNING -> 'R'
                    ArrowRole.MAINLINE -> 'Y'
                    ArrowRole.USER -> 'B'
                }
                "$prefix${arrow.fromUci.take(2)}${arrow.toUci.take(2)}"
            }
            parts.add("[%cal $encoded]")
        }
        return parts.joinToString(" ")
    }

    private sealed interface PgnToken {
        data class Header(val key: String, val value: String) : PgnToken
        data class Comment(val text: String) : PgnToken
        data class Nag(val code: String) : PgnToken
        data object OpenVar : PgnToken
        data object CloseVar : PgnToken
        data class MoveText(val text: String) : PgnToken
    }

    private fun tokenize(input: String): List<PgnToken> {
        val tokens = mutableListOf<PgnToken>()
        var i = 0
        val n = input.length
        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch == '[' -> {
                    val end = input.indexOf(']', i + 1)
                    if (end < 0) {
                        i++
                    } else {
                        val content = input.substring(i + 1, end).trim()
                        val firstQuote = content.indexOf('"')
                        val lastQuote = content.lastIndexOf('"')
                        if (firstQuote > 0 && lastQuote > firstQuote) {
                            val key = content.substring(0, firstQuote).trim()
                            val value = content.substring(firstQuote + 1, lastQuote)
                            tokens.add(PgnToken.Header(key, value))
                        }
                        i = end + 1
                    }
                }
                ch == '{' -> {
                    val end = input.indexOf('}', i + 1)
                    if (end < 0) {
                        tokens.add(PgnToken.Comment(input.substring(i + 1).trim()))
                        i = n
                    } else {
                        tokens.add(PgnToken.Comment(input.substring(i + 1, end).trim()))
                        i = end + 1
                    }
                }
                ch == ';' -> {
                    val end = input.indexOf('\n', i + 1).let { if (it < 0) n else it }
                    tokens.add(PgnToken.Comment(input.substring(i + 1, end).trim()))
                    i = end + 1
                }
                ch == '(' -> {
                    tokens.add(PgnToken.OpenVar)
                    i++
                }
                ch == ')' -> {
                    tokens.add(PgnToken.CloseVar)
                    i++
                }
                ch == '$' -> {
                    var j = i + 1
                    while (j < n && input[j].isDigit()) j++
                    tokens.add(PgnToken.Nag(input.substring(i, j)))
                    i = j
                }
                else -> {
                    var j = i
                    while (j < n && !input[j].isWhitespace() && input[j] !in "{}()[]$;") j++
                    val raw = input.substring(i, j)
                    val dotStripped = raw.replace(Regex("^\\d+\\.{1,3}"), "")
                    if (dotStripped.isNotEmpty() && dotStripped != raw) {
                        tokens.add(PgnToken.MoveText(dotStripped))
                    } else if (raw.isNotEmpty()) {
                        tokens.add(PgnToken.MoveText(raw))
                    }
                    i = j
                }
            }
        }
        return tokens
    }
}
