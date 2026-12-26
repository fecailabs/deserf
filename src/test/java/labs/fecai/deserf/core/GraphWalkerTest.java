package labs.fecai.deserf.core;

import org.junit.jupiter.api.Test;

import java.io.Serializable;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphWalkerTest {

    @Test
    void walksNestedMapAndReportsClassList() throws Exception {
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("name", "alpha");
        inner.put("count", 7);
        List<Integer> numbers = new ArrayList<>(List.of(1, 2));
        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("inner", inner);
        outer.put("numbers", numbers);
        outer.put("url", new URL(null, "http://probe.example/a", new SilentUrlHandler()));
        outer.put("tag", "greeting");

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(outer);

        assertEquals("java.util.LinkedHashMap", root.typeName());
        assertEquals("map", root.kind());
        assertEquals("size=4", root.value());
        assertEquals(
                List.of(
                        "java.util.LinkedHashMap",
                        "java.lang.String",
                        "java.lang.Integer",
                        "java.util.ArrayList",
                        "java.net.URL"),
                walker.types());
        assertTrue(walker.unexpectedClasses().isEmpty());
    }

    @Test
    void reportsUrlLeafWithHashAndExternalForm() throws Exception {
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("url", new URL(null, "http://probe.example/path", new SilentUrlHandler()));

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(graph);

        GraphNode urlNode = root.children().get(1);
        assertEquals("java.net.URL", urlNode.typeName());
        assertEquals("value", urlNode.kind());
        assertEquals("http://probe.example/path", urlNode.value());
        assertNotNull(urlNode.hash());
    }

    @Test
    void flagsClassesOutsideJdkPackages() throws Exception {
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("beacon", new ProbeObject());

        byte[] bytes = Serde.toBytes(graph);
        Object restored = Serde.fromBytes(bytes);

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(restored);

        assertEquals(List.of("labs.fecai.deserf.core.GraphWalkerTest$ProbeObject"), walker.unexpectedClasses());
        GraphNode beaconNode = root.children().get(1);
        assertTrue(beaconNode.flagged());
        assertFalse(root.children().get(0).flagged());
    }

    @Test
    void exposesReflectedFieldsOfUnknownClasses() throws Exception {
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("beacon", new ProbeObject());

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(graph);
        GraphNode beaconNode = root.children().get(1);

        assertEquals("object", beaconNode.kind());
        assertEquals("marker", beaconNode.children().get(0).label());
        assertEquals("loaded", beaconNode.children().get(0).value());
    }

    @Test
    void survivesSelfReferencingCollection() throws Exception {
        List<Object> loop = new ArrayList<>();
        loop.add("entry");
        loop.add(loop);
        Map<String, Object> graph = new LinkedHashMap<>();
        graph.put("loop", loop);

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(graph);

        GraphNode listNode = root.children().get(1);
        assertEquals("collection", listNode.kind());
        GraphNode sharedChild = listNode.children().get(1);
        assertTrue(sharedChild.shared());
    }

    @Test
    void respectsDepthAndNodeLimits() {
        Object nested = new Object[0];
        for (int i = 0; i < 24; i++) {
            Object[] level = new Object[] {nested};
            nested = level;
        }

        GraphWalker walker = new GraphWalker();
        GraphNode root = walker.walk(nested);

        assertTrue(walker.visitedNodes() <= GraphWalker.MAX_NODES);
        assertTrue(findLimitMarker(root));
    }

    private boolean findLimitMarker(GraphNode node) {
        if ("limit reached".equals(node.value())) {
            return true;
        }
        for (GraphNode child : node.children()) {
            if (findLimitMarker(child)) {
                return true;
            }
        }
        return false;
    }

    private static final class ProbeObject implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String marker = "loaded";
    }
}
