package labs.fecai.deserf.core;

import java.util.Arrays;

public final class StreamHeader {

    public static final int HEADER_LENGTH = 4;
    public static final int STREAM_VERSION = 5;
    private static final byte[] MAGIC = {(byte) 0xac, (byte) 0xed, 0x00, 0x05};

    private StreamHeader() {
    }

    public static HeaderCheck inspect(byte[] bytes) {
        if (bytes == null || bytes.length < HEADER_LENGTH) {
            String partial = bytes == null ? "" : HexDump.toHex(Arrays.copyOf(bytes, bytes.length));
            return new HeaderCheck(false, partial, -1);
        }
        byte[] head = Arrays.copyOf(bytes, HEADER_LENGTH);
        boolean valid = Arrays.equals(head, MAGIC);
        return new HeaderCheck(valid, HexDump.toHex(head), valid ? STREAM_VERSION : -1);
    }

    public static boolean matches(byte[] bytes) {
        return inspect(bytes).valid();
    }

    public static String magicText() {
        return HexDump.toHex(MAGIC);
    }
}
