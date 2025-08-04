package emulator

import emulator.instructions.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File

class EmulatorTest {
    @Test
    fun testAddInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 5
        computer.registers.general[1] = 7
        AddInstruction().execute(computer, 0, (1 shl 4) or 2)
        assertEquals(12, computer.registers.general[2])
    }

    @Test
    fun testSubInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 10
        computer.registers.general[1] = 3
        SubInstruction().execute(computer, 0, (1 shl 4) or 2)
        assertEquals(7, computer.registers.general[2])
    }

    @Test
    fun testStoreInstruction() {
        val computer = Computer()
        StoreInstruction().execute(computer, 0, 42)
        assertEquals(42, computer.registers.general[0])
    }

    @Test
    fun testReadWriteInstruction() {
        val computer = Computer()
        computer.registers.A = 100
        computer.memory.write(100, 55, false)
        ReadInstruction().execute(computer, 0, 0)
        assertEquals(55, computer.registers.general[0])
        computer.registers.general[1] = 99
        computer.registers.A = 101
        WriteInstruction().execute(computer, 1, 0)
        assertEquals(99, computer.memory.RAM[101])
    }

    @Test
    fun testJumpInstruction() {
        val computer = Computer()
        JumpInstruction().execute(computer, 0x01, 0x00)
        assertEquals(0x100, computer.registers.P)
    }

    @Test
    fun testSkipEqualInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 5
        computer.registers.general[1] = 5
        computer.registers.P = 0
        SkipEqualInstruction().execute(computer, 0, 1 shl 4)
        assertEquals(2, computer.registers.P)
    }

    @Test
    fun testSkipNotEqualInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 5
        computer.registers.general[1] = 6
        computer.registers.P = 0
        SkipNotEqualInstruction().execute(computer, 0, 1 shl 4)
        assertEquals(2, computer.registers.P)
    }

    @Test
    fun testSetAInstruction() {
        val computer = Computer()
        SetAInstruction().execute(computer, 0x01, 0x23)
        assertEquals(0x123, computer.registers.A)
    }

    @Test
    fun testSetTInstruction() {
        val computer = Computer()
        SetTInstruction().execute(computer, 0, 0x42)
        assertEquals(0x42, computer.registers.T.get())
    }

    @Test
    fun testReadTInstruction() {
        val computer = Computer()
        computer.registers.T.set(0x55)
        ReadTInstruction().execute(computer, 0, 0)
        assertEquals(0x55, computer.registers.general[0])
    }

    @Test
    fun testConvertToBase10Instruction() {
        val computer = Computer()
        computer.registers.general[0] = 123
        computer.registers.A = 100
        ConvertToBase10Instruction().execute(computer, 0, 0)
        assertEquals(1, computer.memory.RAM[100].toInt())
        assertEquals(2, computer.memory.RAM[101].toInt())
        assertEquals(3, computer.memory.RAM[102].toInt())
    }

    @Test
    fun testConvertByteToAsciiInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 0xA
        ConvertByteToAsciiInstruction().execute(computer, 0, 1 shl 4)
        assertEquals(65, computer.registers.general[1]) // 'A'
    }

    @Test
    fun testSwitchMemoryInstruction() {
        val computer = Computer()
        computer.registers.M = 0
        SwitchMemoryInstruction().execute(computer, 0, 0)
        assertEquals(1, computer.registers.M)
        SwitchMemoryInstruction().execute(computer, 0, 0)
        assertEquals(0, computer.registers.M)
    }

    @Test
    fun testDrawInstruction() {
        val computer = Computer()
        computer.registers.general[0] = 65 // 'A'
        DrawInstruction().execute(computer, 0, 0)
        assertEquals(65, computer.screenBuffer[0].toInt())
    }

    @Test
    fun testROMs() {
        val roms = listOf(
            "addition.out",
            "subtraction.out",
            "hello.out",
            "hello_from_rom.out",
            "keyboard.out",
            "timer.out"
        )
        for (rom in roms) {
            val computer = Computer()
            val path = "roms/$rom"
            assertDoesNotThrow { computer.loadProgram(path) }
            computer.start()
            // Let the emulator run for a short time
            Thread.sleep(500)
            computer.stop()
            // You can add more assertions here for specific ROMs if you know expected output
        }
    }
}
