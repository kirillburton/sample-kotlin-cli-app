package org.example.todo.storage

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.example.todo.model.JsonFormat
import org.example.todo.model.Task

class FileTaskRepository(
    private val file: Path
) : TaskRepository {

    private val lock = ReentrantReadWriteLock()
    private val serializer = ListSerializer(Task.serializer())

    init {
        ensureParentExists()
    }

    override fun getAll(): List<Task> = lock.read {
        if (!Files.exists(file)) return emptyList()
        val bytes = Files.readAllBytes(file)
        if (bytes.isEmpty()) return emptyList()
        val text = bytes.toString(Charsets.UTF_8)
        return try {
            JsonFormat.relaxed.decodeFromString(serializer, text)
        } catch (e: Exception) {
            throw IOException("Failed to parse tasks file: ${file.toAbsolutePath()}", e)
        }
    }

    override fun saveAll(tasks: List<Task>) {
        lock.write {
            ensureParentExists()
            val json = JsonFormat.strict.encodeToString(serializer, tasks)
            val tmp = file.resolveSibling(file.fileName.toString() + ".tmp")
            Files.writeString(tmp, json)
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        }
    }

    private fun ensureParentExists() {
        val parent = file.parent
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent)
        }
    }
}
