package com.farm.cattlemanager.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.clickable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.farm.cattlemanager.R
import com.farm.cattlemanager.core.ui.FarmTheme
import com.farm.cattlemanager.core.ui.UiTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val state: SettingsState by viewModel.settingsState.collectAsStateWithLifecycle(SettingsState())

    FarmTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
        ) {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
            )

            androidx.compose.foundation.lazy.LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(UiTokens.SpacingMD),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                // Sync Section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_sync_title),
                        subtitle = stringResource(R.string.settings_sync_description),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
                        ) {
                            Column(
                                modifier = Modifier.padding(UiTokens.SpacingMD),
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
                            ) {
                                // Sync interval
                                SettingsRow(
                                    title = stringResource(R.string.settings_sync_interval),
                                    action = {
                                        SyncIntervalSelector(
                                            currentInterval = state.syncIntervalMinutes,
                                            onChange = { viewModel.updateSyncInterval(it) }
                                        )
                                    }
                                )

                                Divider()

                                // Wi-Fi only switch
                                SettingsRow(
                                    title = stringResource(R.string.settings_sync_wifi_only),
                                    subtitle = stringResource(R.string.settings_sync_wifi_only_summary),
                                    action = {
                                        Switch(
                                            checked = state.syncWifiOnly,
                                            onCheckedChange = { viewModel.updateSyncWifiOnly(it) },
                                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                                            ),
                                        )
                                    }
                                )

                                Divider()

                                // Manual sync button
                                SettingsRow(
                                    title = stringResource(R.string.settings_manual_sync),
                                    action = {
                                        androidx.compose.material3.Button(
                                            onClick = { if (!state.isSyncing) viewModel.triggerManualSync() },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = !state.isSyncing,
                                        ) {
                                            if (state.isSyncing) {
                                                androidx.compose.foundation.layout.Row(
                                                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
                                                ) {
                                                    androidx.compose.material3.CircularProgressIndicator(
                                                        modifier = Modifier.size(20.dp),
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                    )
                                                    Text(stringResource(R.string.settings_syncing))
                                                }
                                            } else {
                                                Text(stringResource(R.string.settings_manual_sync))
                                            }
                                        }
                                    }
                                )

                                // Sync status
                                SettingsRow(
                                    title = stringResource(R.string.settings_last_sync),
                                    action = {
                                        val statusText = when {
                                            state.lastSyncTimestamp == 0L -> stringResource(R.string.settings_never_synced)
                                            else -> {
                                                val cal = java.util.Calendar.getInstance().apply { timeInMillis = state.lastSyncTimestamp }
                                                String.format(
                                                    "%02d/%02d/%04d %02d:%02d",
                                                    cal.get(java.util.Calendar.DAY_OF_MONTH),
                                                    cal.get(java.util.Calendar.MONTH) + 1,
                                                    cal.get(java.util.Calendar.YEAR),
                                                    cal.get(java.util.Calendar.HOUR_OF_DAY),
                                                    cal.get(java.util.Calendar.MINUTE),
                                                )
                                            }
                                        }
                                        Text(
                                            text = statusText,
                                            fontSize = UiTokens.FontSizeSM,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Language Section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_language_title),
                        subtitle = stringResource(R.string.settings_language_description),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
                        ) {
                            Column(
                                modifier = Modifier.padding(UiTokens.SpacingMD),
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
                            ) {
                                SettingsRow(
                                    title = stringResource(R.string.settings_language_title),
                                    action = {
                                        LanguageSelector(
                                            currentLocale = state.appLocale,
                                            onChange = { viewModel.updateAppLocale(it) }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // Data Section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_data_title),
                        subtitle = stringResource(R.string.settings_data_description),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
                        ) {
                            Column(
                                modifier = Modifier.padding(UiTokens.SpacingMD),
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
                            ) {
                                SettingsActionRow(
                                    title = stringResource(R.string.settings_export_data),
                                    subtitle = "Exportar todos los datos a archivo",
                                    icon = Icons.Filled.CloudDownload,
                                    onClick = { /* TODO: Implement export */ },
                                )
                                Divider()
                                SettingsActionRow(
                                    title = stringResource(R.string.settings_import_data),
                                    subtitle = "Importar datos desde archivo",
                                    icon = Icons.Filled.CloudUpload,
                                    onClick = { /* TODO: Implement import */ },
                                )
                                Divider()
                                SettingsActionRow(
                                    title = stringResource(R.string.settings_clear_data),
                                    subtitle = "Eliminar todos los datos locales",
                                    icon = Icons.Filled.Delete,
                                    iconColor = MaterialTheme.colorScheme.error,
                                    textColor = MaterialTheme.colorScheme.error,
                                    onClick = { /* TODO: Show confirmation dialog */ },
                                )
                            }
                        }
                    }
                }

                // About Section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_about_title),
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = UiTokens.ElevationLevel1),
                        ) {
                            Column(
                                modifier = Modifier.padding(UiTokens.SpacingMD),
                                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
                            ) {
                                Text(
                                    text = String.format(stringResource(R.string.settings_about_version), state.appVersion),
                                    fontSize = UiTokens.FontSizeSM,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = String.format(stringResource(R.string.settings_about_build), state.buildNumber),
                                    fontSize = UiTokens.FontSizeSM,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
    ) {
        Text(
            text = title,
            fontSize = UiTokens.FontSizeLG,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        subtitle?.let {
            Text(
                text = it,
                fontSize = UiTokens.FontSizeSM,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        content()
    }
}

@Composable
private fun SettingsRow(
    title: String,
    subtitle: String? = null,
    action: @Composable () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = UiTokens.SpacingXS),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, fontSize = UiTokens.FontSizeMD)
            subtitle?.let {
                Text(text = it, fontSize = UiTokens.FontSizeSM, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        action()
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    androidx.compose.material3.ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(UiTokens.SpacingMD)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
            )
        },
        headlineContent = {
            Text(
                text = title,
                fontSize = UiTokens.FontSizeMD,
                color = textColor,
            )
        },
        supportingContent = subtitle?.let {
            { Text(text = it, fontSize = UiTokens.FontSizeSM, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
    )
}

@Composable
private fun SyncIntervalSelector(
    currentInterval: Int,
    onChange: (Int) -> Unit,
) {
    val intervals = listOf(5, 15, 30, 60, 120)
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
    ) {
        intervals.forEach { interval ->
            val selected = currentInterval == interval
            androidx.compose.material3.TextButton(
                onClick = { if (!selected) onChange(interval) },
                modifier = Modifier
                    .weight(1f)
                    .padding(UiTokens.SpacingXS),
                enabled = !selected,
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                Text("$interval min", fontSize = UiTokens.FontSizeSM)
            }
        }
    }
}

@Composable
private fun LanguageSelector(
    currentLocale: String?,
    onChange: (String?) -> Unit,
) {
    val locales = listOf(
        null to stringResource(R.string.language_system_default),
        "es" to stringResource(R.string.language_spanish),
        "en" to stringResource(R.string.language_english),
    )
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
    ) {
        locales.forEach { (localeCode, localeName) ->
            val selected = currentLocale == localeCode
            androidx.compose.material3.TextButton(
                onClick = { if (!selected) onChange(localeCode) },
                modifier = Modifier
                    .weight(1f)
                    .padding(UiTokens.SpacingXS),
                enabled = !selected,
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.SpacingXS),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (localeCode != null) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(localeName, fontSize = UiTokens.FontSizeSM)
                }
            }
        }
    }
}