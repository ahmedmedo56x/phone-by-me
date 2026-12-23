package com.phoneby.me.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import com.phoneby.me.ui.settings.SettingsStore
import java.util.Locale

data class Strings(
    val calls: String,
    val contacts: String,
    val keypad: String,
    val search: String,
    val settings: String,
    val edit: String,
    val done: String,
    val cancel: String,
    val filter: String,
    val favorites: String,
    val recentCalls: String,
    val noCalls: String,
    val all: String,
    val missed: String,
    val incoming: String,
    val outgoing: String,
    val unknown: String,
    val incomingCall: String,
    val accept: String,
    val decline: String,
    val endCall: String,
    val call: String,
    val message: String,
    val share: String,
    val copy: String,
    val copied: String,
    val delete: String,
    val callBack: String,
    val createContact: String,
    val addToExisting: String,
    val blockNumber: String,
    val unblock: String,
    val blockedNumbers: String,
    val blocked: String,
    val noBlocked: String,
    val duration: String,
    val type: String,
    val date: String,
    val sim: String,
    val newContact: String,
    val editContact: String,
    val myCard: String,
    val searchContacts: String,
    val searchHint: String,
    val recentSearches: String,
    val suggestedContacts: String,
    val searchGuidance: String,
    val searchGuidanceBody: String,
    val noResults: String,
    val phoneNumbers: String,
    val emailAddresses: String,
    val address: String,
    val birthday: String,
    val organization: String,
    val notes: String,
    val addFavorite: String,
    val removeFavorite: String,
    val shareContact: String,
    val editLabels: ContactEditLabels,
    val profile: ContactProfileLabels,
    val keypadLabels: KeypadLabels,
    val settingsMain: SettingsMainLabels,
    val general: GeneralLabels,
    val appearance: AppearanceLabels,
    val callsSettings: CallsSettingsLabels,
    val incomingSettings: IncomingSettingsLabels,
    val contactsSettings: ContactsSettingsLabels,
    val notificationsSettings: NotificationsSettingsLabels,
    val privacy: PrivacyLabels,
    val about: AboutLabels,
    val confirmTitle: String,
    val confirmBody: String,
    val confirmCallTitle: String,
    val confirmCallBody: String,
    val resetDone: String,
    val permissionNeeded: String,
    val grantPermissions: String,
    val setDefaultDialer: String,
    val defaultDialerActive: String,
    val addNumber: String,
    val enterNumber: String,
    val activeCall: String,
    val mute: String,
    val speaker: String,
    val hold: String,
    val keypadAction: String,
    val addCall: String,
    val unmute: String,
    val resume: String,
    val back: String,
    val accepted: String
)

data class ContactEditLabels(
    val firstName: String, val lastName: String, val company: String, val phone: String,
    val addPhone: String, val email: String, val addEmail: String, val fieldAddress: String,
    val fieldBirthday: String, val fieldNotes: String, val addPhoto: String, val saved: String,
    val saveFailed: String
)

data class ContactProfileLabels(
    val call: String, val message: String, val share: String, val addFavorite: String,
    val removeFavorite: String, val shareContact: String, val editContact: String,
    val blockContact: String, val unblockContact: String, val deleteContact: String,
    val deleteConfirm: String
)

data class KeypadLabels(
    val enterNumber: String, val copy: String, val paste: String, val sim: String
)

data class SettingsMainLabels(
    val general: String, val generalSub: String, val appearance: String, val appearanceSub: String,
    val calls: String, val callsSub: String, val incoming: String, val incomingSub: String,
    val contacts: String, val contactsSub: String, val notifications: String, val notificationsSub: String,
    val privacy: String, val privacySub: String, val blocked: String, val blockedSub: String,
    val about: String, val aboutSub: String
)

data class GeneralLabels(
    val language: String, val languageSub: String, val nameSorting: String, val nameSortingSub: String,
    val nameDisplay: String, val nameDisplaySub: String, val numberFormat: String, val numberFormatSub: String,
    val confirmBeforeCall: String, val confirmBeforeCallSub: String, val defaultSim: String, val defaultSimSub: String,
    val defaultDialer: String, val defaultDialerSub: String, val resetSettings: String, val resetSettingsSub: String
)

data class AppearanceLabels(
    val theme: String, val light: String, val dark: String, val system: String,
    val accent: String, val fontSize: String, val photoSize: String, val density: String,
    val animations: String
)

data class CallsSettingsLabels(
    val history: String, val historySub: String, val showMissed: String, val showMissedSub: String,
    val showUnknown: String, val showUnknownSub: String, val confirmCall: String, val confirmCallSub: String,
    val quickCall: String, val quickCallSub: String, val defaultSim: String, val defaultSimSub: String
)

data class IncomingSettingsLabels(
    val presentation: String, val presentationSub: String, val callerInfo: String, val callerInfoSub: String,
    val unknownHandling: String, val unknownHandlingSub: String, val notifications: String, val notificationsSub: String,
    val screening: String, val screeningSub: String
)

data class ContactsSettingsLabels(
    val sort: String, val displayOrder: String, val defaultAccount: String, val photoDisplay: String,
    val favoritesFirst: String, val importContacts: String, val importAction: String
)

data class NotificationsSettingsLabels(
    val incoming: String, val incomingSub: String, val missed: String, val missedSub: String,
    val visibility: String, val vibration: String, val vibrationSub: String, val sound: String, val dnd: String
)

data class PrivacyLabels(
    val phone: String, val contacts: String, val callLog: String, val notifications: String,
    val granted: String, val notGranted: String, val openSettings: String, val localData: String,
    val clearLocalData: String, val privacyInfo: String
)

data class AboutLabels(
    val developer: String, val privacyPolicy: String, val terms: String, val licenses: String, val feedback: String
)

private val en = Strings(
    calls = "Calls", contacts = "Contacts", keypad = "Keypad", search = "Search", settings = "Settings",
    edit = "Edit", done = "Done", cancel = "Cancel", filter = "Filter", favorites = "Favorites",
    recentCalls = "Recent Calls", noCalls = "No calls to show", all = "All", missed = "Missed",
    incoming = "Incoming", outgoing = "Outgoing", unknown = "Unknown", incomingCall = "Incoming call",
    accept = "Accept", decline = "Decline", endCall = "End Call", call = "Call", message = "Message",
    share = "Share", copy = "Copy", copied = "Copied", delete = "Delete", callBack = "Call Back",
    createContact = "Create Contact", addToExisting = "Add to Existing", blockNumber = "Block Number",
    unblock = "Unblock", blockedNumbers = "Blocked Numbers", blocked = "Blocked", noBlocked = "No blocked numbers",
    duration = "Duration", type = "Type", date = "Date", sim = "SIM",
    newContact = "New Contact", editContact = "Edit Contact", myCard = "My Card",
    searchContacts = "Search Contacts", searchHint = "Search contacts, calls, numbers",
    recentSearches = "Recent Searches", suggestedContacts = "Suggested Contacts",
    searchGuidance = "Search Guidance", searchGuidanceBody = "Search across contacts, recent calls, and phone numbers.",
    noResults = "No results", phoneNumbers = "Phone Numbers", emailAddresses = "Email Addresses",
    address = "Address", birthday = "Birthday", organization = "Organization", notes = "Notes",
    addFavorite = "Add to Favorites", removeFavorite = "Remove from Favorites", shareContact = "Share Contact",
    confirmTitle = "Confirm", confirmBody = "Are you sure?", confirmCallTitle = "Start call?",
    confirmCallBody = "Call this number?", resetDone = "Settings restored",
    permissionNeeded = "Permissions needed to show your calls and contacts",
    grantPermissions = "Grant Permissions", setDefaultDialer = "Set as Default Dialer",
    defaultDialerActive = "Default dialer active", addNumber = "Add Number", enterNumber = "Enter number",
    activeCall = "Active Call", mute = "Mute", speaker = "Speaker", hold = "Hold",
    keypadAction = "Keypad", addCall = "Add Call", unmute = "Unmute", resume = "Resume", back = "Back",
    accepted = "Done",
    editLabels = ContactEditLabels("First Name", "Last Name", "Company", "Phone", "Add Phone", "Email",
        "Add Email", "Address", "Birthday", "Notes", "Add Photo", "Contact saved", "Could not save contact"),
    profile = ContactProfileLabels("Call", "Message", "Share", "Add to Favorites", "Remove from Favorites",
        "Share Contact", "Edit Contact", "Block Contact", "Unblock Contact", "Delete Contact", "Delete this contact?"),
    settingsMain = SettingsMainLabels("General", "Language, sorting, and behavior", "Appearance", "Theme, accent, and display",
        "Calls", "History, screening, and behavior", "Incoming Calls", "Presentation and screening",
        "Contacts", "Directory and permissions", "Notifications", "Channels and preferences",
        "Privacy & Permissions", "Access and data", "Blocked Contacts", "Manage blocked numbers",
        "About", "App information"),
    general = GeneralLabels("Application Language", "Choose the display language", "Name Sorting", "Sort contacts alphabetically",
        "Name Display Order", "First or last name first", "Number Formatting", "National or international format",
        "Confirm Before Calling", "Ask before starting a call", "Default SIM", "Preferred SIM for calls",
        "Set as Default Dialer", "Handle incoming and outgoing calls", "Reset Settings", "Restore default values"),
    appearance = AppearanceLabels("Theme Selection", "Light", "Dark", "System", "Accent Color", "Font Size",
        "Contact Photo Size", "Interface Density", "Animation Preferences"),
    callsSettings = CallsSettingsLabels("Call History", "Show call log entries", "Show Missed Calls", "Display missed calls",
        "Show Unknown Numbers", "Display unknown callers", "Confirm Before Calling", "Ask before calling",
        "Quick Call Behavior", "One-tap redial", "Default SIM", "Preferred SIM for calls"),
    incomingSettings = IncomingSettingsLabels("Incoming Call Presentation", "Full-screen incoming call",
        "Caller Information", "Show caller details", "Unknown Caller Handling", "Screen unknown callers",
        "Notification Preferences", "Notify for incoming calls", "Call Screening Support", "Android call blocking and screening"),
    contactsSettings = ContactsSettingsLabels("Sort Contacts", "Display Order", "Default Contact Account",
        "Contact Photo Display", "Show Favorites First", "Import Contacts", "Open Contacts Import"),
    notificationsSettings = NotificationsSettingsLabels("Incoming Call Notifications", "Alert for incoming calls",
        "Missed Call Notifications", "Notify about missed calls", "Notification Visibility", "Vibration",
        "Vibrate on calls", "Notification Sound", "Do Not Disturb"),
    privacy = PrivacyLabels("Phone", "Contacts", "Call History", "Notifications", "Granted", "Not granted",
        "Open Settings", "Local Data", "Clear Local Data", "App data stays on this device"),
    about = AboutLabels("Developer", "Privacy Policy", "Terms of Use", "Open Source Licenses", "Send Feedback"),
    keypadLabels = KeypadLabels("Enter a number", "Copy", "Paste", "SIM")
)

private val ar = Strings(
    calls = "المكالمات", contacts = "جهات الاتصال", keypad = "لوحة الأرقام", search = "بحث", settings = "الإعدادات",
    edit = "تعديل", done = "تم", cancel = "إلغاء", filter = "تصفية", favorites = "المفضلة",
    recentCalls = "المكالمات الأخيرة", noCalls = "لا توجد مكالمات", all = "الكل", missed = "فائتة",
    incoming = "واردة", outgoing = "صادرة", unknown = "غير معروف", incomingCall = "مكالمة واردة",
    accept = "قبول", decline = "رفض", endCall = "إنهاء المكالمة", call = "اتصال", message = "رسالة",
    share = "مشاركة", copy = "نسخ", copied = "تم النسخ", delete = "حذف", callBack = "إعادة الاتصال",
    createContact = "إنشاء جهة اتصال", addToExisting = "إضافة إلى جهة موجودة", blockNumber = "حظر الرقم",
    unblock = "إلغاء الحظر", blockedNumbers = "الأرقام المحظورة", blocked = "محظور", noBlocked = "لا توجد أرقام محظورة",
    duration = "المدة", type = "النوع", date = "التاريخ", sim = "شريحة",
    newContact = "جهة اتصال جديدة", editContact = "تعديل جهة الاتصال", myCard = "بطاقتي",
    searchContacts = "البحث في جهات الاتصال", searchHint = "ابحث في جهات الاتصال والمكالمات والأرقام",
    recentSearches = "عمليات البحث الأخيرة", suggestedContacts = "جهات اتصال مقترحة",
    searchGuidance = "إرشادات البحث", searchGuidanceBody = "ابحث في جهات الاتصال والمكالمات الأخيرة وأرقام الهواتف.",
    noResults = "لا توجد نتائج", phoneNumbers = "أرقام الهواتف", emailAddresses = "البريد الإلكتروني",
    address = "العنوان", birthday = "تاريخ الميلاد", organization = "الشركة", notes = "ملاحظات",
    addFavorite = "إضافة إلى المفضلة", removeFavorite = "إزالة من المفضلة", shareContact = "مشاركة جهة الاتصال",
    confirmTitle = "تأكيد", confirmBody = "هل أنت متأكد؟", confirmCallTitle = "بدء المكالمة؟",
    confirmCallBody = "هل تريد الاتصال بهذا الرقم؟", resetDone = "تمت استعادة الإعدادات",
    permissionNeeded = "الأذونات مطلوبة لعرض المكالمات وجهات الاتصال",
    grantPermissions = "منح الأذونات", setDefaultDialer = "تعيين كتطبيق اتصال افتراضي",
    defaultDialerActive = "تطبيق الاتصال الافتراضي نشط", addNumber = "إضافة رقم", enterNumber = "أدخل رقماً",
    activeCall = "مكالمة جارية", mute = "كتم", speaker = "مكبر الصوت", hold = "تعليق",
    keypadAction = "لوحة الأرقام", addCall = "إضافة مكالمة", unmute = "إلغاء الكتم", resume = "استئناف",
    back = "رجوع", accepted = "تم",
    editLabels = ContactEditLabels("الاسم الأول", "اسم العائلة", "الشركة", "الهاتف", "إضافة هاتف", "البريد الإلكتروني",
        "إضافة بريد", "العنوان", "تاريخ الميلاد", "الملاحظات", "إضافة صورة", "تم حفظ جهة الاتصال", "تعذر حفظ جهة الاتصال"),
    profile = ContactProfileLabels("اتصال", "رسالة", "مشاركة", "إضافة إلى المفضلة", "إزالة من المفضلة",
        "مشاركة جهة الاتصال", "تعديل جهة الاتصال", "حظر جهة الاتصال", "إلغاء حظر جهة الاتصال",
        "حذف جهة الاتصال", "حذف هذه جهة الاتصال؟"),
    settingsMain = SettingsMainLabels("عام", "اللغة والترتيب والسلوك", "المظهر", "السمة واللون والعرض",
        "المكالمات", "السجل والسلوك", "المكالمات الواردة", "العرض والحظر",
        "جهات الاتصال", "الدليل والأذونات", "الإشعارات", "القنوات والتفضيلات",
        "الخصوصية والأذونات", "الوصول والبيانات", "الأرقام المحظورة", "إدارة الأرقام المحظورة",
        "حول", "معلومات التطبيق"),
    general = GeneralLabels("لغة التطبيق", "اختر لغة العرض", "ترتيب الأسماء", "ترتيب جهات الاتصال أبجدياً",
        "ترتيب عرض الاسم", "الاسم الأول أو اسم العائلة أولاً", "تنسيق الأرقام", "محلي أو دولي",
        "تأكيد قبل الاتصال", "السؤال قبل بدء المكالمة", "الشريحة الافتراضية", "الشريحة المفضلة للاتصال",
        "تعيين كتطبيق اتصال افتراضي", "التعامل مع المكالمات الواردة والصادرة", "إعادة ضبط الإعدادات", "استعادة القيم الافتراضية"),
    appearance = AppearanceLabels("اختيار السمة", "فاتح", "داكن", "النظام", "لون التمييز", "حجم الخط",
        "حجم صور جهات الاتصال", "كثافة الواجهة", "تفضيلات الحركة"),
    callsSettings = CallsSettingsLabels("سجل المكالمات", "إظهار سجل المكالمات", "إظهار المكالمات الفائتة",
        "عرض المكالمات الفائتة", "إظهار الأرقام غير المعروفة", "عرض المتصلين غير المعروفين",
        "تأكيد قبل الاتصال", "السؤال قبل الاتصال", "الاتصال السريع", "إعادة الاتصال بلمسة واحدة",
        "الشريحة الافتراضية", "الشريحة المفضلة للاتصال"),
    incomingSettings = IncomingSettingsLabels("عرض المكالمة الواردة", "شاشة مكالمة واردة بملء الشاشة",
        "معلومات المتصل", "إظهار تفاصيل المتصل", "التعامل مع المتصلين غير المعروفين", "فحص الأرقام غير المعروفة",
        "تفضيلات الإشعارات", "إشعار بالمكالمات الواردة", "دعم فحص المكالمات", "حظر وفحص المكالمات على أندرويد"),
    contactsSettings = ContactsSettingsLabels("ترتيب جهات الاتصال", "ترتيب العرض", "حساب جهات الاتصال الافتراضي",
        "عرض صور جهات الاتصال", "إظهار المفضلة أولاً", "استيراد جهات الاتصال", "فتح استيراد جهات الاتصال"),
    notificationsSettings = NotificationsSettingsLabels("إشعارات المكالمات الواردة", "تنبيه للمكالمات الواردة",
        "إشعارات المكالمات الفائتة", "إشعار بالمكالمات الفائتة", "ظهور الإشعارات", "الاهتزاز",
        "الاهتزاز عند المكالمات", "صوت الإشعار", "عدم الإزعاج"),
    privacy = PrivacyLabels("الهاتف", "جهات الاتصال", "سجل المكالمات", "الإشعارات", "ممنوح", "غير ممنوح",
        "فتح الإعدادات", "البيانات المحلية", "مسح البيانات المحلية", "تبقى بيانات التطبيق على هذا الجهاز"),
    about = AboutLabels("المطور", "سياسة الخصوصية", "شروط الاستخدام", "تراخيص المصادر المفتوحة", "إرسال ملاحظات"),
    keypadLabels = KeypadLabels("أدخل رقماً", "نسخ", "لصق", "شريحة")
)

fun resolveStrings(): Strings {
    val systemLang = Locale.getDefault().language.lowercase(Locale.ROOT)
    val arabic = when (SettingsStore.language) {
        "Arabic" -> true
        "English" -> false
        else -> systemLang == "ar"
    }
    return if (arabic) ar else en
}

val LocalStrings = staticCompositionLocalOf { en }

@Composable
fun currentStrings(): Strings = LocalStrings.current

@Composable
fun isArabic(): Boolean {
    val lang = when (SettingsStore.language) {
        "Arabic" -> "ar"
        "English" -> "en"
        else -> LocalConfiguration.current.locale.language.lowercase(Locale.ROOT)
    }
    return lang == "ar"
}
