package com.opalguard.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.core.content.edit

class MainActivity : android.app.Activity() {
    private lateinit var store: GuardStateStore
    private var authenticated = false
    private val prefs by lazy { getSharedPreferences("pin_store", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_main); store = GuardStateStore(this)
        val status = findViewById<TextView>(R.id.statusText); val pin = findViewById<EditText>(R.id.pinInput); val pinButton = findViewById<Button>(R.id.pinButton)
        val ids = listOf(R.id.adminButton, R.id.lock24Button, R.id.lock7Button, R.id.lock30Button, R.id.lockForeverButton, R.id.unlockButton)
        fun refresh() {
            val installed = runCatching { packageManager.getPackageInfo("com.withopal.opal", 0) }.isSuccess
            status.text = "Opal: " + if (installed) "مثبّت" else "غير موجود" + "\nDevice Owner: " + GuardPolicyManager.isDeviceOwner(this) + "\nمسؤول الجهاز: " + isAdminActive() + "\nالحالة: " + if (store.isLocked()) if (store.mode() == LockMode.PERMANENT) "قفل دائم" else "متبقي " + store.remaining() else "غير مقفول" + "\nملاحظة: مسؤول الجهاز وحده لا يمنع إزالة التطبيقات؛ يتطلب ذلك Device Owner."
            GuardPolicyManager.syncProtection(this)
        }
        ids.forEach { findViewById<Button>(it).isEnabled = false }
        pinButton.setOnClickListener {
            val value = pin.text.toString(); if (value.length !in 4..12 || !value.all { it.isDigit() }) { pin.error = "أدخل PIN من 4 إلى 12 رقمًا"; return@setOnClickListener }
            val saved = prefs.getString("pin_hash", null); if (saved == null) { prefs.edit { putString("pin_hash", PinHash.create(value)) }; authenticated = true } else authenticated = PinHash.verify(value, saved)
            if (authenticated) { ids.forEach { findViewById<Button>(it).isEnabled = true }; pinButton.isEnabled = false; pin.isEnabled = false; refresh() } else pin.error = "PIN غير صحيح"
        }
        findViewById<Button>(R.id.adminButton).setOnClickListener { startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(this, GuardDeviceAdminReceiver::class.java)).putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "يسمح لـ OpalGuard بإدارة سياسات حماية الجهاز.")) }
        findViewById<Button>(R.id.lock24Button).setOnClickListener { lock(86_400_000L); refresh() }
        findViewById<Button>(R.id.lock7Button).setOnClickListener { lock(604_800_000L); refresh() }
        findViewById<Button>(R.id.lock30Button).setOnClickListener { lock(2_592_000_000L); refresh() }
        findViewById<Button>(R.id.lockForeverButton).setOnClickListener { android.app.AlertDialog.Builder(this).setTitle("تأكيد القفل الدائم").setMessage("لن يمكن إلغاء القفل من داخل التطبيق. هل تريد المتابعة؟").setNegativeButton("رجوع", null).setPositiveButton("تأكيد") { _, _ -> store.lockPermanent(); refresh() }.show() }
        findViewById<Button>(R.id.unlockButton).setOnClickListener { if (store.unlock()) GuardPolicyManager.syncProtection(this); refresh() }
        refresh()
    }
    private fun isAdminActive() = getSystemService(DevicePolicyManager::class.java).isAdminActive(ComponentName(this, GuardDeviceAdminReceiver::class.java))
    private fun lock(duration: Long) { store.lockFor(duration); GuardPolicyManager.syncProtection(this) }
}
