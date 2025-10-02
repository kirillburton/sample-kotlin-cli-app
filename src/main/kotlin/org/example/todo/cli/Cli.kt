package org.example.todo.cli

import java.nio.file.Path
import java.time.LocalDate
import org.example.todo.model.Priority
import org.example.todo.model.Task
import org.example.todo.service.TaskService
import org.example.todo.storage.FileTaskRepository

class Cli(private val service: TaskService) {

    fun run(args: Array<String>): Int {
        if (args.isEmpty()) {
            printHelp()
            return 0
        }
        return try {
            when (val cmd = args[0].lowercase()) {
                "help", "-h", "--help" -> { printHelp(); 0 }
                "add" -> cmdAdd(args.drop(1))
                "list", "ls" -> cmdList(args.drop(1))
                "done" -> cmdDone(args.drop(1))
                "remove", "rm", "del" -> cmdRemove(args.drop(1))
                "stats" -> cmdStats()
                else -> {
                    println("Unknown command: $cmd\n"); printHelp(); 2
                }
            }
        } catch (e: IllegalArgumentException) {
            println("Error: ${e.message}")
            2
        } catch (e: Exception) {
            println("Unexpected error: ${e.message}")
            3
        }
    }

    private fun cmdAdd(args: List<String>): Int {
        if (args.isEmpty()) {
            println("Usage: add <title> [--priority <low|medium|high>] [--due <YYYY-MM-DD>]")
            return 2
        }
        var titleParts = mutableListOf<String>()
        var priority: Priority = Priority.MEDIUM
        var due: LocalDate? = null

        var i = 0
        while (i < args.size) {
            when (val a = args[i]) {
                "--priority", "-p" -> {
                    val value = args.getOrNull(++i) ?: return flagValueMissing("--priority")
                    priority = Priority.fromString(value)
                        ?: return invalidFlagValue("--priority", value, "low|medium|high")
                }
                "--due", "-d" -> {
                    val value = args.getOrNull(++i) ?: return flagValueMissing("--due")
                    due = parseDate(value) ?: return invalidFlagValue("--due", value, "YYYY-MM-DD")
                }
                else -> titleParts.add(a)
            }
            i++
        }
        val title = titleParts.joinToString(" ").trim()
        if (title.isBlank()) return errorMsg("Title must not be blank")
        val t = service.add(title, priority, due)
        println("Added: ${formatOneLine(t)}")
        return 0
    }

    private fun cmdList(args: List<String>): Int {
        var filter: TaskService.Filter = TaskService.Filter.Pending
        var sort: TaskService.Sort = TaskService.Sort.ByCreated
        var i = 0
        while (i < args.size) {
            when (val a = args[i]) {
                "--all", "-a" -> filter = TaskService.Filter.All
                "--pending", "-p" -> filter = TaskService.Filter.Pending
                "--done", "-d" -> filter = TaskService.Filter.Done
                "--sort", "-s" -> {
                    val value = args.getOrNull(++i) ?: return flagValueMissing("--sort")
                    sort = when (value.lowercase()) {
                        "created" -> TaskService.Sort.ByCreated
                        "due" -> TaskService.Sort.ByDue
                        "priority", "pri" -> TaskService.Sort.ByPriority
                        else -> return invalidFlagValue("--sort", value, "created|due|priority")
                    }
                }
                else -> return errorMsg("Unknown option for list: $a")
            }
            i++
        }
        val tasks = service.list(filter, sort)
        printTasks(tasks)
        return 0
    }

    private fun cmdDone(args: List<String>): Int {
        val id = args.firstOrNull()
            ?: return errorMsg("Usage: done <task-id-prefix>")
        val result = service.markDone(id)
        if (result == null) println("Task not found for prefix: $id") else println("Marked done: ${formatOneLine(result)}")
        return if (result == null) 1 else 0
    }

    private fun cmdRemove(args: List<String>): Int {
        val id = args.firstOrNull()
            ?: return errorMsg("Usage: remove <task-id-prefix>")
        val result = service.remove(id)
        if (result == null) println("Task not found for prefix: $id") else println("Removed: ${formatOneLine(result)}")
        return if (result == null) 1 else 0
    }

    private fun cmdStats(): Int {
        val s = service.stats()
        println("Stats: total=${s.total}, pending=${s.pending}, done=${s.done}, overdue=${s.overdue}")
        return 0
    }

    private fun printTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("No tasks.")
            return
        }
        val rows = tasks.map { t ->
            listOf(
                t.prettyId(),
                if (t.completed) "[x]" else if (t.isOverdue) "[!]" else "[ ]",
                t.title,
                t.priority.name.lowercase(),
                t.due?.toString() ?: "-"
            )
        }
        val headers = listOf("ID", "ST", "TITLE", "PRI", "DUE")
        val table = listOf(headers) + rows
        val widths = (headers.indices).map { idx -> table.maxOf { it[idx].length } }
        table.forEachIndexed { i, row ->
            val line = row.mapIndexed { idx, cell -> cell.padEnd(widths[idx]) }.joinToString("  ")
            if (i == 0) {
                println(line)
                println(widths.joinToString("  ") { "".padEnd(it, '-') })
            } else println(line)
        }
    }

    private fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value)
    } catch (_: Exception) { null }

    private fun formatOneLine(t: Task): String = "${t.prettyId()} ${if (t.completed) "[x]" else if (t.isOverdue) "[!]" else "[ ]"} ${t.title} (pri=${t.priority.name.lowercase()} due=${t.due ?: "-"})"

    private fun printHelp() {
        println(
            """
            todo - simple CLI task manager
            
            Usage:
              todo help
              todo add <title> [--priority <low|medium|high>] [--due <YYYY-MM-DD>]
              todo list [--all|--pending|--done] [--sort <created|due|priority>]
              todo done <task-id-prefix>
              todo remove <task-id-prefix>
              todo stats
            
            Examples:
              todo add "Buy milk" --priority high --due 2025-10-05
              todo list --all --sort due
              todo done 1a2b3c4d
              todo remove 1a2b3c4d
            """.trimIndent()
        )
    }

    private fun flagValueMissing(flag: String): Int {
        println("Missing value for $flag")
        return 2
    }

    private fun invalidFlagValue(flag: String, value: String, expected: String): Int {
        println("Invalid value for $flag: '$value' (expected $expected)")
        return 2
    }

    private fun errorMsg(message: String): Int {
        println(message)
        return 2
    }

    companion object {
        fun default(): Cli {
            val home = System.getProperty("user.home")
            val repoPath = Path.of(home, ".todo", "tasks.json")
            val repo = FileTaskRepository(repoPath)
            val service = TaskService(repo)
            return Cli(service)
        }
    }
}
