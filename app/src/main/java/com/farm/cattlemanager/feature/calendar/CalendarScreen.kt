package com.farm.cattlemanager.feature.calendar

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farm.cattlemanager.R
import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.EventType
import com.farm.cattlemanager.core.ui.FarmTheme
import com.farm.cattlemanager.core.ui.UiTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = viewModel(),
    onEventClick: (EventEntity) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    FarmTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
        ) {
            TopAppBar(
                title = { Text(stringResource(R.string.calendar_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(UiTokens.SpacingMD),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
            ) {
                if (state.overdueEvents.isNotEmpty()) {
                    item {
                        SectionHeader(title = stringResource(R.string.calendar_overdue), color = MaterialTheme.colorScheme.error)
                    }
                    items(state.overdueEvents) { event ->
                        EventCard(event = event, onClick = { onEventClick(event) }, isOverdue = true)
                    }
                    item { Divider() }
                }

                if (state.todayEvents.isNotEmpty()) {
                    item {
                        SectionHeader(title = stringResource(R.string.calendar_today), color = MaterialTheme.colorScheme.primary)
                    }
                    items(state.todayEvents) { event ->
                        EventCard(event = event, onClick = { onEventClick(event) })
                    }
                    item { Divider() }
                }

                if (state.upcomingEvents.isNotEmpty()) {
                    item {
                        SectionHeader(title = stringResource(R.string.calendar_upcoming), color = MaterialTheme.colorScheme.secondary)
                    }
                    items(state.upcomingEvents) { event ->
                        EventCard(event = event, onClick = { onEventClick(event) })
                    }
                }

                if (state.overdueEvents.isEmpty() && state.todayEvents.isEmpty() && state.upcomingEvents.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Filled.EventAvailable,
                            title = stringResource(R.string.calendar_empty_title),
                            subtitle = stringResource(R.string.calendar_empty_subtitle),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, color: Color) {
    Text(
        text = title,
        fontSize = UiTokens.FontSizeLG,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = UiTokens.SpacingXS),
    )
}

@Composable
private fun EventCard(
    event: EventEntity,
    onClick: () -> Unit,
    isOverdue: Boolean = false,
) {
    val eventTypeIcon = getEventIcon(event.type)
    val eventTypeName = getEventTypeName(event.type)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = UiTokens.SpacingXS),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(
            defaultElevation = UiTokens.ElevationLevel1,
        ),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isOverdue)
                MaterialTheme.colorScheme.errorContainer
            else
                MaterialTheme.colorScheme.surfaceContainerLow
        ),
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(UiTokens.SpacingMD),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(UiTokens.SpacingMD),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = eventTypeIcon,
                contentDescription = null,
                tint = if (isOverdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingXXS),
            ) {
                Text(
                    text = eventTypeName,
                    fontSize = UiTokens.FontSizeMD,
                    fontWeight = FontWeight.Medium,
                    color = if (isOverdue) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = formatEventDateTime(event.scheduledAt),
                    fontSize = UiTokens.FontSizeSM,
                    color = if (isOverdue) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                event.notes?.let { notes ->
                    if (notes.isNotEmpty()) {
                        Text(
                            text = notes,
                            fontSize = UiTokens.FontSizeSM,
                            color = if (isOverdue) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (event.completedAt == null) {
                IconButton(onClick = onClick) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = stringResource(R.string.action_complete),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(R.string.action_completed),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyState(icon: ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(UiTokens.SpacingXL),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(UiTokens.SpacingMD),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(64.dp),
        )
        Text(
            text = title,
            fontSize = UiTokens.FontSizeLG,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = subtitle,
            fontSize = UiTokens.FontSizeMD,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
    }
}

private fun getEventIcon(type: EventType): ImageVector {
    return when (type) {
        EventType.AI -> Icons.Filled.Add
        EventType.HEAT_CHECK -> Icons.Filled.Remove
        EventType.PREG_CHECK -> Icons.Filled.MedicalInformation
        EventType.DRY_OFF -> Icons.Filled.Add
        EventType.CALVING -> Icons.Filled.LocalHospital
        EventType.MILKING -> Icons.Filled.Person
        EventType.MEDICATION -> Icons.Filled.MedicalInformation
    }
}

private fun getEventTypeName(type: EventType): String {
    return when (type) {
        EventType.AI -> "Inseminación Artificial"
        EventType.HEAT_CHECK -> "Control de Celos"
        EventType.PREG_CHECK -> "Diagnóstico de Gestación"
        EventType.DRY_OFF -> "Secado"
        EventType.CALVING -> "Parto"
        EventType.MILKING -> "Ordeño"
        EventType.MEDICATION -> "Medicación"
    }
}

private fun formatEventDateTime(timestamp: Long): String {
    val cal = java.util.Calendar.getInstance()
    cal.timeInMillis = timestamp
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val hour = cal.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = cal.get(java.util.Calendar.MINUTE)
    return String.format("%02d/%02d %02d:%02d", day, month, hour, minute)
}