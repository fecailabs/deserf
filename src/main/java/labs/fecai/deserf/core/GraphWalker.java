package labs.fecai.deserf.core;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GraphWalker {

    public static final int MAX_DEPTH = 16;
    public static final int MAX_NODES = 512;

    private final Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<String> types = new LinkedHashSet<>();
    private final Set<String> unexpected = new LinkedHashSet<>();
    private int nodes;

    public GraphNode walk(Object root) {
        return visit(root, "root", 0);
    }

    public List<String> types() {
        return List.copyOf(types);
    }

    public List<String> unexpectedClasses() {
        return List.copyOf(unexpected);
    }

    public int visitedNodes() {
        return nodes;
    }

    private GraphNode visit(Object value, String label, int depth) {
        if (value == null) {
            return new GraphNode("null", "value", label, "null", false, false, null, List.of());
        }
        Class<?> type = value.getClass();
        String typeName = type.getName();
        if (nodes >= MAX_NODES || depth > MAX_DEPTH) {
            boolean flagged = !ClassFlags.expected(typeName);
            note(typeName, flagged);
            return new GraphNode(typeName, "object", label, "limit reached", flagged, false, null, List.of());
        }
        nodes++;
        boolean flagged = !ClassFlags.expected(typeName);
        note(typeName, flagged);
        String leaf = renderLeaf(value);
        if (leaf != null) {
            return new GraphNode(typeName, "value", label, leaf, flagged, false, safeHash(value), List.of());
        }
        if (seen.contains(value)) {
            return new GraphNode(typeName, "object", label, "shared reference", flagged, true, identityHash(value), List.of());
        }
        seen.add(value);
        if (value instanceof Map<?, ?> map) {
            List<GraphNode> children = new ArrayList<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                children.add(visit(entry.getKey(), "key", depth + 1));
                children.add(visit(entry.getValue(), "value", depth + 1));
            }
            return new GraphNode(typeName, "map", label, "size=" + map.size(), flagged, false, identityHash(value), children);
        }
        if (value instanceof Collection<?> collection) {
            List<GraphNode> children = new ArrayList<>();
            for (Object element : collection) {
                children.add(visit(element, "element", depth + 1));
            }
            return new GraphNode(typeName, "collection", label, "size=" + collection.size(), flagged, false, identityHash(value), children);
        }
        if (type.isArray()) {
            int length = Array.getLength(value);
            List<GraphNode> children = new ArrayList<>();
            for (int i = 0; i < length; i++) {
                children.add(visit(Array.get(value, i), "[" + i + "]", depth + 1));
            }
            return new GraphNode(typeName, "array", label, "length=" + length, flagged, false, identityHash(value), children);
        }
        return new GraphNode(typeName, "object", label, null, flagged, false, identityHash(value), fields(value, depth));
    }

    private void note(String typeName, boolean flagged) {
        types.add(typeName);
        if (flagged) {
            unexpected.add(typeName);
        }
    }

    private String renderLeaf(Object value) {
        if (value instanceof String text) {
            return text;
        }
        if (value instanceof Number || value instanceof Boolean || value instanceof Character) {
            return value.toString();
        }
        if (value instanceof Enum<?> constant) {
            return constant.name();
        }
        if (value instanceof URL url) {
            return url.toExternalForm();
        }
        return null;
    }

    private List<GraphNode> fields(Object value, int depth) {
        List<GraphNode> children = new ArrayList<>();
        for (Class<?> current = value.getClass(); current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                children.add(readField(value, field, depth));
            }
        }
        return children;
    }

    private GraphNode readField(Object value, Field field, int depth) {
        String fieldType = ClassFlags.bareName(field.getType().getName());
        try {
            field.setAccessible(true);
            return visit(field.get(value), field.getName(), depth + 1);
        } catch (ReflectiveOperationException | SecurityException inaccessible) {
            return new GraphNode(fieldType, "object", field.getName(), "inaccessible", false, false, null, List.of());
        }
    }

    private Long safeHash(Object value) {
        try {
            return (long) value.hashCode();
        } catch (RuntimeException broken) {
            return identityHash(value);
        }
    }

    private Long identityHash(Object value) {
        return (long) System.identityHashCode(value);
    }
}
