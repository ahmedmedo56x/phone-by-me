package com.phoneby.me.data

import android.content.ContentProviderOperation
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.ContactsContract
import android.provider.Telephony
import com.phoneby.me.ui.model.CallRecord
import com.phoneby.me.ui.model.Contact
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.ArrayList
import java.util.Date
import java.util.LinkedHashMap
import java.util.Locale

object PhoneRepository {
    private const val BLOCKED_PREFS = "phone_by_me_blocked"
    private lateinit var context: Context
    private val manualChanges = MutableSharedFlow<Int>(extraBufferCapacity = 4)

    fun notifyDataChanged() { manualChanges.tryEmit(1) }

    fun init(ctx: Context) {
        context = ctx.applicationContext
    }

    fun normalizeNumber(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (raw.trim().startsWith("+")) "+$digits" else digits
    }

    fun digitsOf(raw: String): String = normalizeNumber(raw).removePrefix("+").takeLast(10)

    fun formatNumber(raw: String): String = when (SettingsStoreFormat.current()) {
        "International" -> if (normalizeNumber(raw).startsWith("+")) normalizeNumber(raw) else "+${digitsOf(raw)}"
        else -> raw
    }

    /** T9/prefix match against a contact name or any of its phone numbers. */
    fun matchesQuery(contact: Contact, query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.trim().lowercase(Locale.getDefault())
        val qDigits = q.filter { it.isDigit() }
        if (contact.name.lowercase(Locale.getDefault()).contains(q)) return true
        if (contact.company.lowercase(Locale.getDefault()).contains(q)) return true
        if (contact.phoneNumbers.any { it.contains(q) || it.filter { c -> c.isDigit() }.contains(qDigits) }) return true
        if (qDigits.length >= 2 && contact.name.split(Regex("\\s+")).any { word -> t9(word) == qDigits }) return true
        return false
    }

    private fun t9(word: String): String {
        val map = mapOf(
            'a' to "2", 'b' to "2", 'c' to "2", 'd' to "3", 'e' to "3", 'f' to "3",
            'g' to "4", 'h' to "4", 'i' to "4", 'j' to "5", 'k' to "5", 'l' to "5",
            'm' to "6", 'n' to "6", 'o' to "6", 'p' to "7", 'q' to "7", 'r' to "7",
            's' to "7", 't' to "8", 'u' to "8", 'v' to "8", 'w' to "9", 'x' to "9",
            'y' to "9", 'z' to "9"
        )
        return word.lowercase(Locale.getDefault()).mapNotNull { map[it] }.joinToString("")
    }

    fun contacts(): List<Contact> {
        if (!::context.isInitialized) return emptyList()
        val resolver = context.contentResolver
        val map = LinkedHashMap<String, MutableContact>()
        val phoneProjection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.STARRED,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )
        try {
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                phoneProjection, null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(phoneProjection[0])
                val nameIdx = cursor.getColumnIndex(phoneProjection[1])
                val numIdx = cursor.getColumnIndex(phoneProjection[2])
                val starIdx = cursor.getColumnIndex(phoneProjection[3])
                val photoIdx = cursor.getColumnIndex(phoneProjection[4])
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx) ?: continue
                    val name = cursor.getString(nameIdx) ?: continue
                    val number = cursor.getString(numIdx) ?: continue
                    val entry = map.getOrPut(id) {
                        MutableContact(id, name, cursor.getString(starIdx) == "1", cursor.getString(photoIdx))
                    }
                    if (number.isNotBlank() && !entry.numbers.contains(number)) entry.numbers.add(number)
                }
            }
            val details = HashMap<String, ContactDetails>()
            resolver.query(
                ContactsContract.Data.CONTENT_URI,
                arrayOf(ContactsContract.Data.CONTACT_ID, ContactsContract.Data.MIMETYPE, ContactsContract.Data.DATA1),
                "${ContactsContract.Data.MIMETYPE} IN (?, ?, ?, ?, ?)",
                arrayOf(
                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
                    ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE
                ),
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.Data.CONTACT_ID)
                val mimeIdx = cursor.getColumnIndex(ContactsContract.Data.MIMETYPE)
                val dataIdx = cursor.getColumnIndex(ContactsContract.Data.DATA1)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx) ?: continue
                    val mime = cursor.getString(mimeIdx) ?: continue
                    val data = cursor.getString(dataIdx) ?: continue
                    val d = details.getOrPut(id) { ContactDetails() }
                    when (mime) {
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> if (data.isNotBlank() && !d.emails.contains(data)) d.emails.add(data)
                        ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> if (d.company.isBlank()) d.company = data
                        ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE -> if (d.address.isBlank()) d.address = data
                        ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE -> if (d.birthday.isBlank()) d.birthday = data
                        ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE -> if (d.notes.isBlank()) d.notes = data
                    }
                }
            }
            return map.values.map { mc ->
                val d = details[mc.id]
                Contact(
                    id = mc.id,
                    name = mc.name,
                    phoneNumbers = mc.numbers,
                    emails = d?.emails ?: emptyList(),
                    favorite = mc.favorite,
                    photoUri = mc.photoUri,
                    company = d?.company.orEmpty(),
                    address = d?.address.orEmpty(),
                    birthday = d?.birthday.orEmpty(),
                    notes = d?.notes.orEmpty()
                )
            }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        } catch (_: SecurityException) {
            return emptyList()
        }
    }

    fun callLogs(contacts: List<Contact> = contacts()): List<CallRecord> {
        if (!::context.isInitialized) return emptyList()
        val byDigits = HashMap<String, Pair<String, String>>()
        contacts.forEach { c ->
            c.phoneNumbers.forEach { n ->
                val d = digitsOf(n)
                if (d.length >= 7) byDigits[d] = c.name to c.id
            }
        }
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION,
            CallLog.Calls.TYPE
        )
        val dateFmt = SimpleDateFormat("MMM d", Locale.getDefault())
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val result = ArrayList<CallRecord>()
        try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI, projection, null, null, CallLog.Calls.DATE + " DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(projection[0])
                val numIdx = cursor.getColumnIndex(projection[1])
                val nameIdx = cursor.getColumnIndex(projection[2])
                val dateIdx = cursor.getColumnIndex(projection[3])
                val durIdx = cursor.getColumnIndex(projection[4])
                val typeIdx = cursor.getColumnIndex(projection[5])
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idIdx)
                    val number = cursor.getString(numIdx) ?: ""
                    val cached = cursor.getString(nameIdx)
                    val matched = byDigits[digitsOf(number)]
                    val resolved = if (!cached.isNullOrBlank()) cached else matched?.first.orEmpty()
                    val millis = cursor.getLong(dateIdx)
                    val durationSec = cursor.getLong(durIdx)
                    val type = when (cursor.getInt(typeIdx)) {
                        CallLog.Calls.INCOMING_TYPE -> "Incoming"
                        CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                        CallLog.Calls.MISSED_TYPE, CallLog.Calls.REJECTED_TYPE, CallLog.Calls.BLOCKED_TYPE -> "Missed"
                        else -> "Incoming"
                    }
                    result.add(
                        CallRecord(
                            id = id,
                            contactName = resolved.ifBlank { number.ifBlank { "Unknown" } },
                            phoneNumber = number,
                            type = type,
                            date = "${dateFmt.format(Date(millis))} · ${timeFmt.format(Date(millis))}",
                            timeMillis = millis,
                            duration = "%d:%02d".format(durationSec / 60, durationSec % 60),
                            durationSeconds = durationSec,
                            missed = type == "Missed",
                            isUnknown = resolved.isBlank(),
                            contactId = matched?.second
                        )
                    )
                    if (result.size >= 250) break
                }
            }
        } catch (_: SecurityException) {
            return emptyList()
        }
        return result
    }

    fun dataChanges(): Flow<Int> = merge(providerChanges(), manualChanges)

    private fun providerChanges(): Flow<Int> = callbackFlow {
        var version = 0
        val handler = Handler(Looper.getMainLooper())
        val observer = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                trySend(++version)
            }
        }
        try {
            context.contentResolver.registerContentObserver(CallLog.Calls.CONTENT_URI, true, observer)
            context.contentResolver.registerContentObserver(ContactsContract.Contacts.CONTENT_URI, true, observer)
            context.contentResolver.registerContentObserver(ContactsContract.Data.CONTENT_URI, true, observer)
        } catch (_: SecurityException) { }
        trySend(++version)
        awaitClose { context.contentResolver.unregisterContentObserver(observer) }
    }

    fun placeCall(number: String): Boolean {
        if (!::context.isInitialized || number.isBlank()) return false
        val allowed = context.checkCallingOrSelfPermission(android.Manifest.permission.CALL_PHONE) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        val action = if (allowed) Intent.ACTION_CALL else Intent.ACTION_DIAL
        val intent = Intent(action, Uri.parse("tel:" + Uri.encode(number)))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            allowed
        } catch (_: Exception) {
            false
        }
    }

    fun sendSms(number: String, body: String = "") {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number)))
            .putExtra("sms_body", body)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(intent) } catch (_: Exception) { }
    }

    fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try { context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: Exception) { }
    }

    fun deleteCallRecord(id: String): Boolean {
        if (!::context.isInitialized) return false
        return try {
            context.contentResolver.delete(CallLog.Calls.CONTENT_URI, "${CallLog.Calls._ID}=?", arrayOf(id))
                .let { it > 0 }.also { if (it) notifyDataChanged() }
        } catch (_: SecurityException) { false }
    }

    fun setFavorite(contactId: String, favorite: Boolean): Boolean {
        if (!::context.isInitialized) return false
        return try {
            val values = ContentValues().apply { put(ContactsContract.Contacts.STARRED, if (favorite) 1 else 0) }
            context.contentResolver.update(
                ContactsContract.Contacts.CONTENT_URI, values,
                "${ContactsContract.Contacts._ID}=?", arrayOf(contactId)
            ).let { it > 0 }.also { if (it) notifyDataChanged() }
        } catch (_: SecurityException) { false }
    }

    fun setStarredByNumber(number: String, favorite: Boolean) {
        val contact = contacts().firstOrNull { c -> c.phoneNumbers.any { digitsOf(it) == digitsOf(number) } }
        if (contact != null) setFavorite(contact.id, favorite)
    }

    fun saveContact(
        contactId: String?,
        firstName: String,
        lastName: String,
        company: String,
        phones: List<String>,
        emails: List<String>,
        address: String,
        birthday: String,
        notes: String,
        accountType: String? = null,
        accountName: String? = null
    ): String? {
        if (!::context.isInitialized) return null
        val ops = ArrayList<ContentProviderOperation>()
        var rawContactId: Long? = null
        val resolvedId: String?

        if (contactId != null) {
            val raw = queryRawContactId(contactId) ?: return null
            rawContactId = raw
            resolvedId = contactId
            ops.add(
                ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI)
                    .withSelection("${ContactsContract.Data.RAW_CONTACT_ID}=?", arrayOf(raw.toString()))
                    .build()
            )
        } else {
            val insertRaw = ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, accountType)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, accountName)
                .build()
            ops.add(insertRaw)
            resolvedId = null
        }

        fun addData(mime: String, vararg values: Pair<String, String?>) {
            val builder = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            if (rawContactId != null) builder.withValue(ContactsContract.Data.RAW_CONTACT_ID, rawContactId)
            else builder.withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
            builder.withValue(ContactsContract.Data.MIMETYPE, mime)
            values.forEach { (k, v) -> builder.withValue(k, v) }
            ops.add(builder.build())
        }

        val displayName = listOf(firstName.trim(), lastName.trim()).filter { it.isNotEmpty() }.joinToString(" ")
        if (displayName.isEmpty() && phones.isEmpty() && emails.isEmpty()) return null

        addData(
            ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
            ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME to firstName.trim(),
            ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME to lastName.trim(),
            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME to displayName
        )
        phones.filter { it.isNotBlank() }.forEach { number ->
            addData(
                ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Phone.NUMBER to number.trim(),
                ContactsContract.CommonDataKinds.Phone.TYPE to ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE.toString()
            )
        }
        emails.filter { it.isNotBlank() }.forEach { email ->
            addData(
                ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Email.DATA to email.trim(),
                ContactsContract.CommonDataKinds.Email.TYPE to ContactsContract.CommonDataKinds.Email.TYPE_HOME.toString()
            )
        }
        if (company.isNotBlank()) {
            addData(
                ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Organization.COMPANY to company.trim()
            )
        }
        if (address.isNotBlank()) {
            addData(
                ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.StructuredPostal.STREET to address.trim(),
                ContactsContract.CommonDataKinds.StructuredPostal.TYPE to ContactsContract.CommonDataKinds.StructuredPostal.TYPE_HOME.toString()
            )
        }
        if (birthday.isNotBlank()) {
            addData(
                ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Event.DATA to birthday.trim(),
                ContactsContract.CommonDataKinds.Event.TYPE to ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY.toString()
            )
        }
        if (notes.isNotBlank()) {
            addData(
                ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
                ContactsContract.CommonDataKinds.Note.NOTE to notes.trim()
            )
        }
        return try {
            val results = context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
            notifyDataChanged()
            if (resolvedId != null) resolvedId
            else results.firstOrNull()?.uri?.lastPathSegment
        } catch (_: Exception) {
            null
        }
    }

    private fun queryRawContactId(contactId: String): Long? {
        context.contentResolver.query(
            ContactsContract.RawContacts.CONTENT_URI,
            arrayOf(ContactsContract.RawContacts._ID),
            "${ContactsContract.RawContacts.CONTACT_ID}=?",
            arrayOf(contactId), null
        )?.use { c ->
            if (c.moveToFirst()) return c.getLong(0)
        }
        return null
    }

    fun deleteContact(contactId: String): Boolean {
        if (!::context.isInitialized) return false
        return try {
            context.contentResolver.delete(
                ContactsContract.Contacts.CONTENT_URI,
                "${ContactsContract.Contacts._ID}=?", arrayOf(contactId)
            ).let { it > 0 }.also { if (it) notifyDataChanged() }
        } catch (_: SecurityException) { false }
    }

    fun blockedNumbers(): Set<String> {
        if (!::context.isInitialized) return emptySet()
        return context.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
            .getStringSet("blocked", emptySet()) ?: emptySet()
    }

    fun blockNumber(number: String) {
        if (!::context.isInitialized || number.isBlank()) return
        val set = blockedNumbers().toMutableSet()
        set.add(number.trim())
        context.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet("blocked", set).apply()
        notifyDataChanged()
    }

    fun unblockNumber(number: String) {
        if (!::context.isInitialized) return
        val set = blockedNumbers().toMutableSet()
        set.removeAll { digitsOf(it) == digitsOf(number) }
        context.getSharedPreferences(BLOCKED_PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet("blocked", set).apply()
        notifyDataChanged()
    }

    fun isBlocked(number: String): Boolean {
        val incoming = digitsOf(number)
        if (incoming.length < 7) return false
        return blockedNumbers().any { digitsOf(it) == incoming }
    }

    fun isDefaultDialer(): Boolean {
        if (!::context.isInitialized || android.os.Build.VERSION.SDK_INT < 29) return true
        val roleManager = context.getSystemService(android.app.role.RoleManager::class.java) ?: return false
        return roleManager.isRoleHeld(android.app.role.RoleManager.ROLE_DIALER)
    }

    var requestDefaultDialer: (() -> Unit)? = null
    var requestPermissions: (() -> Unit)? = null

    private class MutableContact(
        val id: String, val name: String, val favorite: Boolean, val photoUri: String?
    ) {
        val numbers = ArrayList<String>()
    }

    private class ContactDetails {
        val emails = ArrayList<String>()
        var company = ""
        var address = ""
        var birthday = ""
        var notes = ""
    }
}

private object SettingsStoreFormat {
    fun current(): String = com.phoneby.me.ui.settings.SettingsStore.numberFormat
}
