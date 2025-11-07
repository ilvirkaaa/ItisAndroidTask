package com.example.firstapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.random.Random
import com.example.firstapp.notification.NotificationHelper
import androidx.navigation.NavController
import com.example.firstapp.ui.viewmodel.NotificationsViewModel
import com.example.firstapp.ui.viewmodel.NotificationImportance
import android.widget.Toast
import com.example.firstapp.R

@Composable
fun NotificationSettingsScreen(navController: NavController, viewModel: NotificationsViewModel = viewModel()) {
    val context = LocalContext.current
    val notificationHelper = NotificationHelper(context)

    val title by viewModel.notificationTitle
    val text by viewModel.notificationText
    val isExpanded by viewModel.expandLongText
    val replyEnabled by viewModel.replyActionEnabled
    val openMain by viewModel.openMainOnClick
    val priority by viewModel.selectedPriority

    var titleError by remember { mutableStateOf(false) }

    // Получаем строки заранее в Composable контексте
    val titleCannotBeEmptyText = stringResource(R.string.title_cannot_be_empty)
    val notificationCreatedText = stringResource(R.string.notification_created)

    Column(Modifier.padding(16.dp)) {
        Text(
            text = stringResource(R.string.notification_settings),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                viewModel.notificationTitle.value = it
                titleError = it.isBlank()
            },
            label = { Text(stringResource(R.string.notification_title)) },
            isError = titleError,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        if (titleError) {
            Text(
                text = stringResource(R.string.title_cannot_be_empty),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = {
                viewModel.notificationText.value = it
                if (it.isBlank()) {
                    viewModel.expandLongText.value = false
                }
            },
            label = { Text(stringResource(R.string.notification_text)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            maxLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = isExpanded,
                onCheckedChange = {
                    if (text.isNotBlank()) viewModel.expandLongText.value = it
                },
                enabled = text.isNotBlank()
            )
            Text(
                stringResource(R.string.expand_long_text),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(stringResource(R.string.priority_label), style = MaterialTheme.typography.bodyMedium)
        PriorityDropdown(
            selectedPriority = priority,
            onPrioritySelected = { viewModel.selectedPriority.value = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = openMain,
                onCheckedChange = { viewModel.openMainOnClick.value = it }
            )
            Text(
                stringResource(R.string.open_main_activity),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Switch(
                checked = replyEnabled,
                onCheckedChange = { viewModel.replyActionEnabled.value = it }
            )
            Text(
                stringResource(R.string.add_reply_action),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isBlank()) {
                    titleError = true
                    Toast.makeText(context, titleCannotBeEmptyText, Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val notificationId = Random.nextInt(1000, 9999)
                notificationHelper.createNotification(
                    id = notificationId,
                    title = title,
                    text = text,
                    priority = priority,
                    openMainOnClick = openMain,
                    replyEnabled = replyEnabled
                )

                viewModel.saveNotification(notificationId, text)

                Toast.makeText(context, String.format(notificationCreatedText, notificationId), Toast.LENGTH_LONG).show()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = title.isNotBlank()
        ) {
            Text(stringResource(R.string.create_notification))
        }
    }
}

@Composable
fun PriorityDropdown(
    selectedPriority: NotificationImportance,
    onPrioritySelected: (NotificationImportance) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val priorities = NotificationImportance.values()

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when(selectedPriority) {
                    NotificationImportance.LOW -> stringResource(R.string.priority_low)
                    NotificationImportance.MEDIUM -> stringResource(R.string.priority_medium)
                    NotificationImportance.HIGH -> stringResource(R.string.priority_high)
                    NotificationImportance.MAX -> stringResource(R.string.priority_max)
                }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            priorities.forEach { priority ->
                DropdownMenuItem(
                    onClick = {
                        onPrioritySelected(priority)
                        expanded = false
                    },
                    text = {
                        Text(
                            text = when(priority) {
                                NotificationImportance.LOW -> stringResource(R.string.priority_low)
                                NotificationImportance.MEDIUM -> stringResource(R.string.priority_medium)
                                NotificationImportance.HIGH -> stringResource(R.string.priority_high)
                                NotificationImportance.MAX -> stringResource(R.string.priority_max)
                            }
                        )
                    }
                )
            }
        }
    }
}
