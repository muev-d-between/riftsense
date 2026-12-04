package io.github.riftsense.core.data

import android.content.Context
import io.github.riftsense.core.model.ArabicNamesFile
import io.github.riftsense.core.model.Build
import io.github.riftsense.core.model.BuildRules
import io.github.riftsense.core.model.ChampionsFile
import io.github.riftsense.core.model.DataManifest
import io.github.riftsense.core.model.EngineConfig
import io.github.riftsense.core.model.ItemsFile
import io.github.riftsense.core.model.MatchupFile
import io.github.riftsense.core.model.RiftSnapshot
import io.github.riftsense.core.model.RunesFile
import io.github.riftsense.core.model.SpellsFile
import io.github.riftsense.core.model.TierFile
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

class SnapshotStore(
    private val rootDir: File,
    private val json: Json = SnapshotJson,
) {
    fun loadActive(): RiftSnapshot? {
        val pointer = File(rootDir, ACTIVE_FILE)
        if (!pointer.isFile) return null
        val directoryName = runCatching { pointer.readText().trim() }.getOrNull()
            ?: return null
        if (directoryName.isBlank() || directoryName.contains('/') || directoryName.contains('\\')) {
            return null
        }
        val directory = File(File(rootDir, SNAPSHOT_DIR), directoryName)
        if (!directory.isDirectory) return null
        return runCatching { loadDirectory(directory) }.getOrNull()
    }

    fun loadDirectory(directory: File): RiftSnapshot {
        val manifestBytes = File(directory, MANIFEST_FILE).readBytes()
        return SnapshotCodec.parse(manifestBytes, json) { path ->
            File(directory, path).readBytes()
        }
    }

    fun install(
        manifestBytes: ByteArray,
        files: Map<String, ByteArray>,
    ): RiftSnapshot {
        val manifest = SnapshotCodec.decodeManifest(manifestBytes, json)
        require(manifest.schemaVersion == SnapshotCodec.SCHEMA_VERSION) {
            "Unsupported schema version ${manifest.schemaVersion}"
        }
        val expectedPaths = manifest.files.map { it.path }.toSet()
        require(expectedPaths == files.keys) {
            "Manifest/files mismatch: expected $expectedPaths, got ${files.keys}"
        }

        manifest.files.forEach { entry ->
            val bytes = files.getValue(entry.path)
            require(bytes.size.toLong() == entry.bytes) {
                "Size mismatch for ${entry.path}"
            }
            require(ManifestVerifier.verify(bytes, entry.sha256)) {
                "SHA-256 mismatch for ${entry.path}"
            }
        }

        val manifestHash = ManifestVerifier.sha256(manifestBytes).take(12)
        val snapshotName = "${manifest.patch}-$manifestHash"
        val finalDir = File(File(rootDir, SNAPSHOT_DIR), snapshotName)
        if (finalDir.isDirectory) {
            activate(snapshotName)
            return loadDirectory(finalDir)
        }

        val stagingDir = File(rootDir, "staging-${UUID.randomUUID()}")
        try {
            manifest.files.forEach { entry ->
                val target = File(stagingDir, entry.path)
                target.parentFile?.mkdirs()
                target.writeBytes(files.getValue(entry.path))
            }
            File(stagingDir, MANIFEST_FILE).writeBytes(manifestBytes)
            val snapshot = loadDirectory(stagingDir)
            finalDir.parentFile?.mkdirs()
            Files.move(
                stagingDir.toPath(),
                finalDir.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
            )
            activate(snapshotName)
            return snapshot
        } catch (failure: Throwable) {
            stagingDir.deleteRecursively()
            throw IOException("Could not install snapshot", failure)
        }
    }

    private fun activate(snapshotName: String) {
        rootDir.mkdirs()
        val temp = File(rootDir, "$ACTIVE_FILE.tmp")
        temp.writeText(snapshotName)
        Files.move(
            temp.toPath(),
            File(rootDir, ACTIVE_FILE).toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    }

    companion object {
        const val ACTIVE_FILE = "active.txt"
        const val MANIFEST_FILE = "manifest.json"
        const val SNAPSHOT_DIR = "snapshots"

        fun loadBundled(
            context: Context,
            assetPath: String = "rift-data",
            json: Json = SnapshotJson,
        ): RiftSnapshot {
            val manifestBytes = context.assets.open("$assetPath/$MANIFEST_FILE").use { it.readBytes() }
            return SnapshotCodec.parse(manifestBytes, json) { path ->
                context.assets.open("$assetPath/$path").use { it.readBytes() }
            }
        }

        fun loadBundledManifest(
            context: Context,
            assetPath: String = "rift-data",
            json: Json = SnapshotJson,
        ): DataManifest {
            val manifestBytes = context.assets.open("$assetPath/$MANIFEST_FILE").use { it.readBytes() }
            return SnapshotCodec.decodeManifest(manifestBytes, json)
        }
    }
}

val SnapshotJson = Json {
    ignoreUnknownKeys = false
    explicitNulls = false
    encodeDefaults = true
}

object SnapshotCodec {
    const val SCHEMA_VERSION = 1

    fun decodeManifest(bytes: ByteArray, json: Json): DataManifest =
        json.decodeFromString(DataManifest.serializer(), bytes.decodeToString())

    fun parse(
        manifestBytes: ByteArray,
        json: Json,
        readFile: (String) -> ByteArray,
    ): RiftSnapshot {
        val manifest = decodeManifest(manifestBytes, json)
        require(manifest.schemaVersion == SCHEMA_VERSION) {
            "Unsupported schema version ${manifest.schemaVersion}"
        }
        fun bytes(path: String): ByteArray = readFile(path)
        fun <T> decode(path: String, deserializer: kotlinx.serialization.DeserializationStrategy<T>): T =
            json.decodeFromString(deserializer, bytes(path).decodeToString())

        val champions = decode(ROOT_CHAMPIONS, ChampionsFile.serializer())
        val items = decode(ROOT_ITEMS, ItemsFile.serializer())
        val runes = decode(ROOT_RUNES, RunesFile.serializer())
        val spells = decode(ROOT_SPELLS, SpellsFile.serializer())
        val arabicNames = decode(ROOT_AR_NAMES, ArabicNamesFile.serializer())
        val builds = mutableMapOf<String, Build>()
        val matchups = mutableMapOf<String, MatchupFile>()
        val tiers = mutableMapOf<String, TierFile>()

        manifest.files.forEach { entry ->
            when {
                entry.path.startsWith("builds/") -> {
                    val build = decode(entry.path, Build.serializer())
                    builds["${build.id}:${build.role}"] = build
                }

                entry.path.startsWith("matchups/") -> {
                    val matchup = decode(entry.path, MatchupFile.serializer())
                    matchups["${matchup.role}:${matchup.id}"] = matchup
                }

                entry.path.startsWith("tiers/") -> {
                    val tier = decode(entry.path, TierFile.serializer())
                    tiers[tier.role] = tier
                }
            }
        }

        require(champions.champions.map { it.id }.toSet().size == champions.champions.size) {
            "Duplicate champion IDs in champions.json"
        }

        val paths = manifest.files.map { it.path }.toSet()
        val engineConfig = if (ROOT_ENGINE_CONFIG in paths) {
            decode(ROOT_ENGINE_CONFIG, EngineConfig.serializer())
        } else {
            EngineConfig()
        }
        val buildRules = if (ROOT_BUILD_RULES in paths) {
            decode(ROOT_BUILD_RULES, BuildRules.serializer())
        } else {
            BuildRules()
        }

        return RiftSnapshot(
            patch = manifest.patch,
            generatedAt = manifest.generatedAt,
            champions = champions,
            items = items,
            runes = runes,
            spells = spells,
            builds = builds,
            matchups = matchups,
            tiers = tiers,
            arabicNames = arabicNames,
            engineConfig = engineConfig,
            buildRules = buildRules,
        )
    }

    private const val ROOT_ENGINE_CONFIG = "engine_config.json"
    private const val ROOT_BUILD_RULES = "build_rules.json"
    private const val ROOT_CHAMPIONS = "champions.json"
    private const val ROOT_ITEMS = "items.json"
    private const val ROOT_RUNES = "runes.json"
    private const val ROOT_SPELLS = "spells.json"
    private const val ROOT_AR_NAMES = "ar_names.json"
}
