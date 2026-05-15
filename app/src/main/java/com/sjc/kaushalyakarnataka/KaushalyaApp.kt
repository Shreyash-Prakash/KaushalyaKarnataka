package com.sjc.kaushalyakarnataka

import android.app.Application
import com.google.firebase.FirebaseApp
import com.sjc.kaushalyakarnataka.data.local.AppDatabase
import com.sjc.kaushalyakarnataka.data.remote.WorkerFirestoreSource
import com.sjc.kaushalyakarnataka.data.repository.WorkerRepository
import com.sjc.kaushalyakarnataka.util.GeminiBioGenerator
import com.sjc.kaushalyakarnataka.util.ThemePreferences

class KaushalyaApp : Application() {
    lateinit var repository: WorkerRepository
        private set
    lateinit var themePreferences: ThemePreferences
        private set
    val bioGenerator = GeminiBioGenerator()

    override fun onCreate() {
        super.onCreate()
        themePreferences = ThemePreferences(this)
        runCatching { FirebaseApp.initializeApp(this) }
        val firebaseReady = FirebaseApp.getApps(this).isNotEmpty()
        repository = WorkerRepository(
            db = AppDatabase.get(this),
            remote = WorkerFirestoreSource(),
            useFirebase = firebaseReady
        )
    }
}
