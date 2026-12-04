package com.example.ucp2pam_0221

import android.app.Application
import com.example.ucp2pam_0221.repositori.ContainerApp
import com.example.ucp2pam_0221.repositori.DefaultContainerApp

class TernakApplication : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
