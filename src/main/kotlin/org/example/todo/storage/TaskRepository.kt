package org.example.todo.storage

import org.example.todo.model.Task

interface TaskRepository {
    fun getAll(): List<Task>
    fun saveAll(tasks: List<Task>)
}
