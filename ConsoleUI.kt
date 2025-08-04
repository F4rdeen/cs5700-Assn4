package emulator.ui

import emulator.Computer

class ConsoleUI(private val computer: Computer) {
    private val screenRenderer = ScreenRenderer()

    fun run() {
        var lastPrintedTimer = computer.registers.T.get()
        var lastScreen = ""
        var lastPrintTime = System.currentTimeMillis()
        while (computer.running) {
            val currentTimer = computer.registers.T.get()
            val now = System.currentTimeMillis()
            // Only print when timer value is different from the last printed value AND at least 900ms have passed
            if (currentTimer != lastPrintedTimer && now - lastPrintTime >= 900) {
                val currentScreen = screenRenderer.render(computer.screenBuffer)
                print(currentScreen)
                lastScreen = currentScreen
                lastPrintedTimer = currentTimer
                lastPrintTime = now
            }
            Thread.sleep(5)
        }
        // Final render
        val finalScreen = screenRenderer.render(computer.screenBuffer)
        if (finalScreen != lastScreen) print(finalScreen)
        println("Program finished.")
    }

    private fun renderScreen() {
        // Only print the 8x8 grid and a separator line of dashes
        print(screenRenderer.render(computer.screenBuffer))
    }
}