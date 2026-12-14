package com.example.memo

import android.app.Application
import com.example.memo.di.AppContainer

class MemoApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
