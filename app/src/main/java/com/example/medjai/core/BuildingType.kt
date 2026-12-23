package com.example.medjai.core

enum class BuildingCategory(val displayName: String) {
    CORE("Kerajaan"),
    ECONOMY("Ekonomi"),
    DEFENSE("Pertahanan"),
    ARMY("Pasukan")
}

enum class BuildingType(
    val displayName: String,
    val description: String,
    val category: BuildingCategory,
    val footprint: Int,
    val maxLevel: Int,
    val baseCostGold: Int,
    val baseCostElixir: Int,
    val baseGoldStorage: Int = 0,
    val baseElixirStorage: Int = 0,
    val baseProductionPerMin: Int = 0,
    val baseLocalCapacity: Int = 0,
    val basePopulation: Int = 0,
    val baseDefenseDps: Int = 0,
    val baseHp: Int = 300
) {
    TOWN_HALL(
        displayName = "Town Hall",
        description = "Pusat kekuasaan Kerajaan Medjai. Membuka upgrade bangunan.",
        category = BuildingCategory.CORE,
        footprint = 4,
        maxLevel = 5,
        baseCostGold = 0,
        baseCostElixir = 0,
        baseGoldStorage = 2500,
        baseElixirStorage = 2500,
        baseHp = 1800
    ),
    HOUSE(
        displayName = "Rumah Penduduk",
        description = "Hunian warga & pekerja kerajaan untuk mempercepat pembangunan.",
        category = BuildingCategory.CORE,
        footprint = 2,
        maxLevel = 4,
        baseCostGold = 150,
        baseCostElixir = 0,
        basePopulation = 6,
        baseHp = 350
    ),
    GOLD_MINE(
        displayName = "Gold Mine",
        description = "Menambang emas secara otomatis sepanjang waktu (offline juga berjalan).",
        category = BuildingCategory.ECONOMY,
        footprint = 3,
        maxLevel = 5,
        baseCostGold = 0,
        baseCostElixir = 180,
        baseProductionPerMin = 24,
        baseLocalCapacity = 320,
        baseHp = 450
    ),
    ELIXIR_COLLECTOR(
        displayName = "Elixir Collector",
        description = "Menyerap energi kristal biru untuk memproduksi Elixir kerajaan.",
        category = BuildingCategory.ECONOMY,
        footprint = 3,
        maxLevel = 5,
        baseCostGold = 180,
        baseCostElixir = 0,
        baseProductionPerMin = 24,
        baseLocalCapacity = 320,
        baseHp = 450
    ),
    GOLD_STORAGE(
        displayName = "Gold Storage",
        description = "Brankas batu yang meningkatkan kapasitas maksimum Emas.",
        category = BuildingCategory.ECONOMY,
        footprint = 3,
        maxLevel = 5,
        baseCostGold = 0,
        baseCostElixir = 260,
        baseGoldStorage = 2500,
        baseHp = 700
    ),
    ELIXIR_STORAGE(
        displayName = "Elixir Storage",
        description = "Tangki kristal raksasa untuk menyimpan lebih banyak Elixir.",
        category = BuildingCategory.ECONOMY,
        footprint = 3,
        maxLevel = 5,
        baseCostGold = 260,
        baseCostElixir = 0,
        baseElixirStorage = 2500,
        baseHp = 700
    ),
    ARCHER_TOWER(
        displayName = "Archer Tower",
        description = "Menara pengawas tinggi dengan jarak tembak luas dan cepat.",
        category = BuildingCategory.DEFENSE,
        footprint = 2,
        maxLevel = 5,
        baseCostGold = 350,
        baseCostElixir = 0,
        baseDefenseDps = 22,
        baseHp = 600
    ),
    CANNON(
        displayName = "Cannon",
        description = "Meriam besi tempa berat untuk menghancurkan musuh di darat.",
        category = BuildingCategory.DEFENSE,
        footprint = 2,
        maxLevel = 5,
        baseCostGold = 300,
        baseCostElixir = 0,
        baseDefenseDps = 28,
        baseHp = 650
    ),
    BARRACKS(
        displayName = "Barracks",
        description = "Barak latihan prajurit Medjai lengkap dengan arena pedang.",
        category = BuildingCategory.ARMY,
        footprint = 3,
        maxLevel = 5,
        baseCostGold = 0,
        baseCostElixir = 320,
        basePopulation = 10,
        baseHp = 580
    );

    fun upgradeCostGold(currentLevel: Int): Int {
        if (this == TOWN_HALL) return 1000 * currentLevel * currentLevel
        return when (this) {
            HOUSE -> 200 * currentLevel
            ELIXIR_COLLECTOR -> 260 * currentLevel * currentLevel
            ELIXIR_STORAGE -> 320 * currentLevel * currentLevel
            ARCHER_TOWER -> 450 * currentLevel * currentLevel
            CANNON -> 400 * currentLevel * currentLevel
            else -> 0
        }
    }

    fun upgradeCostElixir(currentLevel: Int): Int {
        return when (this) {
            GOLD_MINE -> 260 * currentLevel * currentLevel
            GOLD_STORAGE -> 320 * currentLevel * currentLevel
            BARRACKS -> 420 * currentLevel * currentLevel
            else -> 0
        }
    }

    fun requiredTownHallForUpgrade(currentLevel: Int): Int {
        if (this == TOWN_HALL) return currentLevel
        return (currentLevel + 1).coerceAtMost(TOWN_HALL.maxLevel)
    }

    fun productionPerMin(level: Int): Int {
        if (baseProductionPerMin == 0) return 0
        return (baseProductionPerMin * (1.0 + (level - 1) * 0.65)).toInt()
    }

    fun localCapacity(level: Int): Int {
        if (baseLocalCapacity == 0) return 0
        return (baseLocalCapacity * (1.0 + (level - 1) * 0.85)).toInt()
    }

    fun goldStorageBonus(level: Int): Int {
        if (baseGoldStorage == 0) return 0
        return baseGoldStorage * level
    }

    fun elixirStorageBonus(level: Int): Int {
        if (baseElixirStorage == 0) return 0
        return baseElixirStorage * level
    }

    fun maxHp(level: Int): Int {
        return (baseHp * (1.0 + (level - 1) * 0.35)).toInt()
    }

    fun defenseDps(level: Int): Int {
        if (baseDefenseDps == 0) return 0
        return (baseDefenseDps * (1.0 + (level - 1) * 0.45)).toInt()
    }

    fun populationBonus(level: Int): Int {
        if (basePopulation == 0) return 0
        return basePopulation + (level - 1) * 4
    }

    fun isProducer(): Boolean = this == GOLD_MINE || this == ELIXIR_COLLECTOR
    fun isRemovable(): Boolean = this != TOWN_HALL
}
