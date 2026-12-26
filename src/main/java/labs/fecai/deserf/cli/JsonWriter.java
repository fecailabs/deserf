package labs.fecai.deserf.cli;

import java.util.ArrayDeque;
import java.util.Deque;

public final class JsonWriter {

    private static final class Frame {
        final boolean array;
        boolean empty = true;

        Frame(boolean array) {
            this.array = array;
        }
    }

    private final StringBuilder text = new StringBuilder();
    private final Deque<Frame> frames = new ArrayDeque<>();

    public JsonWriter startObject() {
        return open('{');
    }

    public JsonWriter startArray() {
        return open('[');
    }

    public JsonWriter endObject() {
        return close('}');
    }

    public JsonWriter endArray() {
        return close(']');
    }

    public JsonWriter name(String key) {
        comma();
        quote(key);
        text.append(':');
        frames.peek().empty = true;
        return this;
    }

    public JsonWriter str(String value) {
        comma();
        quote(value);
        return this;
    }

    public JsonWriter num(long value) {
        comma();
        text.append(value);
        return this;
    }

    public JsonWriter bool(boolean value) {
        comma();
        text.append(value ? "true" : "false");
        return this;
    }

    public JsonWriter nullValue() {
        comma();
        text.append("null");
        return this;
    }

    public String json() {
        if (!frames.isEmpty()) {
            throw new IllegalStateException("unbalanced json structure");
        }
        return text.toString();
    }

    private JsonWriter open(char bracket) {
        comma();
        frames.push(new Frame(bracket == '['));
        text.append(bracket);
        return this;
    }

    private JsonWriter close(char bracket) {
        if (frames.isEmpty()) {
            throw new IllegalStateException("unbalanced json structure");
        }
        frames.pop();
        text.append(bracket);
        return this;
    }

    private void comma() {
        if (frames.isEmpty()) {
            return;
        }
        Frame frame = frames.peek();
        if (!frame.empty) {
            text.append(',');
        }
        frame.empty = false;
    }

    private void quote(String value) {
        text.append('"');
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            switch (current) {
                case '"' -> text.append("\\\"");
                case '\\' -> text.append("\\\\");
                case '\n' -> text.append("\\n");
                case '\r' -> text.append("\\r");
                case '\t' -> text.append("\\t");
                case '\b' -> text.append("\\b");
                case '\f' -> text.append("\\f");
                default -> {
                    if (current < 0x20) {
                        text.append(String.format("\\u%04x", (int) current));
                    } else {
                        text.append(current);
                    }
                }
            }
        }
        text.append('"');
    }
}
