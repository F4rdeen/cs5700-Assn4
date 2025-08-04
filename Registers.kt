package emulator

import java.util.concurrent.atomic.AtomicInteger

class Registers {
    val general = IntArray(8) // r0-r7
    var P: Int = 0   // Program Counter (16-bit)
    var A: Int = 0   // Address register (16-bit)
    val T = AtomicInteger(0) // Timer (8-bit)
    var M: Int = 0   // Memory flag (0=RAM, 1=ROM) - CHANGED FROM N TO M

    fun reset() {
        general.fill(0)
        P = 0
        A = 0
        T.set(0)
        M = 0
    }

    fun incrementPC() {
        P = (P + 2) and 0xFFFF
        require(P % 2 == 0) { "Program counter misalignment" }
    }
}