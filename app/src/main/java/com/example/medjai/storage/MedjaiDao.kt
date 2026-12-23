package com.example.medjai.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedjaiDao {
    @Query("SELECT * FROM buildings ORDER BY id ASC")
    fun observeBuildings(): Flow<List<BuildingEntity>>

    @Query("SELECT * FROM buildings ORDER BY id ASC")
    suspend fun getBuildingsOnce(): List<BuildingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuilding(entity: BuildingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildings(entities: List<BuildingEntity>)

    @Update
    suspend fun updateBuilding(entity: BuildingEntity)

    @Query("DELETE FROM buildings WHERE id = :id")
    suspend fun deleteBuildingById(id: Long)

    @Query("DELETE FROM buildings")
    suspend fun clearAllBuildings()

    @Query("SELECT * FROM player_state WHERE id = 1")
    fun observePlayerState(): Flow<PlayerStateEntity?>

    @Query("SELECT * FROM player_state WHERE id = 1")
    suspend fun getPlayerStateOnce(): PlayerStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerState(state: PlayerStateEntity)

    @Query("SELECT * FROM game_settings WHERE id = 1")
    fun observeSettings(): Flow<GameSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: GameSettingsEntity)
}
