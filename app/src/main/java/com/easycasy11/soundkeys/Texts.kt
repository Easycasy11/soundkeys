package com.easycasy11.soundkeys

import android.content.Context

/**
 * Every string in the app, in Arabic and English.
 * The in-app language switch picks the table; the UI is built in code so no
 * layout/locale resources are needed for it.
 */
class Texts(lang: String) {
    val isArabic: Boolean = lang != "en"

    private fun t(ar: String, en: String): String = if (isArabic) ar else en

    // ---- app
    val appName: String get() = t("أزرار الصوت", "Sound Keys")
    val tagline: String get() = t(
        "تحكم في صوت الموبايل من غير ما تستخدم الأزرار الجانبية",
        "Control your phone's sound without the side buttons"
    )
    val versionLabel: String get() = t("الإصدار", "Version")

    // ---- service card
    val serviceTitle: String get() = t("الزر العائم", "Floating button")
    val serviceDesc: String get() = t(
        "شغّل الزر العائم فيفضل ظاهر فوق أي تطبيق، وتقدر تفتح لوحة الصوت في أي وقت.",
        "Turn the floating button on so it stays on top of every app, and you can open the volume panel any time."
    )
    val serviceOn: String get() = t("شغال", "On")
    val serviceOff: String get() = t("متوقف", "Off")

    // ---- overlay permission
    val permTitle: String get() = t("صلاحية «العرض فوق التطبيقات»", "\"Display over other apps\" permission")
    val permDesc: String get() = t(
        "عشان الزر يبان فوق أي تطبيق، أندرويد لازم يديك صلاحية «العرض فوق التطبيقات». " +
            "الصلاحية دي بتسمح للتطبيق يعرض زر صغير فوق الشاشة وبس — مش بتخليه يقرأ اللي بتكتبه، " +
            "ولا يشوف صورك، ولا يتحكم في حاجة تانية. التطبيق مش بيطلب إنترنت ولا بيبعت أي بيانات، " +
            "وبتلغيها في أي وقت من إعدادات أندرويد.",
        "To keep the button visible above other apps, Android needs the \"Display over other apps\" permission. " +
            "It only lets the app draw one small button on the screen — it does not let it read what you type, " +
            "see your photos, or control anything else. The app asks for no internet access and sends no data, " +
            "and you can revoke this permission any time in Android settings."
    )
    val permGranted: String get() = t("الصلاحية مفعّلة", "Permission granted")
    val permMissing: String get() = t("الصلاحية غير مفعّلة", "Permission not granted")
    val permButton: String get() = t("منح الصلاحية", "Grant permission")

    // ---- customisation
    val customTitle: String get() = t("تخصيص الزر", "Customise the button")
    val sizeLabel: String get() = t("الحجم", "Size")
    val alphaLabel: String get() = t("الشفافية", "Opacity")
    val resetPos: String get() = t("إعادة ضبط الموضع", "Reset position")
    val resetDone: String get() = t("اتضبط الموضع تاني", "Position reset")
    val previewLabel: String get() = t("معاينة", "Preview")

    // ---- language
    val langTitle: String get() = t("اللغة", "Language")
    val arabic: String get() = t("العربي", "Arabic")
    val english: String get() = t("الإنجليزي", "English")

    // ---- boot
    val bootTitle: String get() = t("التشغيل بعد إعادة تشغيل الموبايل", "Start again after a reboot")
    val bootDesc: String get() = t(
        "لو شغّلت الخيار ده، الزر يرجع يشتغل لوحده بعد ما الموبايل يقفل ويفتح.",
        "With this on, the button comes back by itself after the phone restarts."
    )

    // ---- notifications
    val notifTitle: String get() = t("إشعار الخدمة", "Service notification")
    val notifDesc: String get() = t(
        "أندرويد لازم يعرض إشعار صغير عشان يخلي الزر شغال في الخلفية. الإشعار ثابت وبسيط، ومفيش أي تنبيهات تانية.",
        "Android requires one small notification to keep the button running in the background. It stays quiet and simple, with no other alerts."
    )
    val notifButton: String get() = t("السماح بالإشعارات", "Allow notifications")
    val notifGranted: String get() = t("الإشعارات مسموحة", "Notifications allowed")

    // ---- silent / dnd
    val dndTitle: String get() = t("صلاحية الوضع الصامت", "Silent mode access")
    val dndDesc: String get() = t(
        "زر «صامت» محتاج إذن الوصول للوضع الصامت (Do Not Disturb). زر «كتم» و«اهتزاز» بيشتغلوا من غير الإذن ده.",
        "The \"Silent\" button needs Do Not Disturb access. \"Mute\" and \"Vibrate\" work without it."
    )
    val dndGranted: String get() = t("الإذن مفعّل", "Access granted")
    val dndMissing: String get() = t("الإذن غير مفعّل", "Access not granted")
    val dndButton: String get() = t("فتح الإعدادات", "Open settings")

    // ---- about
    val aboutTitle: String get() = t("حول التطبيق", "About")
    val aboutDesc: String get() = t(
        "تطبيق صغير بدون إنترنت، بدون إعلانات، وبدون تتبع. كل حاجة بتشتغل على الموبايل نفسه.",
        "A small app with no internet, no ads and no tracking. Everything runs on the phone itself."
    )
    val telegramRow: String get() = t("قناتنا على تيليجرام", "Our Telegram channel")
    val telegramOpen: String get() = t("افتح القناة", "Open channel")

    // ---- panel
    val panelTitle: String get() = t("الصوت", "Sound")
    val streamMedia: String get() = t("الوسائط", "Media")
    val streamRing: String get() = t("الرنين", "Ring")
    val streamNotif: String get() = t("الإشعارات", "Notifications")
    val streamAlarm: String get() = t("التنبيهات", "Alarms")
    val mute: String get() = t("كتم", "Mute")
    val vibrate: String get() = t("اهتزاز", "Vibrate")
    val silent: String get() = t("صامت", "Silent")
    val normal: String get() = t("عادي", "Normal")
    val mutedToast: String get() = t("اتكتم الصوت", "Sound muted")
    val silentToast: String get() = t("الموبايل بقى صامت", "Phone is silent now")
    val vibrateToast: String get() = t("الموبايل بقى على الاهتزاز", "Phone set to vibrate")
    val normalToast: String get() = t("رجع الصوت عادي", "Sound is back to normal")
    val silentBlocked: String get() = t(
        "عشان تحوّل لصامت، اسمح للتطبيق بالوصول للوضع الصامت من الإعدادات.",
        "To switch to silent, allow this app Do Not Disturb access in settings."
    )

    // ---- notification
    val notifChannelName: String get() = t("الزر العائم", "Floating button")
    val notifTitleRun: String get() = t("الزر العائم شغال", "Floating button is on")
    val notifBody: String get() = t("اضغط لفتح الإعدادات", "Tap to open settings")
    val notifStop: String get() = t("إيقاف", "Stop")

    // ---- misc
    val overlayNeededToast: String get() = t(
        "لازم تسمح بصلاحية «العرض فوق التطبيقات» الأول.",
        "Allow \"Display over other apps\" first."
    )
    val openApp: String get() = t("افتح الإعدادات", "Open settings")
}

fun texts(context: Context): Texts = Texts(Prefs.lang(context))
