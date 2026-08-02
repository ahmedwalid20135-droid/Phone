package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Contact::class, SmsMessage::class, CallLog::class, PhoneSettings::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phoneDao(): PhoneDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oppo_phone_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDb(database.phoneDao())
                }
            }
        }

        suspend fun populateDb(dao: PhoneDao) {
            // Seed Settings (with 1 SIM card inserted initially)
            val defaultSettings = PhoneSettings(
                id = 1,
                isSim1Inserted = true,
                isSim2Inserted = false,
                carrier1Name = "OppoMobile GP",
                carrier2Name = "Google Fi",
                phoneNumber1 = "+1 (555) 019-2831",
                phoneNumber2 = "+1 (555) 014-9842",
                isWifiEnabled = true,
                isMobileDataEnabled = true,
                isBluetoothEnabled = true,
                isAirplaneMode = false,
                wallpaperIndex = 0,
                isDarkTheme = true,
                screenLockPin = "",
                isDeviceLocked = false
            )
            dao.insertSettings(defaultSettings)

            // Seed Contacts
            val contacts = listOf(
                Contact(name = "Mom", phoneNumber = "+1 (555) 123-4567", email = "mom@family.com", isSimContact = false, avatarColor = 0xFFE91E63.toInt()),
                Contact(name = "John Doe (Oppo Support)", phoneNumber = "1800-OPPO-HELP", email = "support@oppo.com", isSimContact = true, simSlot = 1, avatarColor = 0xFF009688.toInt()),
                Contact(name = "Emma (Friend)", phoneNumber = "+1 (555) 987-6543", email = "emma@friends.org", isSimContact = false, avatarColor = 0xFF9C27B0.toInt()),
                Contact(name = "Google Assistant", phoneNumber = "999-GOOGLE", email = "assistant@google.com", isSimContact = false, avatarColor = 0xFF4285F4.toInt())
            )
            for (c in contacts) {
                dao.insertContact(c)
            }

            // Seed Messages
            val now = System.currentTimeMillis()
            val messages = listOf(
                SmsMessage(contactNumber = "1800-OPPO-HELP", body = "Welcome to your virtual Oppo A9 smartphone simulator! Your simulated SIM card is active.", timestamp = now - 3600000 * 2, isIncoming = true),
                SmsMessage(contactNumber = "1800-OPPO-HELP", body = "Ask our Google Assistant app (powered by Gemini AI) standard questions on the home-screen search or Assistant app!", timestamp = now - 3600000, isIncoming = true),
                SmsMessage(contactNumber = "+1 (555) 123-4567", body = "Hey, are you enjoying your new Oppo A9 simulator? It looks awesome!", timestamp = now - 600000, isIncoming = true),
                SmsMessage(contactNumber = "+1 (555) 123-4567", body = "Yes! I can even customize the wallpapers, use the dialer, and chat with generative Google apps!", timestamp = now - 300000, isIncoming = false)
            )
            for (m in messages) {
                dao.insertMessage(m)
            }

            // Seed Call Logs
            val callLogs = listOf(
                CallLog(phoneNumber = "+1 (555) 123-4567", contactName = "Mom", type = "INCOMING", timestamp = now - 1800000 * 3, durationSeconds = 120, simSlot = 1),
                CallLog(phoneNumber = "+1 (555) 987-6543", contactName = "Emma (Friend)", type = "OUTGOING", timestamp = now - 1800000 * 2, durationSeconds = 45, simSlot = 1),
                CallLog(phoneNumber = "+1 (555) 123-4567", contactName = "Mom", type = "MISSED", timestamp = now - 900000, durationSeconds = 0, simSlot = 1)
            )
            for (cl in callLogs) {
                dao.insertCallLog(cl)
            }
        }
    }
}
