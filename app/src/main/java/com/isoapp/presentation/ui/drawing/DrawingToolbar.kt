package com.isoapp.presentation.ui.drawing

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun DrawingToolbar(
    onElementAdded: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier) {
        Column(Modifier.padding(8.dp)) {
            Text("Bauteile", style = MaterialTheme.typography.titleSmall)
            Button(onClick = { onElementAdded("pipe_100") }) {
                Text("Rohr hinzufügen")
            }
        }
    }
}
