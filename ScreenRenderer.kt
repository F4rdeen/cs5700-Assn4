package emulator.ui

class ScreenRenderer {
    fun render(buffer: ByteArray): String {
        val sb = StringBuilder()
        for (row in 0 until 8) {
            for (col in 0 until 8) {
                val charCode = buffer[row * 8 + col].toInt() and 0xFF
                // Only printable ASCII (32-126), else '0'
                val char = when {
                    charCode == 0 -> '0'
                    charCode in 32..126 -> charCode.toChar()
                    else -> '0'
                }
                sb.append(char)
            }
            sb.appendLine()
        }
        sb.append("----------------------\n")
        return sb.toString()
    }
}