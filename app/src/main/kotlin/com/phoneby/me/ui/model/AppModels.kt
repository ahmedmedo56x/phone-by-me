package com.phoneby.me.ui.model

data class Contact(
    val id: String,
    val name: String,
    val phoneNumbers: List<String> = emptyList(),
    val emails: List<String> = emptyList(),
    val favorite: Boolean = false,
    val photoUri: String? = null,
    val company: String = "",
    val address: String = "",
    val birthday: String = "",
    val notes: String = ""
) {
    val firstName: String get() = name.substringBefore(' ').trim()
    val lastName: String get() = name.substringAfter(' ', "").trim()
    val initial: String get() = name.trim().take(1).uppercase()
    val primaryNumber: String get() = phoneNumbers.firstOrNull().orEmpty()
}

data class CallRecord(
    val id: String,
    val contactName: String,
    val phoneNumber: String,
    val type: String, // "Incoming" | "Outgoing" | "Missed"
    val date: String,
    val timeMillis: Long,
    val duration: String,
    val durationSeconds: Long = 0,
    val missed: Boolean = false,
    val isUnknown: Boolean = false,
    val simSlot: Int = -1,
    val contactId: String? = null
)

data class PhoneData(val contacts: List<Contact>, val calls: List<CallRecord>)
