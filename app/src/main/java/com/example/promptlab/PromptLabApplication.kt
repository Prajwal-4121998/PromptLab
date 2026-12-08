package com.example.promptlab

import android.app.Application
import android.util.Log
import com.example.promptlab.core.ai.AppContextHolder
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

class PromptLabApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        AppContextHolder.context = applicationContext

        if (BuildConfig.DEBUG) {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d("PromptLab", "APPCHECK | provider=debug")
            Firebase.appCheck.getAppCheckToken(false)
                .addOnSuccessListener {
                    Log.d("PromptLab", "APPCHECK | token=ok")
                }
                .addOnFailureListener { e: Exception ->
                    Log.d("PromptLab", "APPCHECK | token=failed reason=${e.javaClass.simpleName}")
                }
        } else {
            Firebase.appCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
            Log.d("PromptLab", "APPCHECK | provider=playintegrity")
        }
    }
}
