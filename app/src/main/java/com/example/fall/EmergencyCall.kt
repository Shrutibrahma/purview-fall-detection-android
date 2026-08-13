package com.example.fall

import android.content.Context
import android.content.Intent
import android.net.Uri

object EmergencyCall {

    fun initiateEmergencyCall(context: Context) {
        val emergencyNumber = "911" // Change to your country's emergency number if different
        val callIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyNumber"))
        callIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(callIntent)
    }
}
