package com.farm.cattlemanager.feature.herd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farm.cattlemanager.core.database.entity.AnimalEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

class HerdViewModel(private val repository: HerdRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: MutableStateFlow<String> = _query

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults = _query
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.observeActive()
            } else {
                repository.searchActiveFlow(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }
}