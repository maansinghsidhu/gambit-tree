package com.northfield.gambittree.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.gambittree.BuildConfig
import com.northfield.gambittree.data.local.RepertoireBookEntity
import com.northfield.gambittree.data.local.RepertoireNodeEntity
import com.northfield.gambittree.data.local.SrsReviewStatEntity
import com.northfield.gambittree.data.local.UserPreferences
import com.northfield.gambittree.data.local.UserPreferencesRepository
import com.northfield.gambittree.data.repository.RepertoireRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncService(
    private val context: Context,
    private val repertoireRepo: RepertoireRepository,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val stateFlow = MutableStateFlow(readInitialState())
    val accountState: StateFlow<CloudAccountState> = stateFlow

    private fun isConfigured(): Boolean = FirebaseApp.getApps(appContext).isNotEmpty()

    private fun authInstance(): FirebaseAuth? {
        if (!isConfigured()) return null
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun firestoreInstance(): FirebaseFirestore? {
        if (!isConfigured()) return null
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }

    private fun readInitialState(): CloudAccountState {
        val auth = authInstance()
        val user = auth?.currentUser
        return CloudAccountState(
            isFirebaseConfigured = isConfigured(),
            signedInUid = user?.uid,
            displayName = user?.displayName,
            email = user?.email,
        )
    }

    suspend fun signInWithGoogle(activity: Activity) {
        val auth = authInstance()
        if (auth == null) {
            stateFlow.value = stateFlow.value.copy(
                statusMessage = "Cloud sync unavailable in offline preview build.",
            )
            return
        }
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (webClientIdRes == 0) {
            stateFlow.value = stateFlow.value.copy(
                statusMessage = "Missing OAuth Web Client ID configuration.",
            )
            return
        }
        val webClientId = appContext.getString(webClientIdRes)
        stateFlow.value = stateFlow.value.copy(isSyncing = true, statusMessage = null)
        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
        }.onSuccess { authResult ->
            val user = authResult.user
            stateFlow.value = stateFlow.value.copy(
                signedInUid = user?.uid,
                displayName = user?.displayName,
                email = user?.email,
                isSyncing = false,
                statusMessage = "Signed in as ${user?.email ?: user?.uid}",
            )
        }.onFailure { err ->
            stateFlow.value = stateFlow.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Sign-in canceled or failed.",
            )
        }
    }

    fun signOut() {
        authInstance()?.signOut()
        stateFlow.value = stateFlow.value.copy(
            signedInUid = null,
            displayName = null,
            email = null,
            statusMessage = "Signed out.",
        )
    }

    suspend fun syncUp(): Result<Int> = withContext(Dispatchers.IO) {
        val auth = authInstance()
        val db = firestoreInstance()
        val uid = auth?.currentUser?.uid
        if (db == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to sync to cloud."))
        }
        stateFlow.value = stateFlow.value.copy(isSyncing = true, statusMessage = null)
        return@withContext runCatching {
            val (books, nodes, stats) = repertoireRepo.getAllForBackup()
            val prefs = prefsRepo.getSnapshot()
            val userRoot = db.collection("users").document(uid)

            val now = System.currentTimeMillis()
            val writes = buildList {
                books.forEach { b ->
                    val ref = userRoot.collection("records").document("repertoires")
                        .collection("items").document(b.id)
                    add(ref to b.toMap())
                }
                nodes.take(400).forEach { n ->
                    val ref = userRoot.collection("records").document("pgn_nodes")
                        .collection("items").document(n.id)
                    add(ref to n.toMap())
                }
                stats.take(400).forEach { s ->
                    val ref = userRoot.collection("records").document("srs_review_stats")
                        .collection("items").document(s.nodeId)
                    add(ref to s.toMap())
                }
                add(userRoot.collection("preferences").document("app") to prefs.toMap())
                add(
                    userRoot.collection("backups").document("latest") to mapOf(
                        "updatedAtMs" to now,
                        "bookCount" to books.size,
                        "nodeCount" to nodes.size,
                    ),
                )
            }
            for (chunk in writes.chunked(450)) {
                val batch = db.batch()
                chunk.forEach { (ref, payload) -> batch.set(ref, payload) }
                batch.commit().await()
            }
            prefsRepo.setLastCloudSyncMs(now)
            stateFlow.value = stateFlow.value.copy(
                isSyncing = false,
                statusMessage = "Backed up ${books.size} books & ${nodes.size} moves.",
            )
            books.size
        }.onFailure { err ->
            stateFlow.value = stateFlow.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Cloud backup failed.",
            )
        }
    }

    suspend fun syncDown(): Result<Int> = withContext(Dispatchers.IO) {
        val auth = authInstance()
        val db = firestoreInstance()
        val uid = auth?.currentUser?.uid
        if (db == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to restore from cloud."))
        }
        stateFlow.value = stateFlow.value.copy(isSyncing = true, statusMessage = null)
        return@withContext runCatching {
            val userRoot = db.collection("users").document(uid)
            val booksSnap = userRoot.collection("records").document("repertoires")
                .collection("items").get().await()
            val nodesSnap = userRoot.collection("records").document("pgn_nodes")
                .collection("items").get().await()
            val statsSnap = userRoot.collection("records").document("srs_review_stats")
                .collection("items").get().await()

            val books = booksSnap.documents.mapNotNull { doc -> doc.toBookEntity() }
            val nodes = nodesSnap.documents.mapNotNull { doc -> doc.toNodeEntity() }
            val stats = statsSnap.documents.mapNotNull { doc -> doc.toSrsEntity() }
            repertoireRepo.restoreFromBackup(books, nodes, stats)
            stateFlow.value = stateFlow.value.copy(
                isSyncing = false,
                statusMessage = "Restored ${books.size} books from cloud.",
            )
            books.size
        }.onFailure { err ->
            stateFlow.value = stateFlow.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Cloud restore failed.",
            )
        }
    }

    private fun RepertoireBookEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "perspective" to perspective,
        "ecoCode" to ecoCode,
        "description" to description,
        "rootFen" to rootFen,
        "createdAtMs" to createdAtMs,
        "updatedAtMs" to updatedAtMs,
    )

    private fun RepertoireNodeEntity.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "bookId" to bookId,
        "parentId" to (parentId ?: ""),
        "ply" to ply,
        "uci" to uci,
        "san" to san,
        "fen" to fen,
        "zobristHash" to zobristHash,
        "comment" to comment,
        "nag" to nag,
        "arrowsJson" to arrowsJson,
        "isMainline" to isMainline,
        "sortOrder" to sortOrder,
    )

    private fun SrsReviewStatEntity.toMap(): Map<String, Any> = mapOf(
        "nodeId" to nodeId,
        "bookId" to bookId,
        "repetitions" to repetitions,
        "intervalDays" to intervalDays,
        "easeFactor" to easeFactor,
        "lastReviewedAtMs" to lastReviewedAtMs,
        "nextReviewAtMs" to nextReviewAtMs,
        "correctCount" to correctCount,
        "attemptCount" to attemptCount,
    )

    private fun UserPreferences.toMap(): Map<String, Any> = mapOf(
        "useDynamicColor" to useDynamicColor,
        "themeMode" to themeMode.name,
        "showCoordinates" to showCoordinates,
        "dailyStreak" to dailyStreak,
    )

    private fun com.google.firebase.firestore.DocumentSnapshot.toBookEntity(): RepertoireBookEntity? {
        val idVal = getString("id") ?: return null
        return RepertoireBookEntity(
            id = idVal,
            title = getString("title").orEmpty(),
            perspective = getString("perspective") ?: "WHITE",
            ecoCode = getString("ecoCode").orEmpty(),
            description = getString("description").orEmpty(),
            rootFen = getString("rootFen").orEmpty(),
            createdAtMs = getLong("createdAtMs") ?: 0L,
            updatedAtMs = getLong("updatedAtMs") ?: 0L,
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toNodeEntity(): RepertoireNodeEntity? {
        val idVal = getString("id") ?: return null
        val bookIdVal = getString("bookId") ?: return null
        val parentRaw = getString("parentId").orEmpty()
        return RepertoireNodeEntity(
            id = idVal,
            bookId = bookIdVal,
            parentId = parentRaw.ifBlank { null },
            ply = (getLong("ply") ?: 1L).toInt(),
            uci = getString("uci").orEmpty(),
            san = getString("san").orEmpty(),
            fen = getString("fen").orEmpty(),
            zobristHash = getLong("zobristHash") ?: 0L,
            comment = getString("comment").orEmpty(),
            nag = getString("nag").orEmpty(),
            arrowsJson = getString("arrowsJson") ?: "[]",
            isMainline = getBoolean("isMainline") ?: true,
            sortOrder = (getLong("sortOrder") ?: 0L).toInt(),
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toSrsEntity(): SrsReviewStatEntity? {
        val nodeIdVal = getString("nodeId") ?: return null
        val bookIdVal = getString("bookId") ?: return null
        return SrsReviewStatEntity(
            nodeId = nodeIdVal,
            bookId = bookIdVal,
            repetitions = (getLong("repetitions") ?: 0L).toInt(),
            intervalDays = (getLong("intervalDays") ?: 0L).toInt(),
            easeFactor = getDouble("easeFactor") ?: 2.5,
            lastReviewedAtMs = getLong("lastReviewedAtMs") ?: 0L,
            nextReviewAtMs = getLong("nextReviewAtMs") ?: 0L,
            correctCount = (getLong("correctCount") ?: 0L).toInt(),
            attemptCount = (getLong("attemptCount") ?: 0L).toInt(),
        )
    }
}
