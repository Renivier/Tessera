import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.UTFDataFormatException;

public class BinaryReaderTest {

    @FunctionalInterface
    private interface ReadCall {
        Object read(BinaryReader reader) throws IOException;
    }

    public static void main(String[] args) throws IOException {
        // Integers
        expect("U1 max", 255, BinaryReader::readU1, 0xFF);
        expect("S1 min", (byte) -128, BinaryReader::readS1, 0x80);
        expect("S1 max", (byte) 127, BinaryReader::readS1, 0x7F);
        expect("U2 order", 258, BinaryReader::readU2, 0x01, 0x02);
        expect("U2 max", 65535, BinaryReader::readU2, 0xFF, 0xFF);
        expect("S2 min", (short) -32768, BinaryReader::readS2, 0x80, 0x00);
        expect("U4 max", 4294967295L, BinaryReader::readU4, 0xFF, 0xFF, 0xFF, 0xFF);
        expect("U4 order", 16909060L, BinaryReader::readU4, 0x01, 0x02, 0x03, 0x04);
        expect("S4 min", Integer.MIN_VALUE, BinaryReader::readS4, 0x80, 0, 0, 0);
        expect("S4 -1", -1, BinaryReader::readS4, 0xFF, 0xFF, 0xFF, 0xFF);
        expect("S8 order", 0x0102030405060708L, BinaryReader::readS8, 1, 2, 3, 4, 5, 6, 7, 8);
        expect("S8 min", Long.MIN_VALUE, BinaryReader::readS8, 0x80, 0, 0, 0, 0, 0, 0, 0);
        expect("S8 -1", -1L, BinaryReader::readS8,
                0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF, 0xFF);

        // Floating-point
        expect("F4 one", 1.0f, BinaryReader::readF4, 0x3F, 0x80, 0, 0);
        expect("F4 -two", -2.0f, BinaryReader::readF4, 0xC0, 0, 0, 0);
        expect("F4 -zero", -0.0f, BinaryReader::readF4, 0x80, 0, 0, 0);
        expect("F4 infinity", Float.POSITIVE_INFINITY, BinaryReader::readF4, 0x7F, 0x80, 0, 0);
        expect("F4 NaN", Float.NaN, BinaryReader::readF4, 0x7F, 0xC0, 0, 0);
        expect("F8 one", 1.0, BinaryReader::readF8, 0x3F, 0xF0, 0, 0, 0, 0, 0, 0);
        expect("F8 pi", Math.PI, BinaryReader::readF8,
                0x40, 0x09, 0x21, 0xFB, 0x54, 0x44, 0x2D, 0x18);
        expect("F8 -infinity", Double.NEGATIVE_INFINITY, BinaryReader::readF8,
                0xFF, 0xF0, 0, 0, 0, 0, 0, 0);

        // Strings
        expect("string empty", "", BinaryReader::readString, 0, 0);
        expect("string ASCII", "Hi", BinaryReader::readString, 0, 2, 0x48, 0x69);
        expect("string NUL", "\0", BinaryReader::readString, 0, 2, 0xC0, 0x80);
        expect("string 2-byte", "\u00E9", BinaryReader::readString, 0, 2, 0xC3, 0xA9);
        expect("string 3-byte", "\u20AC", BinaryReader::readString, 0, 3, 0xE2, 0x82, 0xAC);
        expect("string surrogates", "\uD83D\uDE00", BinaryReader::readString,
                0, 6, 0xED, 0xA0, 0xBD, 0xED, 0xB8, 0x80);

        // Failures
        expectThrows("U1 empty", EOFException.class, BinaryReader::readU1);
        expectThrows("U2 short", EOFException.class, BinaryReader::readU2, 0);
        expectThrows("S4 short", EOFException.class, BinaryReader::readS4, 0, 0, 0);
        expectThrows("string short", EOFException.class, BinaryReader::readString,
                0, 5, 0x48, 0x69);
        expectThrows("cut 2-byte", UTFDataFormatException.class, BinaryReader::readString,
                0, 1, 0xC3);
        expectThrows("cut 3-byte", UTFDataFormatException.class, BinaryReader::readString,
                0, 2, 0xE2, 0x82);
        expectThrows("bad continuation", UTFDataFormatException.class, BinaryReader::readString,
                0, 2, 0xC3, 0x41);
        expectThrows("stray continuation", UTFDataFormatException.class,
                BinaryReader::readString, 0, 1, 0x80);
        expectThrows("4-byte form", UTFDataFormatException.class, BinaryReader::readString,
                0, 4, 0xF0, 0x9F, 0x98, 0x80);

        testSequence();
    }

    private static BinaryReader readerOf(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return new BinaryReader(new ByteArrayInputStream(bytes));
    }

    private static void expect(String name, Object expected, ReadCall call, int... input)
            throws IOException {
        try (BinaryReader reader = readerOf(input)) {
            check(name, expected, call.read(reader));
        }
    }

    private static void expectThrows(String name, Class<? extends IOException> expected,
            ReadCall call, int... input) {
        try (BinaryReader reader = readerOf(input)) {
            Object result = call.read(reader);
            check(name, expected, "no exception, returned " + result);
        } catch (IOException e) {
            check(name, expected, e.getClass());
        }
    }

    private static void testSequence() throws IOException {
        try (BinaryReader reader = readerOf(1, 0, 2, 0x48, 0x69, 0x7F)) {
            check("sequence first byte", 1, reader.readU1());
            check("sequence string", "Hi", reader.readString());
            check("sequence last byte", 127, reader.readU1());
        }
    }


    private static void check(String name, Object expected, Object actual) {
        System.out.println(name + ": " + expected.equals(actual));
        }
}
    