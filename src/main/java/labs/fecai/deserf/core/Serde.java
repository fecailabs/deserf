package labs.fecai.deserf.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Serde {

    private Serde() {
    }

    public static byte[] toBytes(Object graph) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream stream = new ObjectOutputStream(buffer)) {
            stream.writeObject(graph);
        }
        return buffer.toByteArray();
    }

    public static Object fromBytes(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream stream = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return stream.readObject();
        }
    }

    public static void toFile(Object graph, Path target) throws IOException {
        Files.write(target, toBytes(graph));
    }

    public static Object fromFile(Path source) throws IOException, ClassNotFoundException {
        return fromBytes(Files.readAllBytes(source));
    }
}
