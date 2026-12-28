package com.northfield.gambittree

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.ui.GambitTreeViewModel
import com.northfield.gambittree.ui.screens.GambitTreeApp
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    private val viewModel: GambitTreeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            handleIntent(intent)
        }
        setContent {
            GambitTreeApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeLifecycle()
    }

    private fun handleIntent(incoming: Intent?) {
        if (incoming == null) return
        val action = incoming.action
        val sharedText = when (action) {
            Intent.ACTION_SEND -> {
                val inlineText = incoming.getStringExtra(Intent.EXTRA_TEXT)
                if (!inlineText.isNullOrBlank()) {
                    inlineText
                } else {
                    val streamUri = readStreamUri(incoming)
                    streamUri?.let { readBoundedTextFromUri(it) }
                }
            }
            Intent.ACTION_VIEW -> incoming.data?.let { readBoundedTextFromUri(it) }
            else -> null
        }
        viewModel.handleIncomingAction(action, sharedText)
    }

    private fun readStreamUri(intent: Intent): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

    private fun readBoundedTextFromUri(uri: Uri): String? =
        runCatching {
            contentResolver.openInputStream(uri)?.use { stream ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var remaining = PgnCodec.MAX_IMPORT_BYTES
                while (remaining > 0) {
                    val read = stream.read(buf, 0, minOf(buf.size, remaining))
                    if (read <= 0) break
                    out.write(buf, 0, read)
                    remaining -= read
                }
                out.toString(Charsets.UTF_8.name())
            }
        }.getOrNull()

    companion object {
        const val ACTION_START_DRILL = GambitTreeViewModel.ACTION_START_DRILL
        const val ACTION_IMPORT_PGN = GambitTreeViewModel.ACTION_IMPORT_PGN
    }
}
