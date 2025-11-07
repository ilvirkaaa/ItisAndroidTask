package com.example.firstapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firstapp.notification.NotificationHelper
import com.example.firstapp.ui.viewmodel.NotificationsViewModel
import android.widget.Toast
import com.example.firstapp.R

@Composable
fun NotificationEditScreen(viewModel: NotificationsViewModel = viewModel()) {
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    var notificationId by remember { mutableStateOf("") }
    var newText by remember { mutableStateOf("") }

    // Получаем строки заранее в Composable контексте
    val fillAllFieldsText = stringResource(R.string.fill_all_fields)
    val idMustBeNumberText = stringResource(R.string.id_must_be_number)
    val notificationUpdatedText = stringResource(R.string.notification_updated)
    val notificationNotFoundText = stringResource(R.string.notification_not_found)
    val allNotificationsClearedText = stringResource(R.string.all_notifications_cleared)
    val updatedNotificationTitle = stringResource(R.string.updated_notification)

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.edit_notification),
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = notificationId,
            onValueChange = { notificationId = it },
            label = { Text(stringResource(R.string.notification_id)) },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.enter_numeric_id)) }
        )

        OutlinedTextField(
            value = newText,
            onValueChange = { newText = it },
            label = { Text(stringResource(R.string.new_notification_text)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            maxLines = 3
        )

        Button(
            onClick = {
                if (notificationId.isBlank() || newText.isBlank()) {
                    Toast.makeText(
                        context,
                        fillAllFieldsText,
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                val id = notificationId.toIntOrNull()
                if (id == null) {
                    Toast.makeText(
                        context,
                        idMustBeNumberText,
                        Toast.LENGTH_SHORT
                    ).show()
                    return@Button
                }

                val success = notificationHelper.updateNotificationText(
                    id = id,
                    newTitle = updatedNotificationTitle,
                    newText = newText,
                    priority = viewModel.selectedPriority.value,
                    openMainOnClick = viewModel.openMainOnClick.value,
                    replyEnabled = viewModel.replyActionEnabled.value
                )

                if (success) {
                    viewModel.updateNotificationText(id, newText)
                    Toast.makeText(
                        context,
                        notificationUpdatedText,
                        Toast.LENGTH_SHORT
                    ).show()
                    newText = ""
                } else {
                    Toast.makeText(
                        context,
                        notificationNotFoundText,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.update_notification))
        }

        Button(
            onClick = {
                notificationHelper.cancelAllNotifications()
                viewModel.clearNotifications()
                Toast.makeText(
                    context,
                    allNotificationsClearedText,
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        ) {
            Text(stringResource(R.string.clear_all_notifications))
        }
    }
}