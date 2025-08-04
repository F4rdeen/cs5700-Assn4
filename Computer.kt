package emulator

import emulator.exceptions.EmulatorException
import emulator.exceptions.HaltException
import java.io.File
import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicBoolean

class Computer {
    val memory = Memory()
    val registers = Registers()
    val screenBuffer = ByteArray(64) { 0 } // Separate 64-byte screen buffer
    val cpu = CPU(this)
    val timer = Timer(registers)

    private var cpuExecutor = Executors.newSingleThreadScheduledExecutor()
    private var timerExecutor = Executors.newSingleThreadScheduledExecutor()
    private var cpuFuture: ScheduledFuture<*>? = null
    private var timerFuture: ScheduledFuture<*>? = null
    private val _running = AtomicBoolean(false)
    val running: Boolean get() = _running.get()

    fun loadProgram(path: String) {
        reset()
        val bytes = try {
            val resourceStream = javaClass.getResourceAsStream(path)
            resourceStream?.readBytes() ?: File(path).readBytes()
        } catch (e: Exception) {
            throw EmulatorException("Error loading ROM: ${e.message}")
        }

        if (bytes.size > 4096) throw EmulatorException("ROM too large")
        bytes.copyInto(memory.ROM, 0, 0, bytes.size.coerceAtMost(4096))
    }

    private fun reset() {
        registers.reset()
        memory.reset()
        screenBuffer.fill(0)
    }

    fun start() {
        _running.set(true)
        startTimer()
        startCPU()
    }

    private fun startTimer() {
        timerFuture = timerExecutor.scheduleAtFixedRate(
            { timer.update() },
            0,
            16, // 60Hz ≈ 16ms, decrement timer 60 times per second
            TimeUnit.MILLISECONDS
        )
    }

    private fun startCPU() {
        cpuFuture = cpuExecutor.scheduleAtFixedRate(
            { executeCycle() },
            0,
            2, // 500Hz = 2ms per instruction
            TimeUnit.MILLISECONDS
        )
    }

    fun stop() {
        _running.set(false)
        cpuFuture?.cancel(true)
        timerFuture?.cancel(true)
        cpuExecutor.shutdownNow()
        timerExecutor.shutdownNow()
    }

    private fun executeCycle() {
        if (!_running.get()) return

        try {
            cpu.executeInstruction()
        } catch (ex: HaltException) {
            stop()
        } catch (ex: Exception) {
            stop()
            throw EmulatorException("Execution error at PC=${registers.P.toString(16)}: ${ex.message}")
        }
    }

    // Direct screen buffer write for DRAW instruction
    fun writeToScreen(row: Int, col: Int, value: Int) {
        val address = row * 8 + col
        if (address in 0 until 64) {
            screenBuffer[address] = value.toByte()
        }
    }
}