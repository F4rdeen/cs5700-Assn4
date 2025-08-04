package emulator.exceptions

open class EmulatorException(message: String) : RuntimeException(message)

class HaltException : EmulatorException("Program halted normally")

class InvalidMemoryAccessException(message: String) : EmulatorException(message)

class InvalidOpcodeException(opcode: Int) :
    EmulatorException("Invalid opcode: ${opcode.toString(16).uppercase()}")

class InvalidInputException(input: String) :
    EmulatorException("Invalid input: '$input'. Only hex digits 0-F allowed")

class InvalidValueException(value: Int, max: Int) :
    EmulatorException("Value ${value.toString(16)} exceeds maximum $max")

class InvalidAddressException(address: Int) :
    EmulatorException("Unaligned address: ${address.toString(16)} (must be even)")