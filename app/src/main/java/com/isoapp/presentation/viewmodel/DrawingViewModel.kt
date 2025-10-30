package com.isoapp.presentation.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.isoapp.domain.geometry.GeometryCore
import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.DrawingElement
import com.isoapp.domain.model.Point2D
import com.isoapp.domain.usecase.GetDrawingUseCase
import com.isoapp.domain.usecase.SaveDrawingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DrawingViewModel @Inject constructor(
    private val getDrawingUseCase: GetDrawingUseCase,
    private val saveDrawingUseCase: SaveDrawingUseCase
) : ViewModel() {

    private val _drawing = MutableStateFlow(Drawing())
    val drawing: StateFlow<Drawing> = _drawing.asStateFlow()

    private val _selectedElement = MutableStateFlow<DrawingElement?>(null)
    val selectedElement: StateFlow<DrawingElement?> = _selectedElement.asStateFlow()

    fun loadDrawing(id: String) {
        viewModelScope.launch {
            getDrawingUseCase(id)?.let {
                _drawing.value = it
            }
        }
    }

    fun saveDrawing() {
        viewModelScope.launch {
            saveDrawingUseCase(_drawing.value)
        }
    }

    fun addElement(partId: String, position: Point2D) {
        val newElement = DrawingElement(partId = partId, position = position)
        _drawing.update { currentDrawing ->
            currentDrawing.copy(
                elements = currentDrawing.elements.map { it.copy(isSelected = false) } + newElement
            )
        }
        _selectedElement.value = newElement
    }

    fun selectElement(canvasPoint: Point2D) {
        val tolerance = 20.0

        val element = _drawing.value.elements.find {
            GeometryCore.isPointNearElement(canvasPoint, it, tolerance)
        }

        _drawing.update { currentDrawing ->
            currentDrawing.copy(
                elements = currentDrawing.elements.map {
                    it.copy(isSelected = it.id == element?.id)
                }
            )
        }
        _selectedElement.value = element
    }

    fun moveSelectedElement(offset: Offset) {
        _selectedElement.value?.let { selected ->
            val newPosition = Point2D(
                x = selected.position.x + offset.x,
                y = selected.position.y + offset.y
            )

            val updatedElement = selected.copy(position = newPosition)

            _drawing.update { currentDrawing ->
                currentDrawing.copy(
                    elements = currentDrawing.elements.map {
                        if (it.id == selected.id) updatedElement else it
                    }
                )
            }
            _selectedElement.value = updatedElement
        }
    }

    fun updateSelectedElement(updatedElement: DrawingElement) {
        _drawing.update { currentDrawing ->
            currentDrawing.copy(
                elements = currentDrawing.elements.map {
                    if (it.id == updatedElement.id) updatedElement else it
                }
            )
        }
        _selectedElement.value = updatedElement
    }
}
