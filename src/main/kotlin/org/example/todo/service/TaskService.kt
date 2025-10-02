package org.example.todo.service

import java.time.Instant
import java.time.LocalDate
import org.example.todo.model.Priority
import org.example.todo.model.Task
import org.example.todo.storage.TaskRepository

class TaskService(private val repo: TaskRepository) {

    fun list(filter: Filter = Filter.Pending, sort: Sort = Sort.ByCreated): List<Task> {
        val tasks = repo.getAll()
        val filtered = when (filter) {
            Filter.All -> tasks
            Filter.Pending -> tasks.filter { !it.completed }
            Filter.Done -> tasks.filter { it.completed }
        }
        return when (sort) {
            Sort.ByCreated -> filtered.sortedBy { it.createdAt }
            Sort.ByDue -> {
                val byDue = compareBy<Task> { it.due ?: LocalDate.MAX }
                    .thenBy { it.createdAt }
                filtered.sortedWith(byDue)
            }
            Sort.ByPriority -> filtered.sortedByDescending { it.priority }
        }
    }

    fun add(title: String, priority: Priority = Priority.MEDIUM, due: LocalDate? = null): Task {
        require(title.isNotBlank()) { "Title must not be blank" }
        val tasks = repo.getAll().toMutableList()
        val task = Task(title = title.trim(), priority = priority, due = due)
        tasks.add(task)
        repo.saveAll(tasks)
        return task
    }

    fun remove(idPrefix: String): Task? {
        val tasks = repo.getAll().toMutableList()
        val idx = tasks.indexOfFirst { it.id.startsWith(idPrefix, ignoreCase = true) }
        if (idx == -1) return null
        val removed = tasks.removeAt(idx)
        repo.saveAll(tasks)
        return removed
    }

    fun markDone(idPrefix: String): Task? {
        val tasks = repo.getAll().toMutableList()
        val idx = tasks.indexOfFirst { it.id.startsWith(idPrefix, ignoreCase = true) }
        if (idx == -1) return null
        val t = tasks[idx]
        if (t.completed) return t
        val done = t.copy(completed = true, completedAt = Instant.now())
        tasks[idx] = done
        repo.saveAll(tasks)
        return done
    }

    fun stats(): Stats {
        val tasks = repo.getAll()
        val total = tasks.size
        val done = tasks.count { it.completed }
        val pending = total - done
        val overdue = tasks.count { it.isOverdue }
        return Stats(total, pending, done, overdue)
    }

    data class Stats(val total: Int, val pending: Int, val done: Int, val overdue: Int)

    sealed interface Filter {
        data object All : Filter
        data object Pending : Filter
        data object Done : Filter
    }

    sealed interface Sort {
        data object ByCreated : Sort
        data object ByDue : Sort
        data object ByPriority : Sort
    }
}
