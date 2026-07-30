package com.capstone.studentside

import android.app.Application
import com.capstone.studentside.di.AppContainer

class StudentSideApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
