@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.obinot.app.ui.screens.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.obinot.app.platform.rememberExternalUrlOpener
import com.obinot.app.resources.*
import com.obinot.app.data.SettingsRepository
import com.obinot.app.data.local.LocalDownloadState
import com.obinot.app.data.local.LocalAiEngine
import com.obinot.app.data.local.LocalLlmTier
import com.obinot.app.data.local.LocalWhisperSize
import com.obinot.app.ui.components.BouncyButton
import com.obinot.app.ui.components.BouncyIconButton
import com.obinot.app.ui.components.BouncyToggleButton
import com.obinot.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

private val AI_LANGUAGES = listOf(
    "English", "Indonesia", "Spanish", "French", "German", "Chinese (Simplified)",
    "Chinese (Traditional)", "Japanese", "Korean", "Arabic", "Russian", "Portuguese",
    "Italian", "Hindi", "Bengali", "Urdu", "Turkish", "Vietnamese", "Thai",
    "Dutch", "Polish", "Swedish", "Malay"
)

@Composable
fun AiSettingsScreen(
    viewModel: SettingsViewModel,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit
) {
    val openUrl = rememberExternalUrlOpener()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val aiProvider by viewModel.aiProvider.collectAsState()
    val geminiApiKeys by viewModel.geminiApiKeys.collectAsState()
    val groqApiKeys by viewModel.groqApiKeys.collectAsState()
    val keyRotationEnabled by viewModel.keyRotationEnabled.collectAsState()
    val alphaUnlocked by viewModel.alphaUnlocked.collectAsState()
    val aiLanguage by viewModel.aiLanguage.collectAsState()
    val aiTask by viewModel.aiTask.collectAsState()
    val aiFormat by viewModel.aiFormat.collectAsState()
    val autoProcessEnabled by viewModel.autoProcessEnabled.collectAsState()
    val processingMode by viewModel.aiProcessingMode.collectAsState()
    val localLlmTier by viewModel.localLlmTier.collectAsState()
    val localWhisperEnabled by viewModel.localWhisperEnabled.collectAsState()
    val localChatOffline by viewModel.localChatOffline.collectAsState()
    val localWhisperSize by viewModel.localWhisperSize.collectAsState()
    val localDownloads by viewModel.localDownloads.collectAsState()
    val localSupported = remember { viewModel.localEngineSupported }
    val deviceRamGb = remember { viewModel.localDeviceRamGb }

    var tempAiLanguage by remember(aiLanguage) { mutableStateOf(aiLanguage) }
    var tempAiTask by remember(aiTask) { mutableStateOf(aiTask) }
    var tempAiFormat by remember(aiFormat) { mutableStateOf(aiFormat) }
    var tempAiProvider by remember(aiProvider) { mutableStateOf(aiProvider) }
    var geminiKeyInputs by remember(geminiApiKeys) { mutableStateOf(geminiApiKeys.ifEmpty { listOf("") }) }
    var groqKeyInputs by remember(groqApiKeys) { mutableStateOf(groqApiKeys.ifEmpty { listOf("") }) }
    var isGeminiKeyDirty by remember { mutableStateOf(false) }
    var isGroqKeyDirty by remember { mutableStateOf(false) }

    var showAiInfoDialog by remember { mutableStateOf(false) }
    var showTaskInfoDialog by remember { mutableStateOf(false) }
    var showFormatInfoDialog by remember { mutableStateOf(false) }
    var showApplyAllDialog by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }

    val supportedLanguages = remember {
        listOf(SettingsRepository.AI_LANGUAGE_SYSTEM) + AI_LANGUAGES.sorted()
    }

    SettingsSubScreenScaffold(
        title = stringResource(Res.string.settings_section_ia),
        animatedVisibilityScope = animatedVisibilityScope,
        onNavigateBack = onNavigateBack,
        snackbarHostState = snackbarHostState
    ) {
        SettingsSectionCard(
            title = stringResource(Res.string.settings_ai_configuration),
            icon = Icons.Default.AutoAwesome,
            trailing = {
                BouncyIconButton(onClick = { showAiInfoDialog = true }) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        ) {
            Text(
                stringResource(Res.string.settings_processing_mode),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    CompactModeButton(
                        selected = processingMode == 0,
                        icon = Icons.Default.Cloud,
                        label = stringResource(Res.string.settings_processing_api),
                        onClick = { viewModel.saveAiProcessingMode(0) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactModeButton(
                        selected = processingMode == 1,
                        icon = Icons.Default.PhoneAndroid,
                        label = stringResource(Res.string.settings_processing_local),
                        onClick = { viewModel.saveAiProcessingMode(1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (processingMode == 0) {
            val providerOrder = listOf(1, 2, 0) // Groq (recomendado), Dinámico, Gemini
            ExpressiveToggleGroup(
                selectedIndex = providerOrder.indexOf(tempAiProvider).coerceAtLeast(0),
                onSelect = { tempAiProvider = providerOrder[it] },
                labels = providerOrder.map { id ->
                    when (id) {
                        1 -> stringResource(Res.string.settings_provider_groq)
                        2 -> stringResource(Res.string.settings_provider_dynamic)
                        else -> stringResource(Res.string.settings_provider_gemini)
                    }
                },
                icons = listOf(Icons.Default.Bolt, Icons.Default.Shuffle, Icons.Default.AutoAwesome),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            val maxKeys = if (alphaUnlocked) 6 else 3

            val activeProviderLabel = when (tempAiProvider) {
                0 -> "Google Gemini"
                1 -> "Groq AI"
                else -> stringResource(Res.string.settings_provider_dynamic)
            }
            Text(
                stringResource(Res.string.settings_active_provider, activeProviderLabel),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            when (tempAiProvider) {
                0 -> {
                    Column {
                        Text(
                            stringResource(Res.string.settings_gemini_key_label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyListEditor(
                            keys = geminiKeyInputs,
                            onKeysChange = { geminiKeyInputs = it },
                            labelPrimaryRes = Res.string.settings_rotation_key_primary,
                            labelBackupRes = Res.string.settings_rotation_key_backup,
                            rotationEnabled = keyRotationEnabled,
                            maxKeys = maxKeys,
                            onDirty = { isGeminiKeyDirty = true }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(Res.string.settings_get_api_key_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                openUrl("https://aistudio.google.com/app/apikey")
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BouncyButton(
                            onClick = {
                                viewModel.saveGeminiApiKeys(geminiKeyInputs.filter { it.isNotBlank() })
                                viewModel.saveAiProvider(tempAiProvider)
                                isGeminiKeyDirty = false
                                coroutineScope.launch { snackbarHostState.showSnackbar(getString(Res.string.snackbar_gemini_saved)) }
                            },
                            enabled = isGeminiKeyDirty || tempAiProvider != aiProvider,
                            modifier = Modifier.align(Alignment.End)
                        ) { Text(stringResource(Res.string.settings_save_key)) }
                    }
                }
                1 -> {
                    Column {
                        Text(
                            stringResource(Res.string.settings_groq_key_label),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyListEditor(
                            keys = groqKeyInputs,
                            onKeysChange = { groqKeyInputs = it },
                            labelPrimaryRes = Res.string.settings_rotation_key_primary,
                            labelBackupRes = Res.string.settings_rotation_key_backup,
                            rotationEnabled = keyRotationEnabled,
                            maxKeys = maxKeys,
                            onDirty = { isGroqKeyDirty = true }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            stringResource(Res.string.settings_get_api_key_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                openUrl("https://console.groq.com/keys")
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BouncyButton(
                            onClick = {
                                viewModel.saveGroqApiKeys(groqKeyInputs.filter { it.isNotBlank() })
                                viewModel.saveAiProvider(tempAiProvider)
                                isGroqKeyDirty = false
                                coroutineScope.launch { snackbarHostState.showSnackbar(getString(Res.string.snackbar_groq_saved)) }
                            },
                            enabled = isGroqKeyDirty || tempAiProvider != aiProvider,
                            modifier = Modifier.align(Alignment.End)
                        ) { Text(stringResource(Res.string.settings_save_key)) }
                    }
                }

                2 -> {
                    Column {
                        Text(
                            stringResource(Res.string.settings_dynamic_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.settings_dynamic_bullets),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val geminiKey = geminiKeyInputs.firstOrNull().orEmpty()
                        val groqKey = groqKeyInputs.firstOrNull().orEmpty()
                        val geminiConfigured = geminiKey.isNotBlank()
                        val groqConfigured = groqKey.isNotBlank()
                        val requiredOk = geminiConfigured && groqConfigured
                        val geminiStatus = if (geminiConfigured) stringResource(Res.string.settings_status_configured) else stringResource(Res.string.settings_status_not_set)
                        val groqStatus = if (groqConfigured) stringResource(Res.string.settings_status_configured) else stringResource(Res.string.settings_status_not_set)
                        Text(
                            text = stringResource(Res.string.settings_dynamic_gemini_status, geminiStatus),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (geminiConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(Res.string.settings_dynamic_groq_status, groqStatus),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (groqConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        BouncyButton(
                            onClick = {
                                viewModel.saveAiProvider(tempAiProvider)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        getString(
                                            if (requiredOk) Res.string.snackbar_dynamic_enabled
                                            else Res.string.snackbar_dynamic_needs_keys
                                        )
                                    )
                                }
                            },
                            enabled = tempAiProvider != aiProvider,
                            modifier = Modifier.align(Alignment.End)
                        ) { Text(stringResource(Res.string.settings_save_selection)) }
                    }
                }
            }
            } else {
                LocalLlmSection(
                    selectedTier = localLlmTier,
                    downloads = localDownloads,
                    supported = localSupported,
                    deviceRamGb = deviceRamGb,
                    onSelectTier = { viewModel.saveLocalLlmTier(it) },
                    onDownload = { fileName, url -> viewModel.downloadLocalModel(fileName, url) },
                    onDelete = { viewModel.deleteLocalModel(it) }
                )
            }
        }

        if (processingMode == 0) {
            SettingsSectionCard(
                title = stringResource(Res.string.settings_local_chat_title),
                icon = Icons.Default.CloudOff
            ) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_local_chat_switch),
                    description = stringResource(Res.string.settings_local_chat_desc),
                    checked = localChatOffline,
                    onCheckedChange = { viewModel.saveLocalChatOffline(it) }
                )
            }
        }

        val whisperActive = processingMode == 1 || localWhisperEnabled
        SettingsSectionCard(
            title = stringResource(Res.string.settings_local_whisper_title),
            icon = Icons.Default.Mic
        ) {
            if (processingMode == 1) {
                Text(
                    stringResource(Res.string.settings_local_whisper_auto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_local_whisper_switch),
                    description = stringResource(Res.string.settings_local_whisper_desc),
                    checked = localWhisperEnabled,
                    onCheckedChange = { viewModel.saveLocalWhisperEnabled(it) }
                )
            }
            if (whisperActive) {
                SectionRowDivider()
                if (!localSupported) {
                    Text(
                        stringResource(Res.string.settings_local_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val recommendedWhisper = LocalAiEngine.recommendedWhisperSizeIndex()
                        Text(
                            stringResource(
                                Res.string.settings_local_whisper_recommended,
                                LocalWhisperSize.fromIndex(recommendedWhisper).displayName
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LocalWhisperSize.entries.forEach { size ->
                            val state = localDownloads[size.fileName] ?: LocalDownloadState()
                            val descRes = when (size.index) {
                                0 -> Res.string.settings_local_whisper_low_desc
                                1 -> Res.string.settings_local_whisper_mid_desc
                                else -> Res.string.settings_local_whisper_high_desc
                            }
                            LocalModelRow(
                                title = size.displayName,
                                subtitle = stringResource(descRes, size.sizeMb.toString()),
                                selected = localWhisperSize == size.index && state.downloaded,
                                state = state,
                                onSelect = { viewModel.saveLocalWhisperSize(size.index) },
                                onDownload = { viewModel.downloadLocalModel(size.fileName, size.url) },
                                onDelete = { viewModel.deleteLocalModel(size.fileName) }
                            )
                        }
                    }
                }
            }
        }


        SettingsSectionCard(
            title = stringResource(Res.string.settings_global_ai_prefs),
            icon = Icons.Default.Tune
        ) {
            Text(
                stringResource(Res.string.settings_global_ai_prefs_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SectionRowDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(
                    stringResource(Res.string.settings_processing_task),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                BouncyIconButton(onClick = { showTaskInfoDialog = true }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
            }
            ExpressiveToggleGroup(
                selectedIndex = tempAiTask,
                onSelect = {
                    tempAiTask = it
                    viewModel.saveAiTask(it)
                },
                labels = listOf(
                    stringResource(Res.string.onboarding_task_tidy),
                    stringResource(Res.string.onboarding_task_summary),
                    stringResource(Res.string.onboarding_task_analyze)
                ),
                icons = listOf(Icons.Default.AutoFixHigh, Icons.Default.Summarize, Icons.Default.Insights),
                modifier = Modifier.fillMaxWidth()
            )
            SectionRowDivider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Text(
                    stringResource(Res.string.settings_output_format),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                BouncyIconButton(onClick = { showFormatInfoDialog = true }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
            }
            ExpressiveToggleGroup(
                selectedIndex = tempAiFormat,
                onSelect = {
                    tempAiFormat = it
                    viewModel.saveAiFormat(it)
                },
                labels = listOf(
                    stringResource(Res.string.onboarding_format_paragraphs),
                    stringResource(Res.string.onboarding_format_bullets)
                ),
                icons = listOf(
                    Icons.AutoMirrored.Filled.Notes,
                    Icons.AutoMirrored.Filled.FormatListBulleted
                ),
                modifier = Modifier.fillMaxWidth()
            )
            SectionRowDivider()
            SettingsSelectorRow(
                icon = Icons.Default.Language,
                label = stringResource(Res.string.settings_output_language),
                value = if (tempAiLanguage == SettingsRepository.AI_LANGUAGE_SYSTEM) {
                    stringResource(Res.string.settings_language_device)
                } else tempAiLanguage,
                onClick = { showLanguageSheet = true }
            )
            SectionRowDivider()
            SettingsSwitchRow(
                title = stringResource(Res.string.settings_auto_process),
                description = stringResource(Res.string.settings_auto_process_desc),
                checked = autoProcessEnabled,
                onCheckedChange = { viewModel.saveAutoProcess(it) }
            )
            Spacer(modifier = Modifier.height(20.dp))
            val isChanged = tempAiLanguage != aiLanguage || tempAiTask != aiTask || tempAiFormat != aiFormat
            BouncyButton(
                onClick = { showApplyAllDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = isChanged
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(Res.string.settings_save_apply_all))
            }
        }


        if (processingMode == 0) {
        SettingsSectionCard(
            title = stringResource(Res.string.settings_advanced),
            icon = Icons.Default.Tune
        ) {
            Text(
                stringResource(Res.string.settings_advanced_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SectionRowDivider()
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(Res.string.settings_advanced_rotation_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BetaBadge()
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(Res.string.settings_advanced_rotation_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Switch(
                    checked = keyRotationEnabled,
                    onCheckedChange = { viewModel.saveKeyRotationEnabled(it) }
                )
            }
            if (keyRotationEnabled) {
                SectionRowDivider()
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                stringResource(Res.string.settings_rotation_alpha_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AlphaBadge()
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (alphaUnlocked) stringResource(Res.string.settings_rotation_alpha_unlocked_desc)
                            else stringResource(Res.string.settings_rotation_alpha_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    if (alphaUnlocked) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    } else {
                        BouncyButton(onClick = { viewModel.saveAlphaUnlocked(true) }) {
                            Text(stringResource(Res.string.settings_rotation_alpha_button))
                        }
                    }
                }
            }
        }
        }
    }


    if (showAiInfoDialog) {
        AlertDialog(
            onDismissRequest = { showAiInfoDialog = false },
            title = { Text(stringResource(Res.string.settings_dialog_providers)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(Res.string.settings_dialog_gemini_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_gemini_body), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Text(stringResource(Res.string.settings_dialog_groq_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_groq_body), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Text(stringResource(Res.string.settings_dialog_dynamic_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_dynamic_body), style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { showAiInfoDialog = false }) { Text(stringResource(Res.string.settings_dialog_got_it)) } }
        )
    }

    if (showTaskInfoDialog) {
        AlertDialog(
            onDismissRequest = { showTaskInfoDialog = false },
            title = { Text(stringResource(Res.string.settings_dialog_tasks)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(Res.string.settings_dialog_tidy_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_tidy_body), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Text(stringResource(Res.string.settings_dialog_summary_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_summary_body), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Text(stringResource(Res.string.settings_dialog_analyze_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_analyze_body), style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { showTaskInfoDialog = false }) { Text(stringResource(Res.string.settings_dialog_got_it)) } }
        )
    }

    if (showFormatInfoDialog) {
        AlertDialog(
            onDismissRequest = { showFormatInfoDialog = false },
            title = { Text(stringResource(Res.string.settings_dialog_formats)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(Res.string.settings_dialog_paragraphs_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_paragraphs_body), style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Text(stringResource(Res.string.settings_dialog_bullets_title), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(stringResource(Res.string.settings_dialog_bullets_body), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(Res.string.settings_dialog_formats_tip), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            },
            confirmButton = { TextButton(onClick = { showFormatInfoDialog = false }) { Text(stringResource(Res.string.settings_dialog_got_it)) } }
        )
    }


    if (showApplyAllDialog) {
        AlertDialog(
            onDismissRequest = { showApplyAllDialog = false },
            title = { Text(stringResource(Res.string.settings_dialog_apply_title)) },
            text = { Text(stringResource(Res.string.settings_dialog_apply_body)) },
            confirmButton = {
                BouncyButton(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    onClick = {
                        showApplyAllDialog = false
                        viewModel.saveAiLanguage(tempAiLanguage)
                        viewModel.saveAiTask(tempAiTask)
                        viewModel.saveAiFormat(tempAiFormat)
                        viewModel.applyAiPreferencesToAllNotes { msg ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    }
                ) { Text(stringResource(Res.string.settings_dialog_apply_button)) }
            },
            dismissButton = {
                TextButton(onClick = { showApplyAllDialog = false }) { Text(stringResource(Res.string.common_cancel)) }
            }
        )
    }

    if (showLanguageSheet) {
        SettingsSelectionSheet(
            title = stringResource(Res.string.settings_select_language),
            options = supportedLanguages,
            selected = tempAiLanguage,
            searchable = true,
            onDismiss = { showLanguageSheet = false },
            onSelect = { lang ->
                tempAiLanguage = lang
                showLanguageSheet = false
            }
        )
    }
}

private fun tierDescRes(index: Int): StringResource = when (index) {
    0 -> Res.string.settings_local_tier_light_desc
    1 -> Res.string.settings_local_tier_balanced_desc
    else -> Res.string.settings_local_tier_capable_desc
}

@Composable
private fun LocalLlmSection(
    selectedTier: Int,
    downloads: Map<String, LocalDownloadState>,
    supported: Boolean,
    deviceRamGb: Float,
    onSelectTier: (Int) -> Unit,
    onDownload: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val recommended = LocalAiEngine.recommendedLlmTierIndex()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(Res.string.settings_local_llm_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (deviceRamGb > 0f) {
            Text(
                stringResource(
                    Res.string.settings_local_ram_detected,
                    deviceRamGb.toInt().toString(),
                    LocalAiEngine.deviceCpuCores.toString(),
                    LocalAiEngine.deviceSocName,
                    LocalLlmTier.fromIndex(recommended).displayName
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (LocalAiEngine.deviceHasNpu) {
            Text(
                stringResource(Res.string.settings_local_npu_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        if (!supported) {
            Text(
                stringResource(Res.string.settings_local_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
            return@Column
        }
        LocalLlmTier.entries.forEach { tier ->
            val state = downloads[tier.fileName] ?: LocalDownloadState()
            LocalModelRow(
                title = tier.displayName,
                subtitle = stringResource(tierDescRes(tier.index), tier.sizeMb.toString()),
                selected = selectedTier == tier.index && state.downloaded,
                state = state,
                onSelect = { onSelectTier(tier.index) },
                onDownload = { onDownload(tier.fileName, tier.url) },
                onDelete = { onDelete(tier.fileName) }
            )
        }
    }
}

@Composable
private fun LocalModelRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    state: LocalDownloadState,
    onSelect: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = state.downloaded, onClick = onSelect)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                when {
                    state.downloading -> CircularProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                    state.downloaded -> BouncyIconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.settings_local_model_cd_delete))
                    }
                    else -> BouncyIconButton(onClick = onDownload) {
                        Icon(Icons.Default.Download, contentDescription = stringResource(Res.string.settings_local_model_cd_download))
                    }
                }
            }
            if (state.downloading) {
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (state.failed) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    stringResource(Res.string.local_download_failed),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun CompactModeButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        shape = RoundedCornerShape(19.dp),
        color = bg,
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(19.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
