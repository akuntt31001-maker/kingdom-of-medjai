package com.example.medjai.buildings

import com.example.medjai.core.BuildingType
import com.example.medjai.world.ColorMesh
import com.example.medjai.world.MeshBuilder

/**
 * Holds static and animated procedural 3D meshes for all 9 original KINGDOM OF MEDJAI buildings.
 */
class BuildingMeshLibrary {
    private val staticMeshes = mutableMapOf<BuildingType, ColorMesh>()

    val townHallCrystal: ColorMesh
    val cannonBarrel: ColorMesh
    val elixirOrb: ColorMesh
    val goldBeacon: ColorMesh
    val elixirBeacon: ColorMesh
    val torchFlame: ColorMesh

    init {
        BuildingType.entries.forEach { type ->
            staticMeshes[type] = buildStaticMesh(type)
        }
        townHallCrystal = MeshBuilder(512).apply {
            crystal(0f, 0f, 0f, 0.34f, 0.60f, 0.34f, 0x2CE3D4)
            crystal(0f, 0f, 0f, 0.42f, 0.14f, 0.42f, 0xFFD86B)
        }.build()

        cannonBarrel = MeshBuilder(1024).apply {
            // Iron barrel with flared muzzle & gold breech rings
            horizCylinder(0f, 0.68f, 0.15f, 1.38f, 0.28f, 0.20f, 10, 0x353D45)
            horizCylinder(0f, 0.68f, 0.78f, 0.16f, 0.25f, 0.27f, 10, 0xE8B94A)
            horizCylinder(0f, 0.68f, -0.35f, 0.18f, 0.31f, 0.31f, 10, 0xD9A73A)
            crystal(0f, 0.68f, -0.58f, 0.14f, 0.14f, 0.14f, 0x2A3138)
        }.build()

        elixirOrb = MeshBuilder(768).apply {
            cylinder(0f, -0.05f, 0f, 0.62f, 0.62f, 0.10f, 12, 0xE8B94A, 0xFFD86B)
            crystal(0f, 0.28f, 0f, 0.32f, 0.46f, 0.32f, 0x2CE3D4)
        }.build()

        goldBeacon = MeshBuilder(512).apply {
            cylinder(0f, 0f, 0f, 0.34f, 0.34f, 0.12f, 10, 0xFFD86B, 0xFFE99A)
            crystal(0f, 0.26f, 0f, 0.20f, 0.22f, 0.20f, 0xFFE57F)
        }.build()

        elixirBeacon = MeshBuilder(512).apply {
            crystal(0f, 0.16f, 0f, 0.28f, 0.44f, 0.28f, 0x3FF2E3)
        }.build()

        torchFlame = MeshBuilder(256).apply {
            crystal(0f, 0.18f, 0f, 0.14f, 0.28f, 0.14f, 0xFFAE34)
        }.build()
    }

    fun getStaticMesh(type: BuildingType): ColorMesh = staticMeshes.getValue(type)

    private fun buildStaticMesh(type: BuildingType): ColorMesh = when (type) {
        BuildingType.TOWN_HALL -> buildTownHall()
        BuildingType.HOUSE -> buildHouse()
        BuildingType.GOLD_MINE -> buildGoldMine()
        BuildingType.ELIXIR_COLLECTOR -> buildElixirCollector()
        BuildingType.GOLD_STORAGE -> buildGoldStorage()
        BuildingType.ELIXIR_STORAGE -> buildElixirStorage()
        BuildingType.ARCHER_TOWER -> buildArcherTower()
        BuildingType.CANNON -> buildCannonBase()
        BuildingType.BARRACKS -> buildBarracks()
    }

    // 1. TOWN HALL (4x4) — Iconic Sandstone & Royal Emerald Medjai Citadel
    private fun buildTownHall(): ColorMesh = MeshBuilder(8192).apply {
        val sand = 0xE2C799
        val sandDark = 0xB89869
        val stone = 0x8F8A7E
        val emerald = 0x1D5C47
        val emeraldBright = 0x267A5E
        val gold = 0xE8B94A
        val goldBright = 0xFFD86B
        val door = 0x4A2E1A

        // Stepped courtyard terrace
        box(0f, 0f, 0f, 3.82f, 0.18f, 3.82f, stone, sandDark)
        box(0f, 0.18f, 0f, 3.30f, 0.22f, 3.30f, sandDark, sand)

        // Entry stairs at +Z front
        box(0f, 0f, 1.88f, 1.30f, 0.12f, 0.45f, stone, sand)
        box(0f, 0.12f, 1.66f, 1.15f, 0.16f, 0.35f, stone, sand)

        // Main keep walls
        box(0f, 0.40f, 0f, 2.55f, 1.75f, 2.40f, sand, stone)
        // Golden belt molding
        box(0f, 1.98f, 0f, 2.66f, 0.16f, 2.52f, gold, goldBright)

        // Grand arched doorway
        box(0f, 0.40f, 1.24f, 0.96f, 1.05f, 0.16f, gold, goldBright)
        box(0f, 0.40f, 1.28f, 0.72f, 0.86f, 0.14f, door, door)
        // Glowing side windows
        box(-0.78f, 1.22f, 1.22f, 0.28f, 0.44f, 0.10f, 0x2CE3D4)
        box(0.78f, 1.22f, 1.22f, 0.28f, 0.44f, 0.10f, 0x2CE3D4)
        box(-0.78f, 1.22f, -1.22f, 0.28f, 0.44f, 0.10f, 0x2CE3D4)
        box(0.78f, 1.22f, -1.22f, 0.28f, 0.44f, 0.10f, 0x2CE3D4)

        // Royal pitched emerald main roof
        pyramid(0f, 2.14f, 0f, 2.88f, 1.05f, 2.74f, emerald)
        box(0f, 2.82f, 0f, 1.15f, 0.85f, 1.15f, sand, gold)
        box(0f, 3.67f, 0f, 1.30f, 0.14f, 1.30f, gold, goldBright)
        pyramid(0f, 3.81f, 0f, 1.32f, 0.65f, 1.32f, emeraldBright)

        // 4 flanking corner watchtowers with gold crenellations
        val offsets = arrayOf(
            -1.26f to -1.18f,
            1.26f to -1.18f,
            -1.26f to 1.18f,
            1.26f to 1.18f
        )
        for ((tx, tz) in offsets) {
            cylinder(tx, 0.40f, tz, 0.44f, 0.40f, 2.05f, 8, sand, stone)
            cylinder(tx, 2.38f, tz, 0.49f, 0.49f, 0.20f, 8, gold, goldBright)
            cylinder(tx, 2.58f, tz, 0.52f, 0.0f, 0.72f, 8, emeraldBright)
            // Banner spear finial
            cylinder(tx, 3.24f, tz, 0.04f, 0.02f, 0.45f, 6, goldBright)
        }

        // Twin royal entrance banners
        box(-0.74f, 0.40f, 1.56f, 0.06f, 1.55f, 0.06f, 0x5C3E24)
        box(-0.74f, 1.15f, 1.62f, 0.28f, 0.66f, 0.05f, emeraldBright, gold)
        box(0.74f, 0.40f, 1.56f, 0.06f, 1.55f, 0.06f, 0x5C3E24)
        box(0.74f, 1.15f, 1.62f, 0.28f, 0.66f, 0.05f, emeraldBright, gold)
    }.build()

    // 2. RUMAH PENDUDUK (2x2) — Cozy Timber & Sandstone Cottage
    private fun buildHouse(): ColorMesh = MeshBuilder(3072).apply {
        val cream = 0xF0DFBC
        val wood = 0x6E4829
        val woodDark = 0x4A2F19
        val roof = 0xC65D3B
        val stone = 0x8F8A7E
        val bush = 0x3D8A47

        box(0f, 0f, 0f, 1.76f, 0.14f, 1.76f, stone, 0xA89C84)
        box(0f, 0.14f, 0f, 1.38f, 0.90f, 1.24f, cream, stone)
        // Timber corner posts
        box(-0.68f, 0.14f, 0.61f, 0.12f, 0.92f, 0.12f, wood)
        box(0.68f, 0.14f, 0.61f, 0.12f, 0.92f, 0.12f, wood)
        box(-0.68f, 0.14f, -0.61f, 0.12f, 0.92f, 0.12f, wood)
        box(0.68f, 0.14f, -0.61f, 0.12f, 0.92f, 0.12f, wood)
        // Warm doorway and glowing windows
        box(-0.18f, 0.14f, 0.64f, 0.34f, 0.54f, 0.08f, woodDark)
        box(0.32f, 0.44f, 0.64f, 0.28f, 0.28f, 0.06f, 0xFFD97D)
        box(0.70f, 0.44f, 0f, 0.06f, 0.28f, 0.28f, 0xFFD97D)
        // Gable terracotta roof
        gableRoof(0f, 1.00f, 0f, 1.62f, 0.78f, 1.56f, roof, alongX = true)
        // Ridge beam
        box(0f, 1.74f, 0f, 1.66f, 0.10f, 0.14f, woodDark)
        // Chimney
        box(0.42f, 1.10f, -0.35f, 0.30f, 0.88f, 0.30f, stone, 0x5E5B54)
        // Little garden hedge
        box(-0.56f, 0.14f, 0.78f, 0.42f, 0.24f, 0.24f, bush)
        box(0.56f, 0.14f, 0.78f, 0.38f, 0.22f, 0.22f, bush)
    }.build()

    // 3. GOLD MINE (3x3) — Rocky Quarry Shaft, Rails & Loaded Gold Cart
    private fun buildGoldMine(): ColorMesh = MeshBuilder(4096).apply {
        val rock = 0x7A7368
        val rockDark = 0x5A544B
        val dirt = 0x9E7B4F
        val wood = 0x6B4423
        val iron = 0x3D434A
        val gold = 0xFFD147
        val goldDeep = 0xD49B26

        // Quarry base pad
        box(0f, 0f, 0f, 2.75f, 0.12f, 2.75f, rockDark, dirt)
        // Stepped rocky hillside back mound
        box(0f, 0.12f, -0.45f, 2.38f, 0.92f, 1.55f, rock, 0x8F8678)
        box(-0.35f, 1.04f, -0.60f, 1.55f, 0.62f, 1.10f, rockDark, rock)
        box(0.42f, 1.04f, -0.52f, 1.05f, 0.46f, 0.95f, rock, 0x8F8678)
        // Gold ore veins gleaming on rock face
        crystal(-0.82f, 0.78f, 0.30f, 0.16f, 0.14f, 0.14f, gold)
        crystal(0.95f, 0.66f, 0.24f, 0.18f, 0.15f, 0.12f, gold)
        crystal(-0.20f, 1.44f, -0.10f, 0.18f, 0.16f, 0.16f, gold)

        // Mine entrance timber portal & dark shaft interior
        box(0f, 0.12f, 0.30f, 1.04f, 0.88f, 0.30f, 0x1E1A16)
        box(-0.56f, 0.12f, 0.38f, 0.18f, 1.02f, 0.22f, wood)
        box(0.56f, 0.12f, 0.38f, 0.18f, 1.02f, 0.22f, wood)
        box(0f, 1.08f, 0.38f, 1.38f, 0.20f, 0.26f, wood)
        // Hanging lantern glow
        crystal(0f, 0.96f, 0.56f, 0.11f, 0.14f, 0.11f, 0xFFD966)

        // Iron railway tracks stretching forward
        box(-0.30f, 0.12f, 0.86f, 0.08f, 0.07f, 1.05f, iron)
        box(0.30f, 0.12f, 0.86f, 0.08f, 0.07f, 1.05f, iron)
        for (k in 0..3) {
            box(0f, 0.12f, 0.50f + k * 0.28f, 0.80f, 0.05f, 0.10f, wood)
        }

        // Loaded minecart bursting with golden ore
        box(0f, 0.28f, 0.86f, 0.72f, 0.38f, 0.56f, wood, goldDeep)
        crystal(-0.16f, 0.70f, 0.86f, 0.18f, 0.16f, 0.18f, gold)
        crystal(0.16f, 0.72f, 0.82f, 0.20f, 0.18f, 0.16f, gold)
        crystal(0f, 0.82f, 0.90f, 0.16f, 0.15f, 0.16f, 0xFFE885)

        // Side stacked gold bars
        box(0.95f, 0.12f, 0.85f, 0.44f, 0.18f, 0.24f, goldDeep, gold)
        box(0.95f, 0.30f, 0.85f, 0.34f, 0.16f, 0.22f, gold, 0xFFE885)
    }.build()

    // 4. ELIXIR COLLECTOR (3x3) — Arcane Brass & Turquoise Crystal Harvester
    private fun buildElixirCollector(): ColorMesh = MeshBuilder(4096).apply {
        val stone = 0x7A7E78
        val brass = 0xCFA03A
        val brassDark = 0x8F6B20
        val elixir = 0x2CE3D4
        val elixirDeep = 0x129990

        cylinder(0f, 0f, 0f, 1.32f, 1.24f, 0.24f, 8, stone, 0x9C988A)
        cylinder(0f, 0.24f, 0f, 1.02f, 1.02f, 0.16f, 8, brassDark, brass)

        // Glowing central glass vat column
        cylinder(0f, 0.40f, 0f, 0.62f, 0.56f, 1.35f, 12, elixir, 0x8DF9EE)
        // Brass rib cages holding tank
        for (s in 0..3) {
            val a = s * kotlin.math.PI.toFloat() / 2f
            val x = kotlin.math.cos(a) * 0.66f
            val z = kotlin.math.sin(a) * 0.66f
            box(x, 0.38f, z, 0.16f, 1.48f, 0.16f, brass)
        }
        // Top cap manifold
        cylinder(0f, 1.75f, 0f, 0.72f, 0.58f, 0.18f, 10, brass, 0xFFD86B)
        cylinder(0f, 1.93f, 0f, 0.30f, 0.22f, 0.35f, 8, elixirDeep, elixir)

        // Side collector pipes curving down
        box(-0.92f, 0.24f, 0f, 0.38f, 0.24f, 0.24f, brass)
        box(-1.02f, 0.24f, 0f, 0.22f, 0.68f, 0.22f, elixirDeep)
        box(0.92f, 0.24f, 0f, 0.38f, 0.24f, 0.24f, brass)
        box(1.02f, 0.24f, 0f, 0.22f, 0.68f, 0.22f, elixirDeep)
    }.build()

    // 5. GOLD STORAGE (3x3) — Fortified Royal Treasure Vault Overflowing With Gold
    private fun buildGoldStorage(): ColorMesh = MeshBuilder(4096).apply {
        val sand = 0xD8BA88
        val wood = 0x5C3B1E
        val iron = 0x3D4148
        val gold = 0xFFD147
        val goldBright = 0xFFE994

        box(0f, 0f, 0f, 2.70f, 0.18f, 2.70f, 0x7A7368, sand)
        // Reinforced vault walls (open top brim showing gold pile!)
        box(0f, 0.18f, -1.04f, 2.24f, 1.15f, 0.30f, wood, iron)
        box(0f, 0.18f, 1.04f, 2.24f, 1.15f, 0.30f, wood, iron)
        box(-1.04f, 0.18f, 0f, 0.30f, 1.15f, 1.90f, wood, iron)
        box(1.04f, 0.18f, 0f, 0.30f, 1.15f, 1.90f, wood, iron)

        // Heavy golden corner pillars
        val c = 1.08f
        box(-c, 0.18f, -c, 0.36f, 1.36f, 0.36f, gold, goldBright)
        box(c, 0.18f, -c, 0.36f, 1.36f, 0.36f, gold, goldBright)
        box(-c, 0.18f, c, 0.36f, 1.36f, 0.36f, gold, goldBright)
        box(c, 0.18f, c, 0.36f, 1.36f, 0.36f, gold, goldBright)

        // Huge iron clasp lock on front
        box(0f, 0.62f, 1.20f, 0.56f, 0.56f, 0.16f, iron, gold)
        box(0f, 0.72f, 1.26f, 0.28f, 0.32f, 0.10f, gold, goldBright)

        // Overflowing mountain of glittering gold coins & bars
        box(0f, 0.18f, 0f, 1.82f, 1.02f, 1.82f, 0xD9A226, gold)
        pyramid(0f, 1.20f, 0f, 1.72f, 0.70f, 1.72f, gold)
        crystal(-0.42f, 1.46f, 0.34f, 0.22f, 0.22f, 0.22f, goldBright)
        crystal(0.45f, 1.38f, -0.28f, 0.24f, 0.20f, 0.24f, goldBright)
    }.build()

    // 6. ELIXIR STORAGE (3x3) — Brass-Ribbed Crystal Reservoir Dome
    private fun buildElixirStorage(): ColorMesh = MeshBuilder(4096).apply {
        val stone = 0x7A7E78
        val brass = 0xD4A238
        val elixir = 0x2CE3D4
        val elixirBright = 0x8CF9EE

        cylinder(0f, 0f, 0f, 1.34f, 1.26f, 0.24f, 10, stone, 0x9E988A)
        cylinder(0f, 0.24f, 0f, 1.06f, 1.12f, 0.90f, 12, elixir, elixirBright)
        cylinder(0f, 1.14f, 0f, 1.12f, 0.80f, 0.58f, 12, 0x21C7BA, elixirBright)
        cylinder(0f, 1.72f, 0f, 0.80f, 0.28f, 0.36f, 12, elixirBright, 0xCCFDF7)
        // Brass horizontal belt & spire cap
        cylinder(0f, 0.92f, 0f, 1.18f, 1.18f, 0.16f, 12, brass, 0xFFD86B)
        cylinder(0f, 2.06f, 0f, 0.34f, 0.06f, 0.42f, 8, brass)
        // 4 brass structural ribs
        for (s in 0..3) {
            val a = s * kotlin.math.PI.toFloat() / 2f + 0.785f
            val x = kotlin.math.cos(a) * 1.12f
            val z = kotlin.math.sin(a) * 1.12f
            box(x, 0.24f, z, 0.18f, 1.30f, 0.18f, brass)
        }
    }.build()

    // 7. ARCHER TOWER (2x2) — Tall Watchtower With Battlements & Royal Canopy
    private fun buildArcherTower(): ColorMesh = MeshBuilder(3072).apply {
        val stone = 0x968E7E
        val wood = 0x7A4F2B
        val woodDark = 0x4E3219
        val roof = 0x1D5C47
        val gold = 0xE8B94A
        val crimson = 0xC83E37

        // Stone base plinth
        box(0f, 0f, 0f, 1.72f, 0.28f, 1.72f, 0x757065, stone)
        // 4 tapered wooden support legs
        val l = 0.56f
        box(-l, 0.28f, -l, 0.24f, 1.82f, 0.24f, wood)
        box(l, 0.28f, -l, 0.24f, 1.82f, 0.24f, wood)
        box(-l, 0.28f, l, 0.24f, 1.82f, 0.24f, wood)
        box(l, 0.28f, l, 0.24f, 1.82f, 0.24f, wood)
        // Mid cross-braces
        box(0f, 1.10f, l, 1.24f, 0.14f, 0.12f, woodDark)
        box(0f, 1.10f, -l, 1.24f, 0.14f, 0.12f, woodDark)
        box(l, 1.10f, 0f, 0.12f, 0.14f, 1.24f, woodDark)
        box(-l, 1.10f, 0f, 0.12f, 0.14f, 1.24f, woodDark)

        // Elevated wooden platform deck
        box(0f, 2.04f, 0f, 1.66f, 0.22f, 1.66f, wood, 0x9C6B3B)
        // Parapet railing + crimson/gold shield banners
        box(0f, 2.26f, 0.74f, 1.62f, 0.42f, 0.16f, stone, gold)
        box(0f, 2.26f, -0.74f, 1.62f, 0.42f, 0.16f, stone, gold)
        box(0.74f, 2.26f, 0f, 0.16f, 0.42f, 1.40f, stone, gold)
        box(-0.74f, 2.26f, 0f, 0.16f, 0.42f, 1.40f, stone, gold)
        box(0f, 2.18f, 0.85f, 0.48f, 0.46f, 0.08f, crimson, gold)
        box(0.85f, 2.18f, 0f, 0.08f, 0.46f, 0.48f, crimson, gold)

        // Corner roof poles + pointed royal emerald canopy
        box(-0.66f, 2.68f, -0.66f, 0.12f, 0.72f, 0.12f, woodDark)
        box(0.66f, 2.68f, -0.66f, 0.12f, 0.72f, 0.12f, woodDark)
        box(-0.66f, 2.68f, 0.66f, 0.12f, 0.72f, 0.12f, woodDark)
        box(0.66f, 2.68f, 0.66f, 0.12f, 0.72f, 0.12f, woodDark)
        pyramid(0f, 3.36f, 0f, 1.88f, 0.76f, 1.88f, roof)
        cylinder(0f, 4.10f, 0f, 0.08f, 0.02f, 0.34f, 6, gold)
    }.build()

    // 8. CANNON BASE (2x2) — Cobblestone Ring + Wheeled Gun Carriage
    private fun buildCannonBase(): ColorMesh = MeshBuilder(2048).apply {
        val stone = 0x8B867A
        val stoneDark = 0x625E55
        val wood = 0x6B4423
        val gold = 0xE8B94A

        cylinder(0f, 0f, 0f, 0.96f, 0.90f, 0.22f, 10, stoneDark, stone)
        cylinder(0f, 0.22f, 0f, 0.74f, 0.70f, 0.12f, 10, 0x9C9688, stone)
        // Sturdy timber mount
        box(-0.34f, 0.34f, 0f, 0.18f, 0.42f, 0.76f, wood)
        box(0.34f, 0.34f, 0f, 0.18f, 0.42f, 0.76f, wood)
        // Brass wheels on sides
        cylinder(-0.48f, 0.32f, -0.05f, 0.22f, 0.22f, 0.10f, 8, gold)
        cylinder(0.48f, 0.32f, -0.05f, 0.22f, 0.22f, 0.10f, 8, gold)
        // Decorative stack of iron cannonballs
        crystal(-0.56f, 0.34f, 0.56f, 0.14f, 0.14f, 0.14f, 0x2F353B)
        crystal(-0.36f, 0.34f, 0.62f, 0.14f, 0.14f, 0.14f, 0x2F353B)
    }.build()

    // 9. BARRACKS (3x3) — Fortified Medjai Training Hall & Courtyard
    private fun buildBarracks(): ColorMesh = MeshBuilder(4096).apply {
        val sand = 0xDEC498
        val stone = 0x8C877A
        val wood = 0x6B4423
        val crimson = 0xB83932
        val gold = 0xE8B94A
        val emerald = 0x1D5C47

        // Stone courtyard floor
        box(0f, 0f, 0f, 2.74f, 0.14f, 2.74f, stone, 0xB8A689)
        // Main barracks hall set toward back
        box(0f, 0.14f, -0.32f, 2.15f, 1.15f, 1.56f, sand, stone)
        // Wide dark timber doorway
        box(0f, 0.14f, 0.48f, 0.72f, 0.76f, 0.12f, 0x3A2414)
        // Crimson & gold pitched roof
        gableRoof(0f, 1.26f, -0.32f, 2.38f, 0.90f, 1.82f, crimson, alongX = true)
        box(0f, 2.12f, -0.32f, 2.42f, 0.12f, 0.16f, gold)

        // Shield emblem above entrance
        crystal(0f, 1.48f, 0.62f, 0.24f, 0.28f, 0.10f, gold)

        // Training yard wooden fence front-left & front-right
        box(-0.92f, 0.14f, 1.12f, 0.72f, 0.38f, 0.12f, wood)
        box(0.92f, 0.14f, 1.12f, 0.72f, 0.38f, 0.12f, wood)

        // Weapon rack & glowing forge brazier
        box(-0.78f, 0.14f, 0.78f, 0.38f, 0.56f, 0.22f, wood)
        box(0.84f, 0.14f, 0.78f, 0.38f, 0.38f, 0.38f, stone, 0x3D3A34)
        crystal(0.84f, 0.60f, 0.78f, 0.16f, 0.20f, 0.16f, 0xFF9F2E)

        // Twin emerald-gold war flags
        box(-1.12f, 0.14f, -0.95f, 0.08f, 1.88f, 0.08f, wood)
        box(-0.92f, 1.56f, -0.95f, 0.40f, 0.44f, 0.05f, emerald)
        box(1.12f, 0.14f, -0.95f, 0.08f, 1.88f, 0.08f, wood)
        box(0.92f, 1.56f, -0.95f, 0.40f, 0.44f, 0.05f, emerald)
    }.build()
}
