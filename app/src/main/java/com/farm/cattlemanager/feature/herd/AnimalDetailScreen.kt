package com.farm.cattlemanager.feature.herd

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import com.farm.cattlemanager.core.database.entity.EventEntity
import com.farm.cattlemanager.core.database.entity.MilkLogEntity
import com.farm.cattlemanager.core.database.entity.ReproCycleEntity
import com.farm.cattlemanager.core.ui.UiTokens
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalDetailScreen(
    animalId: String,
    onBack: () -> Unit = {},
    viewModel: AnimalDetailViewModel = viewModel(),
) {
    val state by viewModel.observeAnimal(animalId).collectAsStateWithLifecycle()

    val animal = state.animal
    if (animal == null) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Animal not found", fontSize = 18.sp)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(animal.earTag, fontWeight = FontWeight.Bold) },
            navigationIcon = { IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            } },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow),
        )

        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Block 1: Profile
            DetailCard(title = "Profile") {
                ProfileBlock(animal = animal)
            }

            // Block 2: Status (Milk + Repro)
            DetailCard(title = "Status") {
                StatusBlock(
                    milkLogs = state.recentMilkLogs,
                    reproCycle = state.latestReproCycle,
                    sevenDayTotal = state.sevenDayMilkTotal,
                )
            }

            // Block 3: Event Summary
            DetailCard(title = "Recent Events") {
                EventSummaryBlock(events = state.recentEvents)
            }
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
            content()
        }
    }
}

@Composable
private fun ProfileBlock(animal: AnimalEntity) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DetailRow("Ear Tag", animal.earTag)
        if (animal.nickname.isNotBlank()) DetailRow("Nickname", animal.nickname)
        DetailRow("Category", if (animal.category.isBlank()) "—" else animal.category)
        DetailRow("Lot", if (animal.lot.isBlank()) "—" else animal.lot)
        DetailRow("Status", animal.status)
    }
}

@Composable
private fun StatusBlock(
    milkLogs: List<MilkLogEntity>,
    reproCycle: ReproCycleEntity?,
    sevenDayTotal: Double,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Milk summary
        if (milkLogs.isNotEmpty()) {
            Text("Milk (last 14 sessions)", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            DetailRow("7-day total", String.format(Locale.getDefault(), "%.1f L", sevenDayTotal))
            DetailRow("Last session", "${milkLogs.first().liters} L (${milkLogs.first().shift.name})")
        } else {
            DetailRow("Milk", "No records")
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))

        // Repro summary
        reproCycle?.let { cycle ->
            Text("Reproduction", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            DetailRow("Last AI", formatDate(cycle.aiDate))
            DetailRow("Straw", cycle.strawCode)
            DetailRow("Status", cycle.status.name)
            cycle.checkDate?.let { checkDate ->
                DetailRow("Checked", formatDate(checkDate))
            }
        } ?: DetailRow("Reproduction", "No cycles")
    }
}

@Composable
private fun EventSummaryBlock(events: List<EventEntity>) {
    if (events.isEmpty()) {
        Text("No recent events", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(events) { event ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .heightIn(min = UiTokens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = event.type.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    event.notes?.let { Text(text = it, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = formatDateTime(event.scheduledAt), fontSize = 12.sp)
                    event.completedAt?.let {
                        Text(text = "Done ${formatDateTime(it)}", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(timestamp)
}

private fun formatDateTime(timestamp: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(timestamp)
}