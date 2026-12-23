package com.farm.cattlemanager.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.farm.cattlemanager.feature.calendar.CalendarScreen
import com.farm.cattlemanager.feature.feed.FeedScreen
import com.farm.cattlemanager.feature.herd.AnimalDetailScreen
import com.farm.cattlemanager.feature.herd.HerdScreen
import com.farm.cattlemanager.feature.today.TodayScreen
import com.farm.cattlemanager.core.ui.UiTokens
import com.farm.cattlemanager.navigation.AppDestination

@Composable
fun FarmApp() {
    var selectedName by rememberSaveable { mutableStateOf(AppDestination.TODAY.name) }
    val selected = AppDestination.valueOf(selectedName)
    var detailAnimalId by remember { mutableStateOf<String?>(null) }

    FarmScaffold(
        selected = selected,
        onSelect = { selectedName = it.name },
    ) {
        if (detailAnimalId != null) {
            AnimalDetailScreen(
                animalId = detailAnimalId!!,
                onBack = { detailAnimalId = null },
            )
        } else {
            when (selected) {
                AppDestination.TODAY -> TodayScreen()
                AppDestination.HERD -> HerdScreen(onAnimalClick = { id -> detailAnimalId = id })
                AppDestination.CALENDAR -> CalendarScreen()
                AppDestination.FEED -> FeedScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmScaffold(
    selected: AppDestination,
    onSelect: (AppDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = selected.label,
                        fontSize = UiTokens.FontSizeLG,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                    titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars),
            )
        },
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == selected,
                        onClick = { onSelect(destination) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        label = { Text(destination.label, fontSize = 12.sp) },
                        modifier = Modifier
                            .heightIn(min = UiTokens.MinTouchTarget)
                            .testTag("nav_${destination.name}"),
                    )
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            content()
        }
    }
}
