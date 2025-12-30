package com.example.firstapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.firstapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortBottomSheet(
    onDismiss: () -> Unit,
    onSortSelected: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.sort_bottom_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SortOptionItem(
                label = stringResource(R.string.sort_title),
                onClick = {
                    onSortSelected("title")
                    onDismiss()
                }
            )

            SortOptionItem(
                label = stringResource(R.string.sort_artist),
                onClick = {
                    onSortSelected("artist")
                    onDismiss()
                }
            )

            SortOptionItem(
                label = stringResource(R.string.sort_genre),
                onClick = {
                    onSortSelected("genre")
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun SortOptionItem(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(text = label)
    }
}