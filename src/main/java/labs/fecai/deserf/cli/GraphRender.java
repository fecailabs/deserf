package labs.fecai.deserf.cli;

import labs.fecai.deserf.core.GraphNode;

public final class GraphRender {

    private GraphRender() {
    }

    public static String textLines(GraphNode node) {
        StringBuilder text = new StringBuilder();
        render(node, 0, text);
        return text.toString();
    }

    public static void jsonNode(JsonWriter json, GraphNode node) {
        json.startObject();
        json.name("type").str(node.typeName());
        json.name("kind").str(node.kind());
        if (node.label() == null) {
            json.name("label").nullValue();
        } else {
            json.name("label").str(node.label());
        }
        if (node.value() == null) {
            json.name("value").nullValue();
        } else {
            json.name("value").str(node.value());
        }
        json.name("flagged").bool(node.flagged());
        json.name("shared").bool(node.shared());
        if (node.hash() == null) {
            json.name("hash").nullValue();
        } else {
            json.name("hash").num(node.hash());
        }
        json.name("children").startArray();
        for (GraphNode child : node.children()) {
            jsonNode(json, child);
        }
        json.endArray();
        json.endObject();
    }

    private static void render(GraphNode node, int depth, StringBuilder text) {
        text.append("  ".repeat(depth));
        text.append("- ");
        if (node.label() != null && !"root".equals(node.label())) {
            text.append(node.label()).append(": ");
        }
        text.append(node.typeName());
        text.append(" (").append(node.kind()).append(')');
        if (node.value() != null) {
            text.append(" value=\"").append(node.value()).append('"');
        }
        if (node.hash() != null) {
            text.append(" hash=").append(node.hash());
        }
        if (node.shared()) {
            text.append(" shared");
        }
        if (node.flagged()) {
            text.append(" FLAGGED");
        }
        text.append('\n');
        for (GraphNode child : node.children()) {
            render(child, depth + 1, text);
        }
    }
}
