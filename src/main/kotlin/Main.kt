package org.example

import org.example.todo.cli.Cli

fun main(args: Array<String>) {
    val exit = Cli.default().run(args)
    if (exit != 0) kotlin.system.exitProcess(exit)
}