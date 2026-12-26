package labs.fecai.deserf.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerdeTest {

    @TempDir
    Path tempDir;

    @Test
    void roundTripsSmallObjectGraph() throws Exception {
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("host", "target.example");
        source.put("port", 8080);
        source.put("tls", Boolean.TRUE);
        Object restored = Serde.fromBytes(Serde.toBytes(source));
        assertEquals(source, restored);
    }

    @Test
    void roundTripsThroughFile() throws Exception {
        Path payload = tempDir.resolve("graph.bin");
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("token", "abc");
        Serde.toFile(source, payload);
        Object restored = Serde.fromFile(payload);
        assertEquals(source, restored);
    }

    @Test
    void shortGarbageInputFailsToRead() {
        assertThrows(IOException.class, () -> Serde.fromBytes(new byte[] {0x00, 0x01, 0x02}));
    }

    @Test
    void writtenBytesCarryStreamHeader() throws Exception {
        byte[] bytes = Serde.toBytes("probe");
        assertTrue(StreamHeader.matches(bytes));
    }
}
