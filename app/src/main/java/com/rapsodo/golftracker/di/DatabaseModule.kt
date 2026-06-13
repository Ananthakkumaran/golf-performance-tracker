package com.rapsodo.golftracker.di

import android.content.Context
import androidx.room.Room
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.local.dao.ShotDao
import com.rapsodo.golftracker.data.local.database.GolfDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGolfDatabase(
        @ApplicationContext context: Context
    ): GolfDatabase = Room.databaseBuilder(
        context,
        GolfDatabase::class.java,
        "golf_tracker.db"
    ).build()

    @Provides
    @Singleton
    fun providePlayerDao(db: GolfDatabase): PlayerDao = db.playerDao()

    @Provides
    @Singleton
    fun provideShotDao(db: GolfDatabase): ShotDao = db.shotDao()
}