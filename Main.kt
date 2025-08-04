package emulator

import emulator.ui.ConsoleUI

fun main() {
    val computer = Computer()
    val ui = ConsoleUI(computer)

    print("Enter ROM file path: ")
    val path = readLine()?.trim() ?: ""

    if (path.isBlank()) {
        println("No path provided. Exiting.")
        return
    }

    try {
        computer.loadProgram(path)
        computer.start()
        ui.run()
    } catch (ex: Exception) {
        println("Emulation error: ${ex.message}")
    } finally {
        computer.stop()
    }
}
