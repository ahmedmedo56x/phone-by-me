package com.phoneby.me.ui.model

data class Contact(
    val id: String,
    val name: String,
    val phoneNumbers: List<String>,
    val emails: List<String>,
    val favorite: Boolean = false,
    val missedCalls: Int = 0
)

data class CallRecord(
    val id: String,
    val contactName: String,
    val phoneNumber: String,
    val type: String, // "Incoming" | "Outgoing" | "Missed" | "Unknown"
    val date: String,
    val duration: String,
    val missed: Boolean = false
)

// Temporary sample data (real provider integration will replace this)
val sampleContacts = listOf(
    Contact("c1", "Alice Johnson", listOf("+1 555-0101", "+1 555-0101"), listOf("alice@example.com"), favorite = true),
    Contact("c2", "Bob Smith", listOf("+1 555-0102"), listOf()),
    Contact("c3", "Carol Davis", listOf("+1 555-0103"), listOf("carol@example.com"), favorite = true),
    Contact("c4", "David Wilson", listOf("+1 555-0104"), listOf()),
    Contact("c5", "Eva Brown", listOf("+1 555-0105", "+1 555-0199"), listOf(), favorite = true)
)

val sampleCalls = listOf(
    CallRecord("r1", "Alice Johnson", "+1 555-0101", "Outgoing", "Today 10:24 AM", "2:35"),
    CallRecord("r2", "Bob Smith", "+1 555-0102", "Incoming", "Yesterday 09:15 AM", "0:45"),
    CallRecord("r3", "Alice Johnson", "+1 555-0101", "Missed", "Yesterday 08:02 AM", "0:00", missed = true),
    CallRecord("r4", "Carol Davis", "+1 555-0103", "Outgoing", "Monday 04:30 PM", "5:12")
)
