package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val email: String,
    val isSimContact: Boolean = false,
    val simSlot: Int = 1, // 1 or 2
    val avatarColor: Int = 0xFF5D11D1.toInt()
)

@Entity(tableName = "sms_messages")
data class SmsMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactNumber: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isIncoming: Boolean = true,
    val simSlot: Int = 1 // 1 or 2
)

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val phoneNumber: String,
    val contactName: String = "",
    val type: String, // "INCOMING", "OUTGOING", "MISSED"
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val simSlot: Int = 1
)

@Entity(tableName = "settings")
data class PhoneSettings(
    @PrimaryKey val id: Int = 1,
    val isSim1Inserted: Boolean = true,
    val isSim2Inserted: Boolean = false,
    val carrier1Name: String = "OppoMobile GP",
    val carrier2Name: String = "Google Fi",
    val phoneNumber1: String = "+1 (555) 019-2831",
    val phoneNumber2: String = "+1 (555) 014-9842",
    val isWifiEnabled: Boolean = true,
    val isMobileDataEnabled: Boolean = true,
    val isBluetoothEnabled: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val wallpaperIndex: Int = 0,
    val isDarkTheme: Boolean = true,
    val screenLockPin: String = "",
    val isDeviceLocked: Boolean = false
)
