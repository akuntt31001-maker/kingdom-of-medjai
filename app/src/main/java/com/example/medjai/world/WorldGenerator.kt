package com.example.medjai.world

import com.example.medjai.core.DecoKind
import com.example.medjai.core.WorldDecoration
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates the lush highland green kingdom terrain, sandstone plaza paths,
 * sparkling turquoise river with stone bridge, and surrounding forest/rock props.
 */
class WorldGenerator {
    val terrainMesh: ColorMesh
    val waterMesh: ColorMesh
    val pineMesh: ColorMesh
    val oakMesh: ColorMesh
    val palmMesh: ColorMesh
    val rockMesh: ColorMesh
    val bushMesh: ColorMesh
    val torchPostMesh: ColorMesh
    val decorations: List<WorldDecoration>

    init {
        terrainMesh = buildTerrain()
        waterMesh = buildRiver()
        pineMesh = buildPineTree()
        oakMesh = buildOakTree()
        palmMesh = buildPalmTree()
        rockMesh = buildRockCluster()
        bushMesh = buildBush()
        torchPostMesh = buildTorchPost()
        decorations = generateDecorations()
    }

    private fun buildTerrain(): ColorMesh = MeshBuilder(16384).apply {
        // Outer highland meadow floor (extends to +/- 28)
        box(0f, -1.6f, 0f, 56f, 1.54f, 56f, 0x3D6A3B, 0x4E8644)

        // Subtle stepped outer ridge frames for dramatic diorama horizon
        box(-21f, -0.06f, 0f, 10f, 0.65f, 44f, 0x487940, 0x58934A)
        box(0f, -0.06f, -21f, 44f, 0.72f, 10f, 0x44733D, 0x538B47)

        // Riverbed recessed trench on East (+X = 13.5 .. 17.5)
        box(15.5f, -0.60f, 0f, 4.4f, 0.56f, 56f, 0x7A6D53, 0x9E8D68)

        // Playable 20x20 emerald checkered kingdom meadow
        val greenA = 0x62A84B
        val greenB = 0x589E44
        val roadA = 0xD8C398
        val roadB = 0xCEB789

        for (gz in 0 until GridSystem.GRID_SIZE) {
            for (gx in 0 until GridSystem.GRID_SIZE) {
                val x0 = gx - GridSystem.HALF_GRID
                val z0 = gz - GridSystem.HALF_GRID
                val x1 = x0 + 1f
                val z1 = z0 + 1f
                val isCheck = (gx + gz) % 2 == 0

                // Subtle royal sandstone plaza cross-roads radiating from Town Hall (center 8..11)
                val isPlaza = gx in 8..11 && gz in 8..11
                val isPath = (gx in 9..10 && gz in 2..17) || (gz in 9..10 && gx in 2..17)
                val hex = when {
                    isPlaza || isPath -> if (isCheck) roadA else roadB
                    else -> if (isCheck) greenA else greenB
                }
                quad(x0, 0f, z1, x1, 0f, z1, x1, 0f, z0, x0, 0f, z0, hex, 1.0f)
            }
        }

        // Low sandstone border curbing framing the 20x20 kingdom plot
        val curb = 0xCBB58A
        val curbDark = 0xA69168
        box(0f, -0.02f, -10.22f, 20.88f, 0.16f, 0.44f, curbDark, curb)
        box(0f, -0.02f, 10.22f, 20.88f, 0.16f, 0.44f, curbDark, curb)
        box(-10.22f, -0.02f, 0f, 0.44f, 0.16f, 20.0f, curbDark, curb)
        box(10.22f, -0.02f, 0f, 0.44f, 0.16f, 20.0f, curbDark, curb)

        // Stone arched bridge crossing the eastern river aligned with main road
        box(15.5f, 0.04f, 0f, 5.2f, 0.24f, 2.8f, 0x9B907E, 0xD2C1A0)
        box(15.5f, 0.28f, -1.26f, 5.2f, 0.34f, 0.28f, 0x8F8574, 0xB8A98E)
        box(15.5f, 0.28f, 1.26f, 5.2f, 0.34f, 0.28f, 0x8F8574, 0xB8A98E)

        // Subtle dirt road continuing over the bridge
        quad(10.4f, 0.01f, 1.0f, 13.0f, 0.01f, 1.0f, 13.0f, 0.01f, -1.0f, 10.4f, 0.01f, -1.0f, roadA)
        quad(18.0f, 0.01f, 1.0f, 22.0f, 0.01f, 1.0f, 22.0f, 0.01f, -1.0f, 18.0f, 0.01f, -1.0f, roadA)
    }.build()

    private fun buildRiver(): ColorMesh = MeshBuilder(256).apply {
        // Sparkling turquoise fantasy oasis river sheet
        quad(13.3f, -0.18f, 28f, 17.7f, -0.18f, 28f, 17.7f, -0.18f, -28f, 13.3f, -0.18f, -28f, 0x24C6C0)
    }.build()

    private fun buildPineTree(): ColorMesh = MeshBuilder(1024).apply {
        cylinder(0f, 0f, 0f, 0.20f, 0.14f, 0.72f, 6, 0x6B4423)
        cylinder(0f, 0.56f, 0f, 0.96f, 0.08f, 1.10f, 7, 0x29693E)
        cylinder(0f, 1.28f, 0f, 0.76f, 0.06f, 0.96f, 7, 0x337F49)
        cylinder(0f, 1.92f, 0f, 0.50f, 0.0f, 0.76f, 7, 0x419956)
    }.build()

    private fun buildOakTree(): ColorMesh = MeshBuilder(1024).apply {
        cylinder(0f, 0f, 0f, 0.24f, 0.17f, 0.96f, 7, 0x6F4A28)
        // Lush stylized canopy clusters
        crystal(0f, 1.48f, 0f, 0.92f, 0.68f, 0.88f, 0x3D8F41)
        crystal(0.45f, 1.32f, 0.28f, 0.56f, 0.44f, 0.54f, 0x4FA64E)
        crystal(-0.42f, 1.36f, -0.22f, 0.54f, 0.42f, 0.52f, 0x317A36)
    }.build()

    private fun buildPalmTree(): ColorMesh = MeshBuilder(1024).apply {
        cylinder(0f, 0f, 0f, 0.20f, 0.13f, 2.25f, 6, 0x9C7248)
        for (i in 0 until 6) {
            val a = i * (2f * PI.toFloat() / 6f)
            val dx = cos(a) * 0.92f
            val dz = sin(a) * 0.92f
            val px = -sin(a) * 0.26f
            val pz = cos(a) * 0.26f
            tri(0f, 2.25f, 0f, dx + px, 1.82f, dz + pz, dx - px, 1.82f, dz - pz, 0x4EA346, if (i % 2 == 0) 1.05f else 0.90f)
        }
    }.build()

    private fun buildRockCluster(): ColorMesh = MeshBuilder(512).apply {
        crystal(-0.22f, 0.26f, 0.12f, 0.54f, 0.38f, 0.48f, 0x8A877B)
        crystal(0.32f, 0.20f, -0.18f, 0.40f, 0.30f, 0.36f, 0x737065)
        crystal(0.05f, 0.18f, 0.40f, 0.28f, 0.20f, 0.26f, 0x9C988B)
    }.build()

    private fun buildBush(): ColorMesh = MeshBuilder(512).apply {
        crystal(0f, 0.26f, 0f, 0.44f, 0.30f, 0.42f, 0x419446)
        crystal(0.28f, 0.20f, 0.16f, 0.28f, 0.22f, 0.26f, 0x54AD52)
        crystal(-0.18f, 0.38f, 0.18f, 0.10f, 0.09f, 0.10f, 0xFFD147) // little blossom
    }.build()

    private fun buildTorchPost(): ColorMesh = MeshBuilder(256).apply {
        box(0f, 0f, 0f, 0.22f, 0.26f, 0.22f, 0x8F8574)
        cylinder(0f, 0.26f, 0f, 0.09f, 0.08f, 1.05f, 6, 0x5C3E24)
        cylinder(0f, 1.30f, 0f, 0.18f, 0.22f, 0.16f, 6, 0xE8B94A)
    }.build()

    private fun generateDecorations(): List<WorldDecoration> {
        val list = mutableListOf<WorldDecoration>()
        val rng = Random(4207)

        // Corner royal banner torches framing the buildable kingdom boundary
        val cornerCoords = listOf(
            -10.3f to -10.3f, 10.3f to -10.3f,
            -10.3f to 10.3f, 10.3f to 10.3f,
            10.3f to -1.7f, 10.3f to 1.7f,
            -1.7f to 10.3f, 1.7f to 10.3f
        )
        for ((x, z) in cornerCoords) {
            list.add(WorldDecoration(x, z, 1.0f, 0f, DecoKind.BANNER_TORCH))
        }

        // Scenic pines and oaks surrounding the north & west highland border
        repeat(24) {
            val x = -15.8f + rng.nextFloat() * 27f
            val z = -16.2f + rng.nextFloat() * 4.8f
            val kind = if (rng.nextFloat() < 0.55f) DecoKind.PINE_TREE else DecoKind.OAK_TREE
            list.add(WorldDecoration(x, z, 0.85f + rng.nextFloat() * 0.55f, rng.nextFloat() * 360f, kind))
        }
        repeat(18) {
            val x = -16.0f + rng.nextFloat() * 4.6f
            val z = -11.5f + rng.nextFloat() * 26.0f
            val kind = if (rng.nextFloat() < 0.5f) DecoKind.PINE_TREE else DecoKind.OAK_TREE
            list.add(WorldDecoration(x, z, 0.85f + rng.nextFloat() * 0.55f, rng.nextFloat() * 360f, kind))
        }
        repeat(14) {
            val x = -14.5f + rng.nextFloat() * 26f
            val z = 11.4f + rng.nextFloat() * 4.8f
            val kind = if (rng.nextFloat() < 0.5f) DecoKind.OAK_TREE else DecoKind.BUSH
            list.add(WorldDecoration(x, z, 0.80f + rng.nextFloat() * 0.45f, rng.nextFloat() * 360f, kind))
        }
        // Oasis palm trees framing the turquoise riverbanks
        val riverZ = listOf(-12f, -8f, -4.5f, 4.5f, 8.5f, 12.5f)
        for (rz in riverZ) {
            list.add(WorldDecoration(12.2f, rz, 0.95f + rng.nextFloat() * 0.25f, rng.nextFloat() * 360f, DecoKind.PALM_TREE))
            list.add(WorldDecoration(18.8f, rz + 1.2f, 0.9f + rng.nextFloat() * 0.35f, rng.nextFloat() * 360f, DecoKind.PALM_TREE))
        }
        // Rocks & bushes along the border edges
        val boulders = listOf(
            -11.8f to -7.2f, -12.4f to 3.4f, 5.2f to -11.9f, -6.5f to 11.8f, 7.6f to 11.9f, 12.1f to 6.5f
        )
        for ((bx, bz) in boulders) {
            list.add(WorldDecoration(bx, bz, 0.8f + rng.nextFloat() * 0.4f, rng.nextFloat() * 360f, DecoKind.ROCK_CLUSTER))
        }
        return list
    }
}
