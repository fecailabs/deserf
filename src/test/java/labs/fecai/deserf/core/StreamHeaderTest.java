package labs.fecai.deserf.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreamHeaderTest {

    @Test
    void serializedStreamCarriesMagicAndVersion() throws Exception {
        byte[] bytes = Serde.toBytes("probe");
        HeaderCheck check = StreamHeader.inspect(bytes);
        assertTrue(check.valid());
        assertEquals("ac ed 00 05", check.actual());
        assertEquals(StreamHeader.STREAM_VERSION, check.version());
    }

    @Test
    void corruptedFirstByteFailsCheck() throws Exception {
        byte[] bytes = Serde.toBytes("probe");
        bytes[0] = 0x00;
        HeaderCheck check = StreamHeader.inspect(bytes);
        assertFalse(check.valid());
        assertEquals("00 ed 00 05", check.actual());
        assertEquals(-1, check.version());
    }

    @Test
    void truncatedHeaderFailsCheck() {
        HeaderCheck check = StreamHeader.inspect(new byte[] {(byte) 0xac, (byte) 0xed});
        assertFalse(check.valid());
        assertEquals(-1, check.version());
    }

    @Test
    void emptyInputFailsCheck() {
        assertFalse(StreamHeader.matches(new byte[0]));
    }

    @Test
    void magicTextMatchesSpecificationHeader() {
        assertEquals("ac ed 00 05", StreamHeader.magicText());
    }
}
