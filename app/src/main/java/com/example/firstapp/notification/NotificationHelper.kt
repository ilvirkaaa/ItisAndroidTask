package com.example.firstapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.example.firstapp.MainActivity
import com.example.firstapp.AppConstants
import com.example.firstapp.ui.viewmodel.NotificationImportance
import com.example.firstapp.R

class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID = AppConstants.CHANNEL_ID
        const val REPLY_ACTION = AppConstants.REPLY_ACTION
        const val KEY_TEXT_REPLY = AppConstants.KEY_TEXT_REPLY
        const val NOTIFICATION_ID_EXTRA = AppConstants.NOTIFICATION_ID_EXTRA
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_description)
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun createNotification(
        id: Int,
        title: String,
        text: String,
        priority: NotificationImportance,
        openMainOnClick: Boolean,
        replyEnabled: Boolean
    ) {
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(convertPriority(priority))
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (text.isNotEmpty()) {
            notificationBuilder.setStyle(NotificationCompat.BigTextStyle().bigText(text))
        }

        if (openMainOnClick) {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra("title", title)
                putExtra("text", text)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            notificationBuilder.setContentIntent(pendingIntent)
        }

        if (replyEnabled) {
            val replyLabel = context.getString(R.string.reply_label)
            val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY)
                .setLabel(replyLabel)
                .build()

            val replyIntent = Intent(context, ReplyReceiver::class.java).apply {
                putExtra(NOTIFICATION_ID_EXTRA, id)
                action = REPLY_ACTION
            }

            val replyPendingIntent = PendingIntent.getBroadcast(
                context,
                id,
                replyIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            val action = NotificationCompat.Action.Builder(
                android.R.drawable.ic_menu_send,
                replyLabel,
                replyPendingIntent
            ).addRemoteInput(remoteInput).build()

            notificationBuilder.addAction(action)
        }

        notificationManager.notify(id, notificationBuilder.build())
    }

    fun updateNotificationText(
        id: Int,
        newTitle: String,
        newText: String,
        priority: NotificationImportance,
        openMainOnClick: Boolean,
        replyEnabled: Boolean
    ): Boolean {
        val activeNotifications = notificationManager.activeNotifications
        val notificationExists = activeNotifications.any { it.id == id }

        if (notificationExists) {
            createNotification(
                id = id,
                title = newTitle,
                text = newText,
                priority = priority,
                openMainOnClick = openMainOnClick,
                replyEnabled = replyEnabled
            )
            return true
        }
        return false
    }

    private fun convertPriority(importance: NotificationImportance): Int {
        return when (importance) {
            NotificationImportance.LOW -> NotificationCompat.PRIORITY_LOW
            NotificationImportance.MEDIUM -> NotificationCompat.PRIORITY_DEFAULT
            NotificationImportance.HIGH -> NotificationCompat.PRIORITY_HIGH
            NotificationImportance.MAX -> NotificationCompat.PRIORITY_MAX
        }
    }

    fun cancelNotification(id: Int) {
        notificationManager.cancel(id)
    }

    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}

class ReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val remoteInput = RemoteInput.getResultsFromIntent(intent)
        val replyText = remoteInput?.getString(NotificationHelper.KEY_TEXT_REPLY)
        val notificationId = intent.getIntExtra(NotificationHelper.NOTIFICATION_ID_EXTRA, -1)

        if (replyText != null && notificationId != -1) {
            val message = "Ответ на уведомление $notificationId: $replyText"

            MessageManager.saveMessage(context, message)

            NotificationHelper(context).cancelNotification(notificationId)

            android.widget.Toast.makeText(
                context,
                context.getString(R.string.reply_saved, replyText),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }
}
