package com.kutirakone.core.di

import android.content.Context
import androidx.work.WorkManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        val f = Firebase.firestore
        try {
            f.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(com.google.firebase.firestore.PersistentCacheSettings.newBuilder()
                .setSizeBytes(100L * 1024L * 1024L).build()).build()
        } catch (e: IllegalStateException) {
            // Settings already set or Firestore already started
        }
        return f
    }
    @Provides @Singleton fun provideFirebaseStorage() = Firebase.storage
    @Provides @Singleton fun provideFirebaseAuth() = Firebase.auth
    @Provides @Singleton fun provideGson() = Gson()
    @Provides @Singleton fun provideWorkManager(@ApplicationContext c: Context) = WorkManager.getInstance(c)
}
