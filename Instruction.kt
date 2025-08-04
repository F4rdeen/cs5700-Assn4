package emulator.instructions

import emulator.Computer
import emulator.exceptions.*

interface Instruction {
    val incrementPC: Boolean
    fun execute(computer: Computer, byte1: Int, byte2: Int)
}

abstract class BaseInstruction(override val incrementPC: Boolean = true) : Instruction

// ================== Arithmetic Instructions ==================
class AddInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val rY = (byte2 shr 4) and 0x07
        val rZ = byte2 and 0x07

        val sum = computer.registers.general[rX] + computer.registers.general[rY]
        computer.registers.general[rZ] = sum and 0xFF
    }
}

class SubInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val rY = (byte2 shr 4) and 0x07
        val rZ = byte2 and 0x07

        var diff = computer.registers.general[rX] - computer.registers.general[rY]
        if (diff < 0) diff += 256
        computer.registers.general[rZ] = diff and 0xFF
    }
}

// ================== Memory Instructions ==================
class StoreInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val value = byte2 and 0xFF
        computer.registers.general[rX] = value
        
    }
}

class ReadInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val fromRom = computer.registers.M == 1  // CHANGED N TO M

        try {
            val value = computer.memory.read(computer.registers.A, fromRom)
            computer.registers.general[rX] = value
        } catch (ex: InvalidMemoryAccessException) {
            computer.stop()
            throw ex
        }
    }
}

class WriteInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val fromRom = computer.registers.M == 1  // CHANGED N TO M

        try {
            computer.memory.write(
                computer.registers.A,
                computer.registers.general[rX],
                fromRom
            )
        } catch (ex: InvalidMemoryAccessException) {
            computer.stop()
            throw ex
        }
    }
}

// ================== Control Flow Instructions ==================
class JumpInstruction : BaseInstruction(incrementPC = false) {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val address = ((byte1 and 0x0F) shl 8) or byte2

        if (address % 2 != 0) {
            computer.stop()
            throw InvalidAddressException(address)
        }

        computer.registers.P = address
    }
}

class SkipEqualInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val rY = (byte2 shr 4) and 0x07

        if (computer.registers.general[rX] == computer.registers.general[rY]) {
            computer.registers.P += 2  // Skip next instruction
        }
    }
}

class SkipNotEqualInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val rY = (byte2 shr 4) and 0x07

        if (computer.registers.general[rX] != computer.registers.general[rY]) {
            computer.registers.P += 2  // Skip next instruction
        }
    }
}

// ================== I/O Instructions ==================
class ReadKeyboardInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07

        print("Input (hex 0-F): ")
        val input = readLine()?.trim()?.uppercase() ?: ""

        if (input.isEmpty()) {
            computer.registers.general[rX] = 0
            return
        }

        val validInput = input.take(2).filter { it in "0123456789ABCDEF" }
        if (validInput.isEmpty()) {
            throw InvalidInputException(input)
        }

        computer.registers.general[rX] = validInput.toInt(16)
    }
}

class DrawInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rChar = byte1 and 0x07
        var char = computer.registers.general[rChar]
        // For provided ROMs: draw r0 at (0,0), r1 at (0,1), ...
        val row = 0
        val col = rChar

        // Only allow printable ASCII (32-126), else write space
        if (char < 32 || char > 126) char = 32
        computer.writeToScreen(row, col, char)
    }
}

// ================== System Instructions ==================
class SwitchMemoryInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        computer.registers.M = if (computer.registers.M == 0) 1 else 0  // CHANGED N TO M
    }
}

class SetAInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val address = ((byte1 and 0x0F) shl 8) or byte2
        computer.registers.A = address
    }
}

class SetTInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        computer.registers.T.set(byte2 and 0xFF)
    }
}

class ReadTInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        computer.registers.general[rX] = computer.registers.T.get()
    }
}

class ConvertToBase10Instruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val value = computer.registers.general[rX]
        val hundreds = value / 100
        val tens = (value % 100) / 10
        val ones = value % 10
        val fromRom = computer.registers.M == 1

        computer.memory.write(computer.registers.A, hundreds, fromRom)
        computer.memory.write(computer.registers.A + 1, tens, fromRom)
        computer.memory.write(computer.registers.A + 2, ones, fromRom)
    }
}


class ConvertByteToAsciiInstruction : BaseInstruction() {
    override fun execute(computer: Computer, byte1: Int, byte2: Int) {
        val rX = byte1 and 0x07
        val rY = (byte2 shr 4) and 0x07
        val value = computer.registers.general[rX]

        if (value > 0xF) {
            throw InvalidValueException(value, 0xF)
        }

        // Convert to ASCII: 0-9 -> 48-57, A-F -> 65-70
        val ascii = if (value < 10) value + 48 else value - 10 + 65
        computer.registers.general[rY] = ascii
    }
}