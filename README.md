# Kotlin CLI Todo App (Sample Project)

A simple, but non-trivial Kotlin command-line app demonstrating:
- Clean project structure with packages (model, storage, service, cli)
- JSON persistence using kotlinx.serialization
- Basic business logic and CLI argument parsing
- Unit tests with kotlin.test (runs on JUnit Platform)

This sample is intentionally small and easy to read, yet showcases practical patterns for building console tools in Kotlin.

## Requirements
- JDK 23 (configured via Gradle toolchain)
- Gradle Wrapper included; no need to install Gradle separately

## Build
```
./gradlew build
```

## Run
The main entry point is `org.example.Main`. The CLI stores tasks in `~/.todo/tasks.json` by default.

Examples:
```
# Show help
./gradlew run --args="help"

# Add tasks
./gradlew run --args="add \"Buy milk\" --priority high --due 2025-10-05"
./gradlew run --args="add \"Write report\" --priority medium"

# List tasks (pending by default)
./gradlew run --args="list"
./gradlew run --args="list --all --sort due"

# Mark a task done (use the 8-char ID prefix shown in list)
./gradlew run --args="done 1a2b3c4d"

# Remove a task
./gradlew run --args="remove 1a2b3c4d"

# See stats
./gradlew run --args="stats"
```

Output example for `list --all --sort due`:
```
ID       ST  TITLE         PRI    DUE
-------- --  ------------  ------ ----------
1a2b3c4d [ ] Buy milk     high   2025-10-05
9f8e7d6c [x] Write report medium -
```
Legend: `[ ]` pending, `[x]` done, `[!]` overdue.

## Project Structure
```
src/
  main/kotlin/
    Main.kt                         # Entry point
    org/example/todo/
      model/
        Priority.kt
        Serializers.kt
        Task.kt
      storage/
        TaskRepository.kt
        FileTaskRepository.kt       # JSON persistence
      service/
        TaskService.kt              # Business logic
      cli/
        Cli.kt                      # Argument parsing and rendering
  test/kotlin/
    org/example/todo/
      TaskServiceTest.kt            # End-to-end service + repo test
```

## Design Notes
- Persistence is a single JSON file at `~/.todo/tasks.json`.
- IDs are UUIDs; the UI shows the first 8 chars for convenience.
- Sorting options: created, due, priority.
- Filters: pending (default), all, done.
- Date format is ISO (YYYY-MM-DD).

## Extending the Sample
- Add categories or tags to `Task`.
- Add edit command to change title/priority/due.
- Add import/export to CSV.
- Replace file storage with a database or HTTP API.

## License
This sample is provided as-is for demonstration purposes.