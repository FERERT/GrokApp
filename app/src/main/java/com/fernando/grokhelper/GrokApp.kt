package com.fernando.grokhelper

import android.app.Application
import android.content.Context

class GrokApp: Application() {
    companion object {
        private lateinit var context: Context

        fun getContext(): Context = context
    }

    override fun onCreate() {
        super.onCreate()
        context = this
    }
}