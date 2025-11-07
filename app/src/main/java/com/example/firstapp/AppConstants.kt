package com.example.firstapp

object AppConstants {
    // Notification channels
    const val CHANNEL_ID = "default_channel"

    // Intent actions
    const val REPLY_ACTION = "com.example.firstapp.REPLY_ACTION"

    // Intent extras
    const val KEY_TEXT_REPLY = "key_text_reply"
    const val NOTIFICATION_ID_EXTRA = "notification_id"

    // SharedPreferences
    const val PREFS_NAME = "user_messages"
    const val KEY_MESSAGES = "messages"

    // Navigation routes
    const val ROUTE_NOTIFICATION_SETTINGS = "notification_settings"
    const val ROUTE_NOTIFICATION_EDIT = "notification_edit"
    const val ROUTE_USER_MESSAGES = "user_messages"
}