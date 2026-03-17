package com.stereotip.callcheck

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telecom.TelecomManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var btnCheck: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)
        btnCheck = findViewById(R.id.btnCheck)

        requestPhonePermissionIfNeeded()

        btnCheck.setOnClickListener {
            runCheck()
        }
    }

    private fun requestPhonePermissionIfNeeded() {
        val permission = Manifest.permission.READ_PHONE_STATE
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(permission), 1001)
        }
    }

    private fun runCheck() {
        val result = StringBuilder()

        result.append("בדיקת חייגן / Telecom\n\n")
        result.append("Android: ").append(Build.VERSION.RELEASE ?: "?").append("\n")
        result.append("Device: ").append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append("\n\n")

        try {
            val service = getSystemService(TELECOM_SERVICE)
            if (service == null) {
                result.append("Telecom service: לא קיים\n")
                tvResult.text = result.toString()
                return
            }

            result.append("Telecom service: קיים\n")

            val telecomManager = service as? TelecomManager
            if (telecomManager == null) {
                result.append("TelecomManager cast: נכשל\n")
                tvResult.text = result.toString()
                return
            }

            result.append("TelecomManager cast: תקין\n\n")

            val accounts = try {
                telecomManager.callCapablePhoneAccounts
            } catch (e: Throwable) {
                result.append("שגיאה בקריאת חשבונות שיחה:\n")
                result.append(e.javaClass.simpleName).append(": ").append(e.message ?: "").append("\n")
                tvResult.text = result.toString()
                return
            }

            if (accounts.isEmpty()) {
                result.append("Call accounts: אין חשבונות שיחה\n")
                tvResult.text = result.toString()
                return
            }

            result.append("Call accounts found: ").append(accounts.size).append("\n\n")

            accounts.forEachIndexed { index, handle ->
                result.append("חשבון ").append(index + 1).append(":\n")
                try {
                    val account = telecomManager.getPhoneAccount(handle)
                    val label = account?.label?.toString() ?: "ללא שם"
                    val address = account?.address?.toString() ?: "ללא כתובת"
                    val scheme = account?.address?.scheme ?: "ללא scheme"
                    val component = handle.componentName?.flattenToShortString() ?: "ללא component"
                    val id = handle.id ?: "ללא id"

                    result.append("שם: ").append(label).append("\n")
                    result.append("כתובת: ").append(address).append("\n")
                    result.append("Scheme: ").append(scheme).append("\n")
                    result.append("Component: ").append(component).append("\n")
                    result.append("Handle ID: ").append(id).append("\n")
                } catch (e: Throwable) {
                    result.append("שגיאה בקריאת פרטי החשבון:\n")
                    result.append(e.javaClass.simpleName).append(": ").append(e.message ?: "").append("\n")
                }
                result.append("\n")
            }

        } catch (e: Throwable) {
            result.append("קריסה כללית:\n")
            result.append(e.javaClass.simpleName).append(": ").append(e.message ?: "")
        }

        tvResult.text = result.toString()
    }
}
