package com.rapsodo.golftracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.rapsodo.golftracker.data.local.dao.PlayerDao
import com.rapsodo.golftracker.data.local.dao.ShotDao
import com.rapsodo.golftracker.data.local.entity.PlayerEntity
import com.rapsodo.golftracker.data.local.entity.ShotEntity

@Database(
    entities = [PlayerEntity::class, ShotEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GolfDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun shotDao(): ShotDao
}