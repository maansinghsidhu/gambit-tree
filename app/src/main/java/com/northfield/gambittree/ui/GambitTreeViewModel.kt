package com.northfield.gambittree.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.gambittree.data.ai.OpeningPlanAiService
import com.northfield.gambittree.data.ai.OpeningPlanInsight
import com.northfield.gambittree.data.billing.BillingState
import com.northfield.gambittree.data.billing.PlayBillingManager
import com.northfield.gambittree.data.cloud.CloudAccountState
import com.northfield.gambittree.data.cloud.CloudSyncService
import com.northfield.gambittree.data.export.PdfBookletExporter
import com.northfield.gambittree.data.local.GambitTreeDatabase
import com.northfield.gambittree.data.local.RepertoireBookEntity
import com.northfield.gambittree.data.local.ThemeMode
import com.northfield.gambittree.data.local.UserPreferences
import com.northfield.gambittree.data.local.UserPreferencesRepository
import com.northfield.gambittree.data.repository.RepertoireLimitExceededException
import com.northfield.gambittree.data.repository.RepertoireRepository
import com.northfield.gambittree.domain.ArrowRole
import com.northfield.gambittree.domain.BoardArrow
import com.northfield.gambittree.domain.BranchAccuracyStat
import com.northfield.gambittree.domain.ChessBoardEngine
import com.northfield.gambittree.domain.ChessMove
import com.northfield.gambittree.domain.ChessPosition
import com.northfield.gambittree.domain.DrillLine
import com.northfield.gambittree.domain.ExportSanitizer
import com.northfield.gambittree.domain.ParsedPgnNode
import com.northfield.gambittree.domain.PieceColor
import com.northfield.gambittree.domain.PieceType
import com.northfield.gambittree.domain.RepertoireTreeAnalyzer
import com.northfield.gambittree.domain.Sm2State
import com.northfield.gambittree.domain.Square
import com.northfield.gambittree.domain.TranspositionGroup
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class WorkspaceMode {
    TREE,
    DRILL,
    MATRIX,
}

data class DrillSessionState(
    val activeLine: DrillLine? = null,
    val stepIndex: Int = 0,
    val mistakeCount: Int = 0,
    val isLineComplete: Boolean = false,
    val hintActive: Boolean = false,
    val dueLinesCount: Int = 0,
    val completedTodayCount: Int = 0,
    val lastGradeMessage: String? = null,
    val errorMoveFlash: String? = null,
)

data class GambitTreeUiState(
    val isLoaded: Boolean = false,
    val books: List<RepertoireBookEntity> = emptyList(),
    val selectedBook: RepertoireBookEntity? = null,
    val nodes: List<ParsedPgnNode> = emptyList(),
    val srsStats: Map<String, Sm2State> = emptyMap(),
    val selectedNodeId: String? = null,
    val collapsedNodeIds: Set<String> = emptySet(),
    val workspaceMode: WorkspaceMode = WorkspaceMode.TREE,
    val showGraphCanvas: Boolean = true,
    val isFlipped: Boolean = false,
    val isArrowDrawMode: Boolean = false,
    val selectedSquare: Square? = null,
    val legalTargets: Set<Square> = emptySet(),
    val currentPosition: ChessPosition = ChessPosition.starting(),
    val lastMoveFrom: Square? = null,
    val lastMoveTo: Square? = null,
    val activeArrows: List<BoardArrow> = emptyList(),
    val transpositions: List<TranspositionGroup> = emptyList(),
    val branchStats: List<BranchAccuracyStat> = emptyList(),
    val drillSession: DrillSessionState = DrillSessionState(),
    val aiInsight: OpeningPlanInsight? = null,
    val isLoadingAi: Boolean = false,
    val billingState: BillingState = BillingState(),
    val cloudState: CloudAccountState = CloudAccountState(),
    val userPrefs: UserPreferences = UserPreferences(),
    val showBookSwitcher: Boolean = false,
    val showNewBookDialog: Boolean = false,
    val showImportPgnSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val pendingImportPgnText: String = "",
    val snackbarMessage: String? = null,
    val pendingShareIntent: Intent? = null,
)

private data class LocalWorkspaceState(
    val selectedBookId: String? = null,
    val selectedNodeId: String? = null,
    val collapsedIds: Set<String> = emptySet(),
    val workspaceMode: WorkspaceMode = WorkspaceMode.TREE,
    val showGraphCanvas: Boolean = true,
    val isFlippedOverride: Boolean? = null,
    val isArrowDrawMode: Boolean = false,
    val selectedSquare: Square? = null,
    val drillSession: DrillSessionState = DrillSessionState(),
    val aiInsight: OpeningPlanInsight? = null,
    val isLoadingAi: Boolean = false,
    val showBookSwitcher: Boolean = false,
    val showNewBookDialog: Boolean = false,
    val showImportPgnSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val pendingImportPgnText: String = "",
    val snackbarMessage: String? = null,
    val pendingShareIntent: Intent? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class GambitTreeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = GambitTreeDatabase.getInstance(application)
    private val prefsRepo = UserPreferencesRepository(application)
    private val repertoireRepo = RepertoireRepository(db)
    private val billingManager = PlayBillingManager(application, prefsRepo)
    private val aiService = OpeningPlanAiService(application, db.aiPlanCacheDao())
    private val cloudService = CloudSyncService(application, repertoireRepo, prefsRepo)

    private val localState = MutableStateFlow(LocalWorkspaceState())

    private val booksFlow = repertoireRepo.observeBooks()
    private val activeBookIdFlow = combine(
        booksFlow,
        localState,
        prefsRepo.preferencesFlow,
    ) { books, local, prefs ->
        local.selectedBookId?.takeIf { id -> books.any { it.id == id } }
            ?: prefs.lastSelectedBookId.takeIf { id -> books.any { it.id == id } }
            ?: books.firstOrNull()?.id
    }

    private val nodesFlow = activeBookIdFlow.flatMapLatest { bookId ->
        if (bookId == null) flowOf(emptyList()) else repertoireRepo.observeNodes(bookId)
    }

    private val srsFlow = activeBookIdFlow.flatMapLatest { bookId ->
        if (bookId == null) flowOf(emptyMap()) else repertoireRepo.observeSrsStats(bookId)
    }

    private val repoCombineFlow = combine(
        booksFlow,
        activeBookIdFlow,
        nodesFlow,
        srsFlow,
    ) { books, activeBookId, nodes, srs ->
        RepoSnapshot(books, activeBookId, nodes, srs)
    }

    private val platformCombineFlow = combine(
        billingManager.billingState,
        cloudService.accountState,
        prefsRepo.preferencesFlow,
    ) { billing, cloud, prefs ->
        PlatformSnapshot(billing, cloud, prefs)
    }

    val uiState: StateFlow<GambitTreeUiState> = combine(
        repoCombineFlow,
        platformCombineFlow,
        localState,
    ) { repo, platform, local ->
        buildUiState(repo, platform, local)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GambitTreeUiState(),
    )

    init {
        billingManager.startConnection()
        viewModelScope.launch {
            repertoireRepo.ensureSeeded()
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.shutdown()
    }

    fun onResumeLifecycle() {
        billingManager.onResumeReconcile()
    }

    fun handleIncomingAction(action: String?, sharedPgnText: String?) {
        when (action) {
            ACTION_START_DRILL -> setWorkspaceMode(WorkspaceMode.DRILL)
            ACTION_IMPORT_PGN -> {
                localState.value = localState.value.copy(
                    showImportPgnSheet = true,
                    pendingImportPgnText = sharedPgnText.orEmpty(),
                )
            }
            else -> if (!sharedPgnText.isNullOrBlank()) {
                localState.value = localState.value.copy(
                    showImportPgnSheet = true,
                    pendingImportPgnText = sharedPgnText,
                )
            }
        }
    }

    private fun buildUiState(
        repo: RepoSnapshot,
        platform: PlatformSnapshot,
        local: LocalWorkspaceState,
    ): GambitTreeUiState {
        val selectedBook = repo.books.firstOrNull { it.id == repo.activeBookId }
        val perspective = selectedBook?.let {
            runCatching { PieceColor.valueOf(it.perspective) }.getOrDefault(PieceColor.WHITE)
        } ?: PieceColor.WHITE
        val nodes = repo.nodes
        val nodesById = nodes.associateBy { it.id }

        val effectiveSelectedNodeId = when {
            local.workspaceMode == WorkspaceMode.DRILL -> {
                val line = local.drillSession.activeLine
                val idx = local.drillSession.stepIndex
                if (line != null && idx in 1..line.path.size) line.path[idx - 1].id else null
            }
            local.selectedNodeId != null && local.selectedNodeId in nodesById -> local.selectedNodeId
            else -> nodes.firstOrNull { it.isMainline }?.id ?: nodes.firstOrNull()?.id
        }

        val activeNode = effectiveSelectedNodeId?.let { nodesById[it] }
        val rootPos = selectedBook?.let {
            runCatching { ChessPosition.fromFen(it.rootFen) }.getOrDefault(ChessPosition.starting())
        } ?: ChessPosition.starting()

        val position = if (local.workspaceMode == WorkspaceMode.DRILL) {
            val line = local.drillSession.activeLine
            val step = local.drillSession.stepIndex
            if (line != null && step > 0 && step <= line.path.size) {
                runCatching { ChessPosition.fromFen(line.path[step - 1].fen) }.getOrDefault(rootPos)
            } else {
                rootPos
            }
        } else {
            activeNode?.let {
                runCatching { ChessPosition.fromFen(it.fen) }.getOrDefault(rootPos)
            } ?: rootPos
        }

        val lastMove = activeNode?.let { ChessMove.fromUci(it.uci) }
        val legalTargets = local.selectedSquare?.let { sq ->
            ChessBoardEngine.legalMoves(position)
                .filter { it.from == sq }
                .map { it.to }
                .toSet()
        } ?: emptySet()

        val transpositions = RepertoireTreeAnalyzer.findTranspositions(nodes)
        val branchStats = RepertoireTreeAnalyzer.computeBranchAccuracy(nodes, repo.srs)
        val drillLines = RepertoireTreeAnalyzer.extractDrillLines(
            perspective = perspective,
            nodes = nodes,
            srsMap = repo.srs,
            nowMs = System.currentTimeMillis(),
        )
        val dueCount = drillLines.count { it.isDue }
        val syncedDrill = if (local.workspaceMode == WorkspaceMode.DRILL &&
            local.drillSession.activeLine == null &&
            drillLines.isNotEmpty()
        ) {
            advanceOpponentTurn(drillLines.first(), 0, perspective, local.drillSession.copy(dueLinesCount = dueCount))
        } else {
            local.drillSession.copy(dueLinesCount = dueCount)
        }

        return GambitTreeUiState(
            isLoaded = true,
            books = repo.books,
            selectedBook = selectedBook,
            nodes = nodes,
            srsStats = repo.srs,
            selectedNodeId = effectiveSelectedNodeId,
            collapsedNodeIds = local.collapsedIds,
            workspaceMode = local.workspaceMode,
            showGraphCanvas = local.showGraphCanvas,
            isFlipped = local.isFlippedOverride ?: (perspective == PieceColor.BLACK),
            isArrowDrawMode = local.isArrowDrawMode,
            selectedSquare = local.selectedSquare,
            legalTargets = legalTargets,
            currentPosition = position,
            lastMoveFrom = lastMove?.from,
            lastMoveTo = lastMove?.to,
            activeArrows = if (local.workspaceMode == WorkspaceMode.DRILL) {
                drillHintArrows(syncedDrill)
            } else {
                activeNode?.arrows.orEmpty()
            },
            transpositions = transpositions,
            branchStats = branchStats,
            drillSession = syncedDrill,
            aiInsight = local.aiInsight,
            isLoadingAi = local.isLoadingAi,
            billingState = platform.billing,
            cloudState = platform.cloud,
            userPrefs = platform.prefs,
            showBookSwitcher = local.showBookSwitcher,
            showNewBookDialog = local.showNewBookDialog,
            showImportPgnSheet = local.showImportPgnSheet,
            showExportSheet = local.showExportSheet,
            showPaywallSheet = local.showPaywallSheet,
            showSettingsSheet = local.showSettingsSheet,
            pendingImportPgnText = local.pendingImportPgnText,
            snackbarMessage = local.snackbarMessage,
            pendingShareIntent = local.pendingShareIntent,
        )
    }

    fun selectBook(bookId: String) {
        viewModelScope.launch {
            prefsRepo.setLastSelectedBookId(bookId)
        }
        localState.value = localState.value.copy(
            selectedBookId = bookId,
            selectedNodeId = null,
            selectedSquare = null,
            isFlippedOverride = null,
            aiInsight = null,
            drillSession = DrillSessionState(),
            showBookSwitcher = false,
        )
    }

    fun setWorkspaceMode(mode: WorkspaceMode) {
        val current = uiState.value
        var nextDrill = localState.value.drillSession
        if (mode == WorkspaceMode.DRILL) {
            val perspective = current.selectedBook?.let {
                runCatching { PieceColor.valueOf(it.perspective) }.getOrDefault(PieceColor.WHITE)
            } ?: PieceColor.WHITE
            val lines = RepertoireTreeAnalyzer.extractDrillLines(
                perspective,
                current.nodes,
                current.srsStats,
                System.currentTimeMillis(),
            )
            nextDrill = if (lines.isNotEmpty()) {
                advanceOpponentTurn(
                    line = lines.first(),
                    startStep = 0,
                    perspective = perspective,
                    base = DrillSessionState(
                        dueLinesCount = lines.count { it.isDue },
                        completedTodayCount = localState.value.drillSession.completedTodayCount,
                    ),
                )
            } else {
                DrillSessionState()
            }
        }
        localState.value = localState.value.copy(
            workspaceMode = mode,
            selectedSquare = null,
            isArrowDrawMode = false,
            drillSession = nextDrill,
        )
    }

    fun toggleBoardFlip() {
        val cur = uiState.value.isFlipped
        localState.value = localState.value.copy(isFlippedOverride = !cur)
    }

    fun toggleArrowDrawMode() {
        localState.value = localState.value.copy(
            isArrowDrawMode = !localState.value.isArrowDrawMode,
            selectedSquare = null,
        )
    }

    fun toggleGraphCanvas() {
        localState.value = localState.value.copy(showGraphCanvas = !localState.value.showGraphCanvas)
    }

    fun selectNode(nodeId: String?) {
        localState.value = localState.value.copy(
            selectedNodeId = nodeId,
            selectedSquare = null,
            aiInsight = null,
        )
    }

    fun stepBack() {
        val curId = uiState.value.selectedNodeId ?: return
        val curNode = uiState.value.nodes.firstOrNull { it.id == curId }
        localState.value = localState.value.copy(
            selectedNodeId = curNode?.parentId,
            selectedSquare = null,
            aiInsight = null,
        )
    }

    fun stepForward() {
        val state = uiState.value
        val curId = state.selectedNodeId
        val children = state.nodes.filter { it.parentId == curId }
        val next = children.firstOrNull { it.isMainline } ?: children.firstOrNull() ?: return
        selectNode(next.id)
    }

    fun goToStart() {
        selectNode(null)
    }

    fun goToEnd() {
        val nodes = uiState.value.nodes
        var curId = uiState.value.selectedNodeId
        var guard = 0
        while (guard < 200) {
            val kids = nodes.filter { it.parentId == curId }
            val next = kids.firstOrNull { it.isMainline } ?: kids.firstOrNull() ?: break
            curId = next.id
            guard++
        }
        selectNode(curId)
    }

    fun toggleCollapseNode(nodeId: String) {
        val next = localState.value.collapsedIds.toMutableSet()
        if (!next.add(nodeId)) next.remove(nodeId)
        localState.value = localState.value.copy(collapsedIds = next)
    }

    fun onSquareTap(square: Square) {
        val state = uiState.value
        if (state.isArrowDrawMode && state.workspaceMode == WorkspaceMode.TREE) {
            val prev = state.selectedSquare
            if (prev == null) {
                localState.value = localState.value.copy(selectedSquare = square)
            } else if (prev == square) {
                localState.value = localState.value.copy(selectedSquare = null)
            } else {
                onBoardDragAction(prev, square)
            }
            return
        }

        val currentPos = state.currentPosition
        val selected = state.selectedSquare
        if (selected != null && square in state.legalTargets) {
            attemptBoardMove(selected, square)
            return
        }
        val tappedPiece = currentPos.pieceAt(square)
        if (tappedPiece != null && tappedPiece.color == currentPos.turn) {
            localState.value = localState.value.copy(
                selectedSquare = if (selected == square) null else square,
            )
        } else {
            localState.value = localState.value.copy(selectedSquare = null)
        }
    }

    fun onBoardDragAction(from: Square, to: Square) {
        val state = uiState.value
        if (state.isArrowDrawMode && state.workspaceMode == WorkspaceMode.TREE) {
            val nodeId = state.selectedNodeId ?: return
            viewModelScope.launch {
                repertoireRepo.toggleArrow(nodeId, from.algebraic, to.algebraic, ArrowRole.USER)
                localState.value = localState.value.copy(selectedSquare = null)
            }
            return
        }
        attemptBoardMove(from, to)
    }

    private fun attemptBoardMove(from: Square, to: Square) {
        val state = uiState.value
        val legal = ChessBoardEngine.legalMoves(state.currentPosition)
        val matching = legal.filter { it.from == from && it.to == to }
        if (matching.isEmpty()) {
            localState.value = localState.value.copy(selectedSquare = null)
            return
        }
        val move = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()

        if (state.workspaceMode == WorkspaceMode.DRILL) {
            handleDrillMove(move)
            return
        }

        val bookId = state.selectedBook?.id ?: return
        viewModelScope.launch {
            val saved = repertoireRepo.appendOrSelectMove(
                bookId = bookId,
                parentId = state.selectedNodeId,
                currentPosition = state.currentPosition,
                move = move,
            )
            localState.value = localState.value.copy(
                selectedNodeId = saved.id,
                selectedSquare = null,
                aiInsight = null,
            )
        }
    }

    private fun handleDrillMove(move: ChessMove) {
        val state = uiState.value
        val session = state.drillSession
        val line = session.activeLine ?: return
        if (session.isLineComplete || session.stepIndex >= line.path.size) return

        val expectedNode = line.path[session.stepIndex]
        val matchingSibling = state.nodes.firstOrNull {
            it.parentId == expectedNode.parentId && it.uci == move.uci
        }

        if (expectedNode.uci == move.uci || matchingSibling != null) {
            val perspective = state.selectedBook?.let {
                runCatching { PieceColor.valueOf(it.perspective) }.getOrDefault(PieceColor.WHITE)
            } ?: PieceColor.WHITE

            val activeLine = if (matchingSibling != null && matchingSibling.id != expectedNode.id) {
                val allLines = RepertoireTreeAnalyzer.extractDrillLines(
                    perspective,
                    state.nodes,
                    state.srsStats,
                    System.currentTimeMillis(),
                )
                allLines.firstOrNull { l -> l.path.any { it.id == matchingSibling.id } } ?: line
            } else {
                line
            }

            val nextSession = advanceOpponentTurn(
                line = activeLine,
                startStep = session.stepIndex + 1,
                perspective = perspective,
                base = session.copy(
                    hintActive = false,
                    errorMoveFlash = null,
                    lastGradeMessage = null,
                ),
            )
            localState.value = localState.value.copy(
                selectedSquare = null,
                drillSession = nextSession,
            )
        } else {
            localState.value = localState.value.copy(
                selectedSquare = null,
                drillSession = session.copy(
                    mistakeCount = session.mistakeCount + 1,
                    errorMoveFlash = "${move.uci} — not in repertoire",
                ),
            )
        }
    }

    private fun advanceOpponentTurn(
        line: DrillLine,
        startStep: Int,
        perspective: PieceColor,
        base: DrillSessionState,
    ): DrillSessionState {
        var step = startStep
        val targetParity = if (perspective == PieceColor.WHITE) 1 else 0
        while (step < line.path.size && line.path[step].ply % 2 != targetParity) {
            step++
        }
        val complete = step >= line.path.size
        return base.copy(
            activeLine = line,
            stepIndex = step,
            isLineComplete = complete,
        )
    }

    private fun drillHintArrows(drill: DrillSessionState): List<BoardArrow> {
        if (!drill.hintActive) return emptyList()
        val expectedNode = drill.activeLine?.path?.getOrNull(drill.stepIndex) ?: return emptyList()
        val expectedMove = ChessMove.fromUci(expectedNode.uci) ?: return emptyList()
        return listOf(BoardArrow(expectedMove.from.algebraic, expectedMove.to.algebraic, ArrowRole.SIDELINE))
    }

    fun showDrillHint() {
        val session = uiState.value.drillSession
        val line = session.activeLine ?: return
        if (session.stepIndex >= line.path.size) return
        localState.value = localState.value.copy(
            selectedSquare = null,
            drillSession = session.copy(hintActive = true),
        )
    }

    fun gradeCurrentDrill(quality: Int) {
        val state = uiState.value
        val book = state.selectedBook ?: return
        val line = state.drillSession.activeLine ?: return
        val perspective = runCatching { PieceColor.valueOf(book.perspective) }
            .getOrDefault(PieceColor.WHITE)
        val parity = if (perspective == PieceColor.WHITE) 1 else 0
        val playerNodeIds = line.path.filter { it.ply % 2 == parity }.map { it.id }

        viewModelScope.launch {
            repertoireRepo.gradeNodes(book.id, playerNodeIds, quality)
            val now = System.currentTimeMillis()
            prefsRepo.recordDrillDay(now)

            val refreshedStats = state.srsStats.toMutableMap()
            val lines = RepertoireTreeAnalyzer.extractDrillLines(
                perspective,
                state.nodes,
                refreshedStats,
                now,
            ).filter { it.leafNodeId != line.leafNodeId }
            val nextLine = lines.firstOrNull() ?: line
            val dueRemaining = lines.count { it.isDue } + if (quality < 3) 1 else 0
            val nextDrill = advanceOpponentTurn(
                line = nextLine,
                startStep = 0,
                perspective = perspective,
                base = DrillSessionState(
                    dueLinesCount = dueRemaining,
                    completedTodayCount = state.drillSession.completedTodayCount + 1,
                    lastGradeMessage = "SM-2 updated (${nextLine.path.lastOrNull()?.san ?: "Line"}).",
                ),
            )
            localState.value = localState.value.copy(
                selectedSquare = null,
                drillSession = nextDrill,
            )
        }
    }

    fun saveNodeAnnotation(comment: String, nag: String) {
        val node = uiState.value.nodes.firstOrNull { it.id == uiState.value.selectedNodeId } ?: return
        viewModelScope.launch {
            repertoireRepo.updateAnnotation(node.id, comment, nag, node.arrows)
            localState.value = localState.value.copy(snackbarMessage = "Novelty note saved.")
        }
    }

    fun promoteSelectedVariation() {
        val nodeId = uiState.value.selectedNodeId ?: return
        viewModelScope.launch {
            repertoireRepo.promoteVariation(nodeId)
            localState.value = localState.value.copy(snackbarMessage = "Promoted to mainline.")
        }
    }

    fun deleteSelectedBranch() {
        val nodeId = uiState.value.selectedNodeId ?: return
        viewModelScope.launch {
            val parent = repertoireRepo.deleteBranch(nodeId)
            localState.value = localState.value.copy(
                selectedNodeId = parent,
                snackbarMessage = "Branch deleted.",
            )
        }
    }

    fun requestAiOpeningPlan() {
        val state = uiState.value
        if (!state.billingState.isPro) {
            localState.value = localState.value.copy(showPaywallSheet = true)
            return
        }
        val book = state.selectedBook ?: return
        val perspective = runCatching { PieceColor.valueOf(book.perspective) }
            .getOrDefault(PieceColor.WHITE)
        val branchPgn = state.selectedNodeId?.let { id ->
            val path = RepertoireTreeAnalyzer.buildLineToNode(id, state.nodes.associateBy { it.id })
            path.joinToString(" ") { n ->
                val num = (n.ply + 1) / 2
                if (n.ply % 2 == 1) "$num.${n.san}" else n.san
            }
        } ?: ""

        localState.value = localState.value.copy(isLoadingAi = true)
        viewModelScope.launch {
            val insight = aiService.analyzePosition(
                fen = state.currentPosition.toFen(),
                branchPgn = branchPgn,
                perspective = perspective,
            )
            localState.value = localState.value.copy(
                aiInsight = insight,
                isLoadingAi = false,
            )
        }
    }

    fun createNewBook(title: String, perspective: PieceColor, ecoCode: String) {
        val isPro = uiState.value.billingState.isPro
        viewModelScope.launch {
            runCatching {
                repertoireRepo.createBook(title, perspective, ecoCode, isPro)
            }.onSuccess { book ->
                prefsRepo.setLastSelectedBookId(book.id)
                localState.value = localState.value.copy(
                    selectedBookId = book.id,
                    selectedNodeId = null,
                    showNewBookDialog = false,
                    showBookSwitcher = false,
                    snackbarMessage = "Created ${book.title}",
                )
            }.onFailure { err ->
                if (err is RepertoireLimitExceededException) {
                    localState.value = localState.value.copy(
                        showNewBookDialog = false,
                        showPaywallSheet = true,
                        snackbarMessage = "Free tier allows 1 White & 1 Black book. Upgrade for unlimited books.",
                    )
                } else {
                    localState.value = localState.value.copy(
                        snackbarMessage = err.localizedMessage ?: "Failed to create book.",
                    )
                }
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            repertoireRepo.deleteBook(bookId)
            localState.value = localState.value.copy(
                selectedBookId = null,
                selectedNodeId = null,
                snackbarMessage = "Repertoire removed.",
            )
        }
    }

    fun importPgnText(rawPgn: String, mergeIntoActive: Boolean) {
        val state = uiState.value
        val targetId = if (mergeIntoActive) state.selectedBook?.id else null
        viewModelScope.launch {
            runCatching {
                repertoireRepo.importPgn(
                    rawPgn = rawPgn,
                    targetBookId = targetId,
                    isPro = state.billingState.isPro,
                )
            }.onSuccess { bookId ->
                prefsRepo.setLastSelectedBookId(bookId)
                localState.value = localState.value.copy(
                    selectedBookId = bookId,
                    selectedNodeId = null,
                    showImportPgnSheet = false,
                    pendingImportPgnText = "",
                    snackbarMessage = "PGN imported into repertoire tree.",
                )
            }.onFailure { err ->
                localState.value = localState.value.copy(
                    snackbarMessage = err.localizedMessage ?: "Could not parse PGN.",
                )
            }
        }
    }

    fun exportPgnShare() {
        val book = uiState.value.selectedBook ?: return
        viewModelScope.launch {
            val pgn = repertoireRepo.exportBookPgn(book.id)
            val file = withContext(Dispatchers.IO) {
                val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
                File(dir, "${book.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}.pgn").apply {
                    writeText(pgn, Charsets.UTF_8)
                }
            }
            val intent = PdfBookletExporter.buildShareFileIntent(
                getApplication(),
                file,
                "application/x-chess-pgn",
                "Export PGN Repertoire",
            )
            localState.value = localState.value.copy(
                showExportSheet = false,
                pendingShareIntent = intent,
            )
        }
    }

    fun exportCsvShare() {
        val state = uiState.value
        val book = state.selectedBook ?: return
        viewModelScope.launch {
            val csv = ExportSanitizer.buildCsvReport(book.title, state.nodes)
            val file = withContext(Dispatchers.IO) {
                val dir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
                File(dir, "${book.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28)}.csv").apply {
                    writeText(csv, Charsets.UTF_8)
                }
            }
            val intent = PdfBookletExporter.buildShareFileIntent(
                getApplication(),
                file,
                "text/csv",
                "Export Repertoire CSV",
            )
            localState.value = localState.value.copy(
                showExportSheet = false,
                pendingShareIntent = intent,
            )
        }
    }

    fun exportPdfBookletShare() {
        val state = uiState.value
        if (!state.billingState.isPro) {
            localState.value = localState.value.copy(showExportSheet = false, showPaywallSheet = true)
            return
        }
        val book = state.selectedBook ?: return
        viewModelScope.launch {
            val file = PdfBookletExporter.exportPdfBooklet(getApplication(), book, state.nodes)
            val intent = PdfBookletExporter.buildShareFileIntent(
                getApplication(),
                file,
                "application/pdf",
                "Share Study Booklet PDF",
            )
            localState.value = localState.value.copy(
                showExportSheet = false,
                pendingShareIntent = intent,
            )
        }
    }

    fun exportBatchZipShare() {
        val state = uiState.value
        if (!state.billingState.isPro) {
            localState.value = localState.value.copy(showExportSheet = false, showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            val (books, nodes, _) = repertoireRepo.getAllForBackup()
            val pairs = books.map { b ->
                val bNodes = nodes.filter { it.bookId == b.id }.map {
                    ParsedPgnNode(
                        id = it.id,
                        parentId = it.parentId,
                        ply = it.ply,
                        uci = it.uci,
                        san = it.san,
                        fen = it.fen,
                        zobristHash = it.zobristHash,
                        comment = it.comment,
                        nag = it.nag,
                        isMainline = it.isMainline,
                        sortOrder = it.sortOrder,
                    )
                }
                b to bNodes
            }
            val zip = PdfBookletExporter.exportBatchZip(getApplication(), pairs)
            val intent = PdfBookletExporter.buildShareFileIntent(
                getApplication(),
                zip,
                "application/zip",
                "Export Batch PGN ZIP",
            )
            localState.value = localState.value.copy(
                showExportSheet = false,
                pendingShareIntent = intent,
            )
        }
    }

    fun consumeShareIntent() {
        localState.value = localState.value.copy(pendingShareIntent = null)
    }

    fun consumeSnackbar() {
        localState.value = localState.value.copy(snackbarMessage = null)
        billingManager.clearStatusMessage()
    }

    fun setSheetVisibility(
        bookSwitcher: Boolean = localState.value.showBookSwitcher,
        newBook: Boolean = localState.value.showNewBookDialog,
        importPgn: Boolean = localState.value.showImportPgnSheet,
        export: Boolean = localState.value.showExportSheet,
        paywall: Boolean = localState.value.showPaywallSheet,
        settings: Boolean = localState.value.showSettingsSheet,
    ) {
        localState.value = localState.value.copy(
            showBookSwitcher = bookSwitcher,
            showNewBookDialog = newBook,
            showImportPgnSheet = importPgn,
            showExportSheet = export,
            showPaywallSheet = paywall,
            showSettingsSheet = settings,
        )
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingManager.setDebugPreview(enabled)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun setShowCoordinates(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowCoordinates(show) }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudService.signInWithGoogle(activity) }
    }

    fun signOutCloud() {
        cloudService.signOut()
    }

    fun syncCloudUp() {
        if (!uiState.value.billingState.isPro) {
            localState.value = localState.value.copy(showSettingsSheet = false, showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            val res = cloudService.syncUp()
            localState.value = localState.value.copy(
                snackbarMessage = res.fold(
                    onSuccess = { "Synced $it repertoire books to cloud." },
                    onFailure = { it.localizedMessage ?: "Cloud backup failed." },
                ),
            )
        }
    }

    fun syncCloudDown() {
        if (!uiState.value.billingState.isPro) {
            localState.value = localState.value.copy(showSettingsSheet = false, showPaywallSheet = true)
            return
        }
        viewModelScope.launch {
            val res = cloudService.syncDown()
            localState.value = localState.value.copy(
                snackbarMessage = res.fold(
                    onSuccess = { "Restored $it repertoire books from cloud." },
                    onFailure = { it.localizedMessage ?: "Cloud restore failed." },
                ),
            )
        }
    }

    private data class RepoSnapshot(
        val books: List<RepertoireBookEntity>,
        val activeBookId: String?,
        val nodes: List<ParsedPgnNode>,
        val srs: Map<String, Sm2State>,
    )

    private data class PlatformSnapshot(
        val billing: BillingState,
        val cloud: CloudAccountState,
        val prefs: UserPreferences,
    )

    companion object {
        const val ACTION_START_DRILL = "com.northfield.gambittree.ACTION_START_DRILL"
        const val ACTION_IMPORT_PGN = "com.northfield.gambittree.ACTION_IMPORT_PGN"
    }
}
