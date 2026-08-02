package com.example.data

import kotlinx.coroutines.flow.Flow

class PhoneRepository(private val dao: PhoneDao) {
    // --- Contacts ---
    val allContacts: Flow<List<Contact>> = dao.getAllContacts()

    suspend fun insertContact(contact: Contact) = dao.insertContact(contact)
    suspend fun deleteContact(contact: Contact) = dao.deleteContact(contact)
    suspend fun getContactByNumber(number: String): Contact? = dao.getContactByNumber(number)

    // --- Messages ---
    val allMessages: Flow<List<SmsMessage>> = dao.getAllMessages()

    fun getMessagesForNumber(number: String): Flow<List<SmsMessage>> = dao.getMessagesForNumber(number)
    suspend fun insertMessage(message: SmsMessage) = dao.insertMessage(message)
    suspend fun deleteConversation(number: String) = dao.deleteConversation(number)

    // --- Call Logs ---
    val allCallLogs: Flow<List<CallLog>> = dao.getAllCallLogs()

    suspend fun insertCallLog(callLog: CallLog) = dao.insertCallLog(callLog)
    suspend fun clearCallLogs() = dao.clearCallLogs()

    // --- Settings ---
    val settingsFlow: Flow<PhoneSettings?> = dao.getSettingsFlow()

    suspend fun getSettingsDirect(): PhoneSettings? = dao.getSettingsDirect()
    suspend fun saveSettings(settings: PhoneSettings) = dao.insertSettings(settings)
}
