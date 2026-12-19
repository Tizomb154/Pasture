package com.farm.cattlemanager.feature.herd

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import com.farm.cattlemanager.core.ui.UiTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HerdScreen(
    viewModel: HerdViewModel = viewModel(),
    onAnimalClick: (String) -> Unit = {},
) {
    val results by viewModel.searchResults.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Herd", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow),
        )

        androidx.compose.material3.TextField(
            value = query,
            onValueChange = { newQuery ->
                query = newQuery
                viewModel.onQueryChange(newQuery)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            label = { Text("Search ear tag or nickname") },
            leadingIcon = { IconButton(onClick = { query = ""; viewModel.onQueryChange("") }) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            } },
            singleLine = true,
        )

        if (results.isNullOrEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (query.isBlank()) "No animals yet" else "No matches for \"$query\"",
                    fontSize = 18.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.id }) { animal ->
                    AnimalListItem(animal = animal, onClick = { onAnimalClick(animal.id) })
                }
            }
        }
    }
}

@Composable
private fun AnimalListItem(animal: AnimalEntity, onClick: () -> Unit) {
    val statusColor = when (animal.status) {
        "ACTIVE" -> androidx.compose.material3.MaterialTheme.colorScheme.primary
        "DRY" -> androidx.compose.material3.MaterialTheme.colorScheme.tertiary
        "SOLD" -> androidx.compose.material3.MaterialTheme.colorScheme.error
        "DECEASED" -> androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        else -> androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    }

    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .heightIn(min = UiTokens.MinTouchTarget),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = animal.earTag,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (animal.nickname.isNotBlank()) {
                    Text(
                        text = animal.nickname,
                        fontSize = 14.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${animal.category} • ${animal.lot} • ${animal.status}",
                    fontSize = 12.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(statusColor, RoundedCornerShape(6.dp))
            )
        }
    }
}