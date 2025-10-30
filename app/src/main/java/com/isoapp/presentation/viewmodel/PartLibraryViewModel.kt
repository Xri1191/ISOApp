package com.isoapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isoapp.domain.model.Part
import com.isoapp.domain.usecase.GetPartsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PartLibraryViewModel @Inject constructor(
    private val getPartsUseCase: GetPartsUseCase
) : ViewModel() {

    private val _parts = MutableStateFlow<List<Part>>(emptyList())
    val parts: StateFlow<List<Part>> = _parts.asStateFlow()

    init {
        loadParts()
    }

    fun loadParts() {
        viewModelScope.launch {
            getPartsUseCase().collect {
                _parts.value = it
            }
        }
    }
}
