package labs.fecai.deserf.core;

import java.util.List;

public record GraphNode(
        String typeName,
        String kind,
        String label,
        String value,
        boolean flagged,
        boolean shared,
        Long hash,
        List<GraphNode> children) {
}
