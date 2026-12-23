package com.example.medjai.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buildings")
data class BuildingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val typeName: String,
    val gridX: Int,
    val gridZ: Int,
    val level: Int,
    val storedResource: Double,
    val lastUpdatedMs: Long
)

@Entity(tableName = "player_state")
data class PlayerStateEntity(
    @PrimaryKey val id: Int = 1,
    val gold: Int,
    val elixir: Int,
    val xp: Int,
    val townHallLevel: Int,
    val lastSavedMs: Long
)

@Entity(tableName = "game_settings")
data class GameSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val alwaysShowGrid: Boolean,
    val showShadows: Boolean,
    val soundEnabled: Boolean
)
