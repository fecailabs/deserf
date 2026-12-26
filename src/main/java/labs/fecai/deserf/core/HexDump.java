package labs.fecai.deserf.core;

public final class HexDump {

    private static final int BYTES_PER_LINE = 16;
    private static final char[] DIGITS = "0123456789abcdef".toCharArray();

    private HexDump() {
    }

    public static String toHex(byte[] bytes) {
        StringBuilder text = new StringBuilder(Math.max(0, bytes.length * 3 - 1));
        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) {
                text.append(' ');
            }
            text.append(DIGITS[(bytes[i] >> 4) & 0x0f]);
            text.append(DIGITS[bytes[i] & 0x0f]);
        }
        return text.toString();
    }

    public static String dump(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (int base = 0; base < bytes.length; base += BYTES_PER_LINE) {
            int end = Math.min(base + BYTES_PER_LINE, bytes.length);
            text.append(String.format("%08x  ", base));
            for (int i = base; i < base + BYTES_PER_LINE; i++) {
                if (i < end) {
                    text.append(DIGITS[(bytes[i] >> 4) & 0x0f]);
                    text.append(DIGITS[bytes[i] & 0x0f]);
                } else {
                    text.append("  ");
                }
                text.append(i % 8 == 7 ? "  " : " ");
            }
            for (int i = base; i < end; i++) {
                int printable = bytes[i] & 0xff;
                text.append(printable >= 0x20 && printable < 0x7f ? (char) printable : '.');
            }
            text.append('\n');
        }
        return text.toString();
    }
}
