package com.skillbridge

import android.app.Application
import com.google.firebase.FirebaseApp

class SkillBridgeApp : Application() {
    companion object {
        lateinit var instance: SkillBridgeApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        FirebaseApp.initializeApp(this)
    }
}
