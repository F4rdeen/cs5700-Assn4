package emulator

import emulator.exceptions.HaltException
import emulator.exceptions.InvalidOpcodeException
import emulator.instructions.Instruction
import emulator.instructions.InstructionFactory

class CPU(private val computer: Computer) {
    private val factory = InstructionFactory()

    fun executeInstruction() {
        val pc = computer.registers.P
        val byte1 = computer.memory.read(pc, true)
        val byte2 = computer.memory.read(pc + 1, true)

        // Halt condition (0x0000)
        if (byte1 == 0 && byte2 == 0) throw HaltException()

        val opcode = (byte1 shr 4) and 0xF

        val instruction = factory.create(byte1, byte2)
        instruction.execute(computer, byte1, byte2)

        if (instruction.incrementPC) {
            computer.registers.incrementPC()
        }
    }
}