package com.gramayatri.app.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.gramayatri.app.data.local.AlertDao
import com.gramayatri.app.data.local.GramaYatriDatabase
import com.gramayatri.app.data.local.PingDao
import com.gramayatri.app.data.local.RouteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase =
        FirebaseDatabase.getInstance("https://grama-yatri-bee54-default-rtdb.asia-southeast1.firebasedatabase.app")
            .also { it.setPersistenceEnabled(true) } // Offline persistence

    @Provides @Singleton
    fun provideFirebaseMessaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    @Provides @Singleton
    fun provideGramaYatriDatabase(@ApplicationContext context: Context): GramaYatriDatabase =
        Room.databaseBuilder(context, GramaYatriDatabase::class.java, GramaYatriDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides @Singleton
    fun provideRouteDao(db: GramaYatriDatabase): RouteDao = db.routeDao()

    @Provides @Singleton
    fun provideAlertDao(db: GramaYatriDatabase): AlertDao = db.alertDao()

    @Provides @Singleton
    fun providePingDao(db: GramaYatriDatabase): PingDao = db.pingDao()
}
