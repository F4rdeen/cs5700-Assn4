package emulator

class Timer(private val registers: Registers) {
    fun update() {
        val current = registers.T.get()
        if (current > 0) {
            registers.T.set(current - 1)
        }
    }
}