package org.example.todo

import kotlin.io.path.createTempDirectory
import kotlin.io.path.deleteIfExists
import kotlin.io.path.div
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.example.todo.model.Priority
import org.example.todo.service.TaskService
import org.example.todo.storage.FileTaskRepository

class TaskServiceTest {
    private lateinit var tempDir: java.nio.file.Path

    @BeforeTest
    fun setup() {
        tempDir = createTempDirectory("todo-test-")
    }

    @AfterTest
    fun cleanup() {
        tempDir.toFile().deleteRecursively()
    }

    @Test
    fun endToEnd_add_list_done_remove_stats() {
        val file = tempDir / "tasks.json"
        val repo = FileTaskRepository(file)
        val service = TaskService(repo)

        val t1 = service.add("Buy milk", Priority.HIGH, null)
        val t2 = service.add("Write report", Priority.MEDIUM, java.time.LocalDate.now().plusDays(1))

        val pending = service.list()
        assertEquals(2, pending.size)

        val done = service.markDone(t1.id.substring(0, 8))
        assertNotNull(done)
        assertEquals(true, done.completed)

        val stats = service.stats()
        assertEquals(2, stats.total)
        assertEquals(1, stats.pending)
        assertEquals(1, stats.done)

        val removed = service.remove(t2.id.substring(0, 8))
        assertNotNull(removed)

        val after = service.list(TaskService.Filter.All)
        assertEquals(1, after.size)
    }
}
