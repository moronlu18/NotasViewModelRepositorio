package com.example.notas.ui.base.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.notas.R

@Preview(showBackground = true)
@Composable
private fun LoadingUiPreview() {
    LoadingUi()
}

/**
 * PANTALLA DE CARGA
 *
 * Rueda de progreso + texto. Se muestra mientras el estado es ProgressState.IsLoading.
 */
@Composable
fun LoadingUi() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.size(16.dp))
            Text(text = stringResource(id = R.string.progress_message))
        }
    }
}
