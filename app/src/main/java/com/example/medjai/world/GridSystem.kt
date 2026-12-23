package com.example.medjai.world

import com.example.medjai.core.BuildingInstance
import kotlin.math.floor

object GridSystem {
    const val GRID_SIZE = 20
    const val HALF_GRID = GRID_SIZE / 2f // 10f

    fun gridToWorldX(gridX: Int, footprint: Int): Float {
        return gridX - HALF_GRID + footprint / 2f
    }

    fun gridToWorldZ(gridZ: Int, footprint: Int): Float {
        return gridZ - HALF_GRID + footprint / 2f
    }

    fun gridCornerToWorld(coord: Int): Float = coord - HALF_GRID

    fun worldToGrid(worldX: Float, worldZ: Float): Pair<Int, Int> {
        val gx = floor(worldX + HALF_GRID).toInt()
        val gz = floor(worldZ + HALF_GRID).toInt()
        return gx to gz
    }

    fun isInBounds(gridX: Int, gridZ: Int, footprint: Int): Boolean {
        return gridX >= 0 && gridZ >= 0 &&
            (gridX + footprint) <= GRID_SIZE &&
            (gridZ + footprint) <= GRID_SIZE
    }

    fun canPlace(
        gridX: Int,
        gridZ: Int,
        footprint: Int,
        buildings: List<BuildingInstance>,
        ignoreBuildingId: Long? = null
    ): Boolean {
        if (!isInBounds(gridX, gridZ, footprint)) return false
        for (b in buildings) {
            if (ignoreBuildingId != null && b.id == ignoreBuildingId) continue
            val overlapX = gridX < b.gridX + b.footprint && (gridX + footprint) > b.gridX
            val overlapZ = gridZ < b.gridZ + b.footprint && (gridZ + footprint) > b.gridZ
            if (overlapX && overlapZ) return false
        }
        return true
    }

    fun findBuildingAt(
        worldX: Float,
        worldZ: Float,
        buildings: List<BuildingInstance>
    ): BuildingInstance? {
        // Check from front-most (higher worldX + worldZ) so elevated roofs match intuitive taps
        val (gx, gz) = worldToGrid(worldX, worldZ)
        return buildings.firstOrNull { b ->
            gx >= b.gridX && gx < b.gridX + b.footprint &&
                gz >= b.gridZ && gz < b.gridZ + b.footprint
        }
    }

    fun findOpenSpot(
        footprint: Int,
        buildings: List<BuildingInstance>,
        preferredCenterX: Int = 9,
        preferredCenterZ: Int = 9
    ): Pair<Int, Int> {
        var bestX = (preferredCenterX - footprint / 2).coerceIn(0, GRID_SIZE - footprint)
        var bestZ = (preferredCenterZ - footprint / 2).coerceIn(0, GRID_SIZE - footprint)
        var bestDist = Int.MAX_VALUE

        for (z in 0..(GRID_SIZE - footprint)) {
            for (x in 0..(GRID_SIZE - footprint)) {
                if (canPlace(x, z, footprint, buildings)) {
                    val cx = x + footprint / 2
                    val cz = z + footprint / 2
                    val d = (cx - preferredCenterX) * (cx - preferredCenterX) +
                        (cz - preferredCenterZ) * (cz - preferredCenterZ)
                    if (d < bestDist) {
                        bestDist = d
                        bestX = x
                        bestZ = z
                    }
                }
            }
        }
        return bestX to bestZ
    }
}
