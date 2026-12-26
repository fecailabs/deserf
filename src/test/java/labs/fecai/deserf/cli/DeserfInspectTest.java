package labs.fecai.deserf.cli;

import labs.fecai.deserf.core.ProbeCountingFactory;
import labs.fecai.deserf.core.Serde;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeserfInspectTest {

    private static final String SPEC = "http://callback.attacker.example/probe";

    @TempDir
    Path tempDir;

    @BeforeAll
    static void installSilentFactory() {
        ProbeCountingFactory.installOnce();
    }

    @Test
    void verifyWalksForgedUrlDnsPayload() {
        Path payload = forgeTo("urldns.bin");
        CliRunner.CliResult result = CliRunner.run("verify", "-f", payload.toString());
        assertEquals(0, result.exit(), result.stdout());
        assertTrue(result.stdout().contains("java.util.HashMap"));
        assertTrue(result.stdout().contains("java.net.URL"));
        assertTrue(result.stdout().contains(SPEC));
        assertTrue(result.stdout().contains("unexpected: none"));
        assertTrue(result.stdout().contains("verdict: clean"));
    }

    @Test
    void verifyWalksCraftedNestedMapStream() throws Exception {
        Path crafted = tempDir.resolve("nested.bin");
        Serde.toFile(craftedGraph(), crafted);

        CliRunner.CliResult result = CliRunner.run("verify", "-f", crafted.toString());
        assertEquals(0, result.exit(), result.stdout());
        assertTrue(result.stdout().contains("classes (4):"));
        assertTrue(result.stdout().contains("java.util.LinkedHashMap"));
        assertTrue(result.stdout().contains("java.lang.Integer"));
        assertTrue(result.stdout().contains("java.util.ArrayList"));
        assertTrue(result.stdout().contains("size=3"));
    }

    @Test
    void verifyJsonDecodesWithExpectedClassList() throws Exception {
        Path crafted = tempDir.resolve("nested.json.bin");
        Serde.toFile(craftedGraph(), crafted);

        CliRunner.CliResult result = CliRunner.run("verify", "-f", crafted.toString(), "--json");
        assertEquals(0, result.exit(), result.stdout());
        Map<String, Object> document = document(result.stdout());
        assertEquals(crafted.toString(), document.get("file"));
        assertEquals(
                List.of(
                        "java.util.LinkedHashMap",
                        "java.lang.String",
                        "java.lang.Integer",
                        "java.util.ArrayList"),
                document.get("classes"));
        assertEquals(List.of(), document.get("unexpected"));
        Map<String, Object> graph = object(document.get("graph"));
        assertEquals("java.util.LinkedHashMap", graph.get("type"));
        assertEquals("size=3", graph.get("value"));
        assertEquals(6, list(graph.get("children")).size());
    }

    @Test
    void verifyJsonOfUrlDnsPayloadContainsUrlFields() {
        Path payload = forgeTo("urldns.json.bin");
        CliRunner.CliResult result = CliRunner.run("verify", "-f", payload.toString(), "--json");
        assertEquals(0, result.exit(), result.stdout());
        Map<String, Object> document = document(result.stdout());
        assertTrue(document.get("classes").toString().contains("java.net.URL"));
        Map<String, Object> graph = object(document.get("graph"));
        List<Object> children = list(graph.get("children"));
        Map<String, Object> urlNode = object(children.get(0));
        assertEquals("key", urlNode.get("label"));
        assertEquals("java.net.URL", urlNode.get("type"));
        assertEquals(SPEC, urlNode.get("value"));
        Map<String, Object> valueNode = object(children.get(1));
        assertEquals("deserf", valueNode.get("value"));
    }

    @Test
    void verifyFlagsUnexpectedClassesInText() throws Exception {
        Path flagged = tempDir.resolve("flagged.bin");
        Serde.toFile(beaconGraph(), flagged);

        CliRunner.CliResult result = CliRunner.run("verify", "-f", flagged.toString());
        assertEquals(1, result.exit());
        assertTrue(result.stdout().contains("FLAGGED"));
        assertTrue(result.stdout().contains("labs.fecai.deserf.cli.DeserfInspectTest$ProbeBeacon"));
        assertTrue(result.stdout().contains("verdict: unexpected classes present"));
    }

    @Test
    void verifyJsonReportsUnexpectedClasses() throws Exception {
        Path flagged = tempDir.resolve("flagged.json.bin");
        Serde.toFile(beaconGraph(), flagged);

        CliRunner.CliResult result = CliRunner.run("verify", "-f", flagged.toString(), "--json");
        assertEquals(1, result.exit());
        Map<String, Object> document = document(result.stdout());
        assertEquals(
                List.of("labs.fecai.deserf.cli.DeserfInspectTest$ProbeBeacon"),
                document.get("unexpected"));
    }

    @Test
    void verifyReportsUnknownClassWithoutReadingIt() throws Exception {
        Path renamed = tempDir.resolve("ghost.bin");
        byte[] bytes = Serde.toBytes(beaconGraph());
        byte[] patched = new String(bytes, StandardCharsets.ISO_8859_1)
                .replace("ProbeBeacon", "GhostObject")
                .getBytes(StandardCharsets.ISO_8859_1);
        Files.write(renamed, patched);

        CliRunner.CliResult result = CliRunner.run("verify", "-f", renamed.toString());
        assertEquals(1, result.exit());
        assertTrue(result.stderr().contains("unknown class in stream"));
        assertTrue(result.stderr().contains("GhostObject"));
    }

    @Test
    void verifyFailsOnGarbageStream() throws Exception {
        Path garbage = tempDir.resolve("garbage.bin");
        Files.write(garbage, "definitely not a java stream".getBytes(StandardCharsets.UTF_8));
        CliRunner.CliResult result = CliRunner.run("verify", "-f", garbage.toString());
        assertEquals(1, result.exit());
        assertTrue(result.stderr().contains("unreadable stream"));
    }

    @Test
    void verifyFailsOnMissingFile() {
        CliRunner.CliResult result = CliRunner.run("verify", "-f", tempDir.resolve("absent.bin").toString());
        assertEquals(1, result.exit());
        assertTrue(result.stderr().contains("cannot read"));
    }

    @Test
    void verifyRequiresFileFlag() {
        CliRunner.CliResult result = CliRunner.run("verify");
        assertEquals(2, result.exit());
        assertTrue(result.stderr().contains("-f FILE"));
    }

    @Test
    void magicPassesOnForgedPayload() {
        Path payload = forgeTo("magic.bin");
        CliRunner.CliResult result = CliRunner.run("magic", "-f", payload.toString());
        assertEquals(0, result.exit(), result.stdout());
        assertTrue(result.stdout().contains("header: ac ed 00 05"));
        assertTrue(result.stdout().contains("stream version: 5"));
        assertTrue(result.stdout().contains("result: ok"));
    }

    @Test
    void magicFailsOnCorruptedFirstByte() throws Exception {
        Path payload = forgeTo("corrupt.bin");
        byte[] bytes = Files.readAllBytes(payload);
        bytes[0] = 0x00;
        Files.write(payload, bytes);

        CliRunner.CliResult result = CliRunner.run("magic", "-f", payload.toString());
        assertEquals(1, result.exit());
        assertTrue(result.stdout().contains("header: 00 ed 00 05"));
        assertTrue(result.stdout().contains("result: invalid header"));
    }

    @Test
    void magicFailsOnTruncatedHeader() throws Exception {
        Path truncated = tempDir.resolve("truncated.bin");
        Files.write(truncated, new byte[] {(byte) 0xac, (byte) 0xed});
        CliRunner.CliResult result = CliRunner.run("magic", "-f", truncated.toString());
        assertEquals(1, result.exit());
        assertTrue(result.stdout().contains("header: ac ed"));
        assertTrue(result.stdout().contains("result: invalid header"));
        assertTrue(result.stderr().contains("invalid stream header"));
    }

    @Test
    void magicJsonDecodesHeaderVerdict() {
        Path payload = forgeTo("magic.json.bin");
        CliRunner.CliResult result = CliRunner.run("magic", "-f", payload.toString(), "--json");
        assertEquals(0, result.exit(), result.stdout());
        Map<String, Object> document = document(result.stdout());
        Map<String, Object> header = object(document.get("header"));
        assertEquals(Boolean.TRUE, header.get("valid"));
        assertEquals("ac ed 00 05", header.get("actual"));
        assertEquals(5L, header.get("version"));
    }

    @Test
    void magicQuietPrintsNothingOnSuccess() {
        Path payload = forgeTo("magicquiet.bin");
        CliRunner.CliResult result = CliRunner.run("magic", "-f", payload.toString(), "-q");
        assertEquals(0, result.exit());
        assertEquals("", result.stdout());
    }

    private Path forgeTo(String name) {
        Path payload = tempDir.resolve(name);
        CliRunner.CliResult result = CliRunner.run(
                "forge", "--gadget", "urldns", "--url", SPEC, "-o", payload.toString());
        assertEquals(0, result.exit(), result.stderr());
        return payload;
    }

    private static Map<String, Object> craftedGraph() {
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("name", "alpha");
        inner.put("port", 8080);
        List<Integer> numbers = new ArrayList<>(List.of(1, 2));
        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("meta", inner);
        outer.put("numbers", numbers);
        outer.put("label", "tag");
        return outer;
    }

    private static Map<String, Object> beaconGraph() {
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("beacon", new ProbeBeacon());
        return graph;
    }

    private static Map<String, Object> document(String json) {
        return object(MiniJson.parse(json));
    }

    private static Map<String, Object> object(Object value) {
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) value;
        return map;
    }

    private static List<Object> list(Object value) {
        @SuppressWarnings("unchecked")
        List<Object> elements = (List<Object>) value;
        return elements;
    }

    private static final class ProbeBeacon implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String marker = "beacon";
    }
}
