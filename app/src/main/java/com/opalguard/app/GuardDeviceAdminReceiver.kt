package com.opalguard.app

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class GuardDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence = if (GuardStateStore(context).isLocked()) "الحماية مفعّلة. تعطيل مسؤول الجهاز قد يسمح بإزالة الحماية." else "هل تريد تعطيل مسؤول الجهاز؟"
    override fun onEnabled(context: Context, intent: Intent) { Toast.makeText(context, "تم تفعيل مسؤول الجهاز", Toast.LENGTH_SHORT).show(); GuardPolicyManager.syncProtection(context) }
}
