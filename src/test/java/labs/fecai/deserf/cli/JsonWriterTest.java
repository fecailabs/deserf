package labs.fecai.deserf.cli;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonWriterTest {

    @Test
    void writesNestedObjectAndArray() {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("name").str("probe");
        json.name("count").num(3);
        json.name("clean").bool(true);
        json.name("missing").nullValue();
        json.name("items").startArray();
        json.str("a");
        json.num(1);
        json.endArray();
        json.name("nested").startObject();
        json.name("deep").bool(false);
        json.endObject();
        json.endObject();
        assertEquals("{\"name\":\"probe\",\"count\":3,\"clean\":true,\"missing\":null,\"items\":[\"a\",1],\"nested\":{\"deep\":false}}", json.json());
    }

    @Test
    void escapesStrings() {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("quote\"back\\slash\nnewline").str("tab\there");
        json.endObject();
        assertEquals("{\"quote\\\"back\\\\slash\\nnewline\":\"tab\\there\"}", json.json());
    }

    @Test
    void encodesControlCharacters() {
        JsonWriter json = new JsonWriter();
        json.startArray();
        json.str("unit\u0001separator");
        json.endArray();
        assertEquals("[\"unit\\u0001separator\"]", json.json());
    }

    @Test
    void writesEmptyContainers() {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("list").startArray().endArray();
        json.name("map").startObject().endObject();
        json.endObject();
        assertEquals("{\"list\":[],\"map\":{}}", json.json());
    }

    @Test
    void jsonDecodesWithParser() {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("types").startArray();
        json.str("java.util.HashMap");
        json.str("java.net.URL");
        json.endArray();
        json.name("size").num(96);
        json.name("valid").bool(true);
        json.endObject();

        Object decoded = MiniJson.parse(json.json());
        @SuppressWarnings("unchecked")
        Map<String, Object> document = (Map<String, Object>) decoded;
        assertEquals(List.of("java.util.HashMap", "java.net.URL"), document.get("types"));
        assertEquals(96L, document.get("size"));
        assertEquals(Boolean.TRUE, document.get("valid"));
    }

    @Test
    void rejectsUnbalancedStructure() {
        JsonWriter json = new JsonWriter();
        json.startObject();
        json.name("x").str("y");
        assertThrows(IllegalStateException.class, json::json);
        json.endObject();
        assertEquals("{\"x\":\"y\"}", json.json());
    }

    @Test
    void parsesNullAndNestedArrays() {
        Object decoded = MiniJson.parse("{\"a\":[null,[1,2]],\"b\":false}");
        @SuppressWarnings("unchecked")
        Map<String, Object> document = (Map<String, Object>) decoded;
        List<Object> expectedA = new ArrayList<>();
        expectedA.add(null);
        expectedA.add(List.of(1L, 2L));
        assertEquals(expectedA, document.get("a"));
        assertEquals(Boolean.FALSE, document.get("b"));
        assertNull(((Map<?, ?>) decoded).get("missing"));
    }

    @Test
    void handlesEmptyTopLevelContainers() {
        assertEquals("[]", MiniJson.parse("[]").toString());
        assertTrue(((Map<?, ?>) MiniJson.parse("{}")).isEmpty());
    }
}
