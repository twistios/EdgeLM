package ai.edgelm.runtime

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.Properties
import java.util.UUID
import kotlin.math.ceil

/** Local, user-imported GGUF models. The files are private to the app and survive restarts. */
object ImportedModelStore {
    private const val ID_PREFIX = "imported-"
    private const val MIB = 1024L * 1024L
    private val GGUF_MAGIC = byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte())

    /** Copy one selected document into app storage and return its picker entry. Takes ownership of [input]. */
    fun importModel(
        displayName: String,
        input: InputStream,
        modelsDirectory: File,
        metadataDirectory: File,
    ): ModelSpec = input.use { source ->
        val sourceName = displayName.substringAfterLast('/').substringAfterLast('\\').trim()
        require(sourceName.endsWith(".gguf", ignoreCase = true)) {
            "Choose a file with the .gguf extension."
        }
        val name = sourceName.dropLast(5).trim().ifBlank { "Imported model" }
        ensureDirectory(modelsDirectory)
        ensureDirectory(metadataDirectory)

        // A previous process may have been killed while copying a large model.
        modelsDirectory.listFiles()?.filter { it.name.startsWith(".$ID_PREFIX") && it.name.endsWith(".gguf.part") }
            ?.forEach { it.delete() }
        metadataDirectory.listFiles()?.filter { it.name.startsWith(".$ID_PREFIX") && it.name.endsWith(".properties.part") }
            ?.forEach { it.delete() }

        val id = ID_PREFIX + UUID.randomUUID()
        val stagedFile = File(modelsDirectory, ".$id.gguf.part")
        val modelFile = File(modelsDirectory, "$id.gguf")
        val metadataFile = File(metadataDirectory, "$id.properties")
        val stagedMetadata = File(metadataDirectory, ".$id.properties.part")
        try {
            stagedFile.outputStream().buffered().use { output ->
                val magic = ByteArray(GGUF_MAGIC.size)
                var offset = 0
                while (offset < magic.size) {
                    val read = source.read(magic, offset, magic.size - offset)
                    if (read < 0) throw IOException("The selected file is too small to be a GGUF model.")
                    if (read == 0) {
                        val next = source.read()
                        if (next < 0) throw IOException("The selected file is too small to be a GGUF model.")
                        magic[offset++] = next.toByte()
                    } else {
                        offset += read
                    }
                }
                if (!magic.contentEquals(GGUF_MAGIC)) {
                    throw IOException("The selected file does not have a valid GGUF header.")
                }
                output.write(magic)
                source.copyTo(output, bufferSize = 1 shl 20)
            }
            val properties = Properties().apply { setProperty("name", name) }
            stagedMetadata.outputStream().buffered().use { properties.store(it, null) }
            if (!stagedMetadata.renameTo(metadataFile)) throw IOException("Could not save imported model details.")
            if (!stagedFile.renameTo(modelFile)) throw IOException("Could not save the imported model.")
            modelSpec(id, name, modelFile)
        } catch (exception: Exception) {
            stagedFile.delete()
            modelFile.delete()
            stagedMetadata.delete()
            metadataFile.delete()
            throw exception
        }
    }

    /** Read persisted imports, omitting entries whose model or metadata file is missing. */
    fun models(modelsDirectory: File, metadataDirectory: File): List<ModelSpec> =
        metadataDirectory.listFiles()?.asSequence()
            ?.filter { it.isFile && it.extension == "properties" && it.nameWithoutExtension.startsWith(ID_PREFIX) }
            ?.mapNotNull { metadataFile ->
                val id = metadataFile.nameWithoutExtension
                val modelFile = File(modelsDirectory, "$id.gguf")
                if (!modelFile.isFile || modelFile.length() < GGUF_MAGIC.size) return@mapNotNull null

                val name = try {
                    Properties().apply { metadataFile.inputStream().use(::load) }.getProperty("name")
                } catch (_: IOException) {
                    null
                } catch (_: IllegalArgumentException) {
                    null
                } ?: return@mapNotNull null
                modelSpec(id, name, modelFile)
            }
            ?.sortedBy { it.name }
            ?.toList()
            ?: emptyList()

    fun remove(modelsDirectory: File, metadataDirectory: File, id: String) {
        File(modelsDirectory, "$id.gguf").delete()
        File(metadataDirectory, "$id.properties").delete()
    }

    private fun modelSpec(id: String, name: String, file: File): ModelSpec {
        val sizeMb = ((file.length() + MIB - 1) / MIB).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        val estimatedRamMb = ceil(sizeMb * 1.5).toLong().coerceIn(512, Int.MAX_VALUE.toLong()).toInt()
        return ModelSpec(
            id = id,
            name = name,
            params = "Local",
            quant = "GGUF",
            sizeMb = sizeMb,
            ctx = "Unknown",
            minRamMb = estimatedRamMb,
            license = "Unknown",
            blurb = "Imported from a GGUF file stored on this device.",
            useCase = "Local chat with your imported model.",
            simpleName = name,
            simpleTagline = "Imported from a GGUF file on this device.",
            url = "",
            imported = true,
        )
    }

    private fun ensureDirectory(directory: File) {
        if ((!directory.exists() && !directory.mkdirs()) || !directory.isDirectory) {
            throw IOException("Could not prepare private model storage.")
        }
    }
}