package labs.fecai.deserf.core;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HexDumpTest {

    @Test
    void rendersKnownBytesAsHexPairs() {
        byte[] bytes = {(byte) 0xac, (byte) 0xed, 0x00, 0x05};
        assertEquals("ac ed 00 05", HexDump.toHex(bytes));
    }

    @Test
    void emptyInputRendersEmptyHex() {
        assertEquals("", HexDump.toHex(new byte[0]));
    }

    @Test
    void dumpContainsOffsetAndAsciiColumns() {
        byte[] bytes = "beginning of a java stream".getBytes(StandardCharsets.UTF_8);
        String dump = HexDump.dump(bytes);
        assertTrue(dump.startsWith("00000000"));
        assertTrue(dump.contains("62 65 67"));
        assertTrue(dump.contains("beginning"));
    }

    @Test
    void dumpWrapsEverySixteenBytes() {
        byte[] bytes = new byte[33];
        String[] lines = HexDump.dump(bytes).split("\n");
        assertEquals(3, lines.length);
        assertTrue(lines[1].startsWith("00000010"));
        assertTrue(lines[2].startsWith("00000020  00"));
    }

    @Test
    void dumpMarksUnprintableBytesAsDots() {
        String dump = HexDump.dump(new byte[] {0x00, 0x41});
        assertTrue(dump.contains(".A\n"));
    }
}
