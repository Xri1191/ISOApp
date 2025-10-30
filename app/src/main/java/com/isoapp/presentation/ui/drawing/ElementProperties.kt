package com.isoapp.presentation.ui.drawing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.isoapp.domain.model.DrawingElement

@Composable
fun ElementProperties(
    element: DrawingElement,
    onUpdate: (DrawingElement) -> Unit,
    modifier: Modifier = Modifier
) {
    var rotation by remember { mutableStateOf(element.rotation.toString()) }

    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text("Eigenschaften", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = rotation,
                onValueChange = {
                    rotation = it
                    onUpdate(element.copy(rotation = it.toDoubleOrNull() ?: 0.0))
                },
                label = { Text("Rotation") },
                modifier = Modifier.fillMaxWidth()
            )
            // Weitere Eigenschaften hier...
        }
    }
}
