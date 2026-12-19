package com.opalguard.app

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.Build

object GuardPolicyManager {
    fun isDeviceOwner(context: Context): Boolean = context.getSystemService(DevicePolicyManager::class.java).isDeviceOwnerApp(context.packageName)
    fun syncProtection(context: Context) {
        val dpm = context.getSystemService(DevicePolicyManager::class.java)
        if (!dpm.isDeviceOwnerApp(context.packageName)) return
        val admin = ComponentName(context, GuardDeviceAdminReceiver::class.java)
        val locked = GuardStateStore(context).isLocked()
        dpm.setUninstallBlocked(admin, "com.withopal.opal", locked)
        dpm.setUninstallBlocked(admin, context.packageName, locked)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) dpm.setUserControlDisabledPackages(admin, if (locked) listOf("com.withopal.opal", context.packageName) else emptyList())
    }
}
