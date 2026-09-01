package com.thapcyber.experiment7

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Telephony
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.widget.Toast
import androidx.core.content.ContextCompat

class SMSReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action != "android.provider.Telephony.SMS_RECEIVED") {
            return
        }

        if (
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.RECEIVE_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        if (
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.SEND_SMS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

        for (message: SmsMessage in messages) {

            val sender = message.displayOriginatingAddress

            val reply =
                "Thanks for your message. I will get back to you soon."

            SmsManager.getDefault().sendTextMessage(
                sender,
                null,
                reply,
                null,
                null
            )

            Toast.makeText(
                context,
                "Automatic reply sent",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}