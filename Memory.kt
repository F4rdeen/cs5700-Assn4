package emulator

import emulator.exceptions.InvalidMemoryAccessException

class Memory {
    val RAM = ByteArray(4096) { 0 }    // 4KB main RAM
    val ROM = ByteArray(4096) { 0 }    // 4KB ROM
    // Screen buffer is separate from main RAM per spec

    fun read(address: Int, fromRom: Boolean): Int {
        val effectiveAddress = address and 0xFFFF
        return when {
            fromRom -> ROM[effectiveAddress and 0xFFF].toInt() and 0xFF
            effectiveAddress in 0 until 4096 -> RAM[effectiveAddress].toInt() and 0xFF
            else -> throw InvalidMemoryAccessException("Invalid read at ${effectiveAddress.toString(16)}")
        }
    }

    fun write(address: Int, value: Int, fromRom: Boolean) {
        val byteValue = (value and 0xFF).toByte()
        val effectiveAddress = address and 0xFFFF

        if (fromRom) {
            throw InvalidMemoryAccessException("ROM write attempt at ${effectiveAddress.toString(16)}")
        }

        if (effectiveAddress in 0 until 4096) {
            RAM[effectiveAddress] = byteValue
        } else {
            throw InvalidMemoryAccessException("Invalid write at ${effectiveAddress.toString(16)}")
        }
    }

    fun reset() {
        RAM.fill(0)
        ROM.fill(0)
    }
}