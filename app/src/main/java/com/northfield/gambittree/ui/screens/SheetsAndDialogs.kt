package com.northfield.gambittree.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.gambittree.BuildConfig
import com.northfield.gambittree.R
import com.northfield.gambittree.data.billing.BillingPlanOffer
import com.northfield.gambittree.data.billing.PlayBillingManager
import com.northfield.gambittree.data.local.ThemeMode
import com.northfield.gambittree.domain.PgnCodec
import com.northfield.gambittree.domain.PieceColor
import com.northfield.gambittree.ui.GambitTreeUiState
import com.northfield.gambittree.ui.GambitTreeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun BookSwitcherSheet(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    ModalBottomSheet(
        onDismissRequest = { viewModel.setSheetVisibility(bookSwitcher = false) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sheet_repertoires_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = { viewModel.setSheetVisibility(bookSwitcher = false, newBook = true) },
                    modifier = Modifier.testTag("btn_new_book"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_new_book))
                }
            }

            state.books.forEach { book ->
                val selected = book.id == state.selectedBook?.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectBook(book.id) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${book.perspective} • ${book.ecoCode.ifBlank { "ECO" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (state.books.size > 1) {
                            IconButton(onClick = { viewModel.deleteBook(book.id) }) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_book),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NewBookDialog(viewModel: GambitTreeViewModel) {
    var title by rememberSaveable { mutableStateOf("") }
    var eco by rememberSaveable { mutableStateOf("") }
    var perspective by rememberSaveable { mutableStateOf(PieceColor.WHITE) }

    AlertDialog(
        onDismissRequest = { viewModel.setSheetVisibility(newBook = false) },
        title = {
            Text(
                text = stringResource(R.string.dialog_new_book_title),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.label_book_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_book_title"),
                )
                OutlinedTextField(
                    value = eco,
                    onValueChange = { eco = it },
                    label = { Text(stringResource(R.string.label_eco_code)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = perspective == PieceColor.WHITE,
                        onClick = { perspective = PieceColor.WHITE },
                        label = { Text(stringResource(R.string.side_white)) },
                    )
                    FilterChip(
                        selected = perspective == PieceColor.BLACK,
                        onClick = { perspective = PieceColor.BLACK },
                        label = { Text(stringResource(R.string.side_black)) },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { viewModel.createNewBook(title, perspective, eco) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_confirm_create_book"),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.setSheetVisibility(newBook = false) }) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ImportPgnSheet(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    val context = LocalContext.current
    var pgnText by rememberSaveable(state.pendingImportPgnText) {
        mutableStateOf(state.pendingImportPgnText)
    }
    var mergeIntoActive by rememberSaveable { mutableStateOf(true) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    bytes.take(PgnCodec.MAX_IMPORT_BYTES).toByteArray().toString(Charsets.UTF_8)
                }.orEmpty()
            }.onSuccess { text ->
                if (text.isNotBlank()) pgnText = text
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { viewModel.setSheetVisibility(importPgn = false) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_import_pgn_title),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = pgnText,
                onValueChange = { pgnText = it },
                label = { Text(stringResource(R.string.label_paste_pgn)) },
                placeholder = { Text(stringResource(R.string.placeholder_pgn)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_pgn_text"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_merge_active_book),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = mergeIntoActive,
                    onCheckedChange = { mergeIntoActive = it },
                    modifier = Modifier.testTag("switch_merge_active"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        pgnText = """
                            [Event "Italian Fried Liver Prep"]
                            [ECO "C57"]
                            1. e4 e5 2. Nf3 Nc6 3. Bc4 Nf6 4. Ng5 d5 5. exd5 Nxd5
                            (5... Na5 6. Bb5+ c6 7. dxc6 bxc6 8. Be2) 6. Nxf7 Kxf7 7. Qf3+ *
                        """.trimIndent()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_load_sample_pgn"),
                ) {
                    Text(stringResource(R.string.action_sample_pgn), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { filePicker.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_pick_file), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Button(
                onClick = { viewModel.importPgnText(pgnText, mergeIntoActive) },
                enabled = pgnText.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_confirm_import_pgn"),
            ) {
                Text(stringResource(R.string.action_import_pgn_branch))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ExportSheet(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    val clipboard = LocalClipboardManager.current
    ModalBottomSheet(
        onDismissRequest = { viewModel.setSheetVisibility(export = false) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_export_title),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(state.currentPosition.toFen()))
                    viewModel.setSheetVisibility(export = false)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_copy_fen"),
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_copy_fen))
            }
            Button(
                onClick = { viewModel.exportPgnShare() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_pgn_file"),
            ) {
                Text(stringResource(R.string.action_share_pgn))
            }
            OutlinedButton(
                onClick = { viewModel.exportCsvShare() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_csv_file"),
            ) {
                Text(stringResource(R.string.action_export_csv))
            }
            OutlinedButton(
                onClick = { viewModel.exportPdfBookletShare() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_pdf_file"),
            ) {
                Text(stringResource(R.string.action_export_pdf_pro))
            }
            OutlinedButton(
                onClick = { viewModel.exportBatchZipShare() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_zip_file"),
            ) {
                Text(stringResource(R.string.action_export_zip_pro))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallSheet(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    val activity = LocalActivity.current
    val billing = state.billingState
    ModalBottomSheet(
        onDismissRequest = { viewModel.setSheetVisibility(paywall = false) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (billing.statusMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = billing.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            if (billing.hasPendingPurchase) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.paywall_pending_notice),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            PlayBillingManager.catalog.forEach { offer ->
                val price = billing.formattedPrices[offer.productId] ?: offer.fallbackPrice
                PaywallPlanCard(
                    offer = offer,
                    price = price,
                    onClick = {
                        activity?.let { viewModel.launchPurchase(it, offer.productId) }
                    },
                )
            }

            OutlinedButton(
                onClick = { viewModel.restorePurchases() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }

            if (BuildConfig.DEBUG) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_debug_pro_preview),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = billing.isDebugPreviewActive,
                        onCheckedChange = { viewModel.setDebugProPreview(it) },
                        modifier = Modifier.testTag("switch_debug_pro_preview"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PaywallPlanCard(
    offer: BillingPlanOffer,
    price: String,
    onClick: () -> Unit,
) {
    val tag = when (offer.productId) {
        PlayBillingManager.PRODUCT_YEARLY -> "btn_plan_yearly"
        PlayBillingManager.PRODUCT_MONTHLY -> "btn_plan_monthly"
        else -> "btn_plan_lifetime"
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (offer.isBestValue) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (offer.isBestValue) {
                    Text(
                        text = stringResource(R.string.paywall_best_value),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSheet(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    ModalBottomSheet(
        onDismissRequest = { viewModel.setSheetVisibility(settings = false) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_settings_title),
                style = MaterialTheme.typography.titleLarge,
            )
            AppearanceSettingsSection(state = state, viewModel = viewModel)
            CloudSettingsSection(state = state, activity = activity, viewModel = viewModel)
            TextButton(
                onClick = {
                    val policyUrl = "https://maansinghsidhu.github.io/" +
                        "northfield-software-ltd/privacy-policy.html#gambit-tree"
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(policyUrl)))
                    }
                },
            ) {
                Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_privacy_policy))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsSection(
    state: GambitTreeUiState,
    viewModel: GambitTreeViewModel,
) {
    val prefs = state.userPrefs
    Text(
        text = stringResource(R.string.settings_appearance_section),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ThemeMode.entries.forEach { mode ->
            FilterChip(
                selected = prefs.themeMode == mode,
                onClick = { viewModel.setThemeMode(mode) },
                label = {
                    Text(
                        when (mode) {
                            ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                            ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                            ThemeMode.DARK -> stringResource(R.string.theme_dark)
                        },
                    )
                },
            )
        }
    }
    SettingToggleRow(
        label = stringResource(R.string.label_dynamic_color),
        checked = prefs.useDynamicColor,
        tag = "switch_dynamic_color",
        onCheckedChange = viewModel::setUseDynamicColor,
    )
    SettingToggleRow(
        label = stringResource(R.string.label_show_coordinates),
        checked = prefs.showCoordinates,
        tag = "switch_coordinates",
        onCheckedChange = viewModel::setShowCoordinates,
    )
    if (BuildConfig.DEBUG) {
        SettingToggleRow(
            label = stringResource(R.string.label_debug_pro_preview),
            checked = state.billingState.isDebugPreviewActive,
            tag = "switch_pro_preview_settings",
            onCheckedChange = viewModel::setDebugProPreview,
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(tag))
    }
}

@Composable
private fun CloudSettingsSection(
    state: GambitTreeUiState,
    activity: Activity?,
    viewModel: GambitTreeViewModel,
) {
    val cloud = state.cloudState
    Text(
        text = stringResource(R.string.settings_cloud_section),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
    if (cloud.signedInUid == null) {
        OutlinedButton(
            onClick = { activity?.let { viewModel.signInWithGoogle(it) } },
            enabled = !cloud.isSyncing,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("btn_google_signin"),
        ) {
            Icon(Icons.Outlined.Login, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.action_google_signin))
        }
    } else {
        Text(
            text = cloud.email ?: cloud.displayName ?: cloud.signedInUid,
            style = MaterialTheme.typography.bodySmall,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.syncCloudUp() },
                enabled = !cloud.isSyncing,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_cloud_backup"),
            ) {
                Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_cloud_backup), maxLines = 1)
            }
            OutlinedButton(
                onClick = { viewModel.syncCloudDown() },
                enabled = !cloud.isSyncing,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_cloud_restore"),
            ) {
                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_cloud_restore), maxLines = 1)
            }
        }
        TextButton(onClick = { viewModel.signOutCloud() }) {
            Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.action_sign_out))
        }
    }
    if (cloud.statusMessage != null) {
        Text(
            text = cloud.statusMessage,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
