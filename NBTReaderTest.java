import java.io.ByteArrayInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;
import java.util.Map;

public class NBTReaderTest {

    public static void main(String[] args) throws IOException {
        testByte();
        testShort();
        testInt();
        testLong();
        testFloat();
        testDouble();
        testString();

        testByteList(new byte[]{0x00, 0x00, 0x00, 0x03, 0x01, 0x02, 0x03}, new byte[]{0x01, 0x02, 0x03});
        testByteList(new byte[]{0x00, 0x00, 0x00, 0x00}, new byte[]{});
        testByteListThrows(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}, IOException.class);
        testByteListThrows(new byte[]{0x00, 0x00, 0x00, 0x05, 0x01}, EOFException.class);

        testList(new byte[]{0x03, 0x00, 0x00, 0x00, 0x02, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x02}, TagType.INT, 2);
        testList(new byte[]{0x00, 0x00, 0x00, 0x00, 0x00}, TagType.END, 0);
        testList(new byte[]{0x09, 0x00, 0x00, 0x00, 0x01, 0x01, 0x00, 0x00, 0x00, 0x01, 0x05}, TagType.LIST, 1);
        testListThrows(new byte[]{0x00, 0x00, 0x00, 0x00, 0x01}, IOException.class);
        testListThrows(new byte[]{0x03, 0x00, 0x00, 0x00, 0x02, 0x00, 0x00, 0x00, 0x01}, EOFException.class);
        testCompound(EMPTY_COMPOUND, Collections.emptyMap());

        testCompound(SINGLE_BYTE, Map.of(
            "flag", TagType.BYTE
        ));

        testCompound(ALL_PRIMITIVES, Map.of(
            "b", TagType.BYTE,
            "s", TagType.SHORT,
            "i", TagType.INT,
            "l", TagType.LONG,
            "f", TagType.FLOAT,
            "d", TagType.DOUBLE,
            "str", TagType.STRING
        ));

        testCompound(ALL_COLLECTIONS, Map.of(
            "ba", TagType.BYTE_ARRAY,
            "li", TagType.LIST,
            "ia", TagType.INT_ARRAY,
            "la", TagType.LONG_ARRAY
        ));

        testCompound(NESTED_COMPOUNDS, Map.of(
            "level1", TagType.COMPOUND
        ));

        testCompound(SPECIAL_KEYS, Map.of(
            "", TagType.BYTE,
            "§a", TagType.BYTE
        ));

        testCompound(DUPLICATE_KEYS, Map.of(
            "key", TagType.BYTE
        ));

        testCompound(TRAILING_BYTES, Map.of(
            "x", TagType.BYTE
        ));

        System.out.println("All 8 compound test cases passed!");
        System.out.println("All tests passed!");



    }

        private static final byte[] EMPTY_COMPOUND = {
        0x00
    };

    // 2. Single Byte: {"flag": 1b}
    private static final byte[] SINGLE_BYTE = {
        0x01,                               // TAG_Byte
        0x00, 0x04, 'f', 'l', 'a', 'g',     // Name: "flag"
        0x01,                               // Payload: 1
        0x00                                // TAG_End
    };

    // 3. All Primitive Types (Byte, Short, Int, Long, Float, Double, String)
    private static final byte[] ALL_PRIMITIVES = {
        0x01, 0x00, 0x01, 'b', 0x7F,                                                // Byte: "b" = 127
        0x02, 0x00, 0x01, 's', 0x01, 0x02,                                          // Short: "s" = 258
        0x03, 0x00, 0x01, 'i', 0x00, 0x00, 0x00, 0x2A,                              // Int: "i" = 42
        0x04, 0x00, 0x01, 'l', 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x64,      // Long: "l" = 100
        0x05, 0x00, 0x01, 'f', 0x3F, (byte) 0x80, 0x00, 0x00,                       // Float: "f" = 1.0f
        0x06, 0x00, 0x01, 'd', 0x40, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,      // Double: "d" = 2.0d
        0x08, 0x00, 0x03, 's', 't', 'r', 0x00, 0x02, 'h', 'i',                      // String: "str" = "hi"
        0x00                                                                        // TAG_End
    };

    // 4. All Collection/Array Types (ByteArray, List, IntArray, LongArray)
    private static final byte[] ALL_COLLECTIONS = {
        // TAG_Byte_Array: "ba" = [10, 20]
        0x07, 0x00, 0x02, 'b', 'a',
        0x00, 0x00, 0x00, 0x02, 0x0A, 0x14,

        // TAG_List: "li" = [1, 2] (List of TAG_Int)
        0x09, 0x00, 0x02, 'l', 'i',
        0x03,                               // Element type: TAG_Int
        0x00, 0x00, 0x00, 0x02,             // Length: 2
        0x00, 0x00, 0x00, 0x01,             // Element 0: 1
        0x00, 0x00, 0x00, 0x02,             // Element 1: 2

        // TAG_Int_Array: "ia" = [5]
        0x0B, 0x00, 0x02, 'i', 'a',
        0x00, 0x00, 0x00, 0x01,
        0x00, 0x00, 0x00, 0x05,

        // TAG_Long_Array: "la" = [9]
        0x0C, 0x00, 0x02, 'l', 'a',
        0x00, 0x00, 0x00, 0x01,
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x09,

        0x00                                // TAG_End
    };

    // 5. Deeply Nested Compounds (3 levels deep)
    private static final byte[] NESTED_COMPOUNDS = {
        0x0A, 0x00, 0x06, 'l', 'e', 'v', 'e', 'l', '1',     // Compound "level1"
            0x0A, 0x00, 0x06, 'l', 'e', 'v', 'e', 'l', '2', // Compound "level2"
                0x0A, 0x00, 0x06, 'l', 'e', 'v', 'e', 'l', '3', // Compound "level3"
                    0x01, 0x00, 0x04, 'd', 'e', 'e', 'p', 0x01, // Byte "deep" = 1
                0x00,                                       // End level3
            0x00,                                           // End level2
        0x00,                                               // End level1
        0x00                                                // End root
    };

    // 6. Edge Case: Empty String Key ("") and UTF-8 Multi-byte Key ("§a")
    private static final byte[] SPECIAL_KEYS = {
        0x01, 0x00, 0x00, 0x05,                             // Byte "" = 5
        0x01, 0x00, 0x03, (byte) 0xC2, (byte) 0xA7, 'a', 0x06, // Byte "§a" = 6 (Modified UTF-8)
        0x00                                                // TAG_End
    };

    // 7. Edge Case: Duplicate Key (Second entry overwrites the first in Map)
    private static final byte[] DUPLICATE_KEYS = {
        0x01, 0x00, 0x03, 'k', 'e', 'y', 0x01,              // Byte "key" = 1
        0x03, 0x00, 0x03, 'k', 'e', 'y', 0x00, 0x00, 0x00, 0x02, // Int "key" = 2
        0x00                                                // TAG_End
    };

    // 8. Edge Case: Trailing Garbage Bytes after TAG_End (Reader must stop at 0x00)
    private static final byte[] TRAILING_BYTES = {
        0x01, 0x00, 0x01, 'x', 0x01,                        // Byte "x" = 1
        0x00,                                               // TAG_End
        (byte) 0xFF, (byte) 0xFF, 0x12, 0x34                // Unread trailing bytes
    };

    private static void testByte() throws IOException {
        byte[] bytes = {(byte) 0x80};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.BYTE);

        if (!(tag instanceof ByteTag byteTag)) {
            throw new AssertionError("Expected ByteTag, got " + tag.getClass().getSimpleName());
        }
        if (byteTag.getValue() != -128) {
            throw new AssertionError("Expected -128, got " + byteTag.getValue());
        }
    }

    private static void testShort() throws IOException {
        byte[] bytes = {(byte) 0x80, 0x00};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.SHORT);

        if (!(tag instanceof ShortTag shortTag)) {
            throw new AssertionError("Expected ShortTag, got " + tag.getClass().getSimpleName());
        }
        if (shortTag.getValue() != -32768) {
            throw new AssertionError("Expected -32768, got " + shortTag.getValue());
        }
    }

    private static void testInt() throws IOException {
        byte[] bytes = {0x00, 0x00, 0x00, 0x2A};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.INT);

        if (!(tag instanceof IntTag intTag)) {
            throw new AssertionError("Expected IntTag, got " + tag.getClass().getSimpleName());
        }
        if (intTag.getValue() != 42) {
            throw new AssertionError("Expected 42, got " + intTag.getValue());
        }
    }

    private static void testLong() throws IOException {
        byte[] bytes = {0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.LONG);

        if (!(tag instanceof LongTag longTag)) {
            throw new AssertionError("Expected LongTag, got " + tag.getClass().getSimpleName());
        }
        if (longTag.getValue() != 4294967296L) {
            throw new AssertionError("Expected 4294967296L, got " + longTag.getValue());
        }
    }

    private static void testFloat() throws IOException {
        byte[] bytes = {0x3F, (byte) 0x80, 0x00, 0x00};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.FLOAT);

        if (!(tag instanceof FloatTag floatTag)) {
            throw new AssertionError("Expected FloatTag, got " + tag.getClass().getSimpleName());
        }
        if (floatTag.getValue() != 1.0f) {
            throw new AssertionError("Expected 1.0f, got " + floatTag.getValue());
        }
    }

    private static void testDouble() throws IOException {
        byte[] bytes = {0x3F, (byte) 0xF0, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.DOUBLE);

        if (!(tag instanceof DoubleTag doubleTag)) {
            throw new AssertionError("Expected DoubleTag, got " + tag.getClass().getSimpleName());
        }
        if (doubleTag.getValue() != 1.0) {
            throw new AssertionError("Expected 1.0, got " + doubleTag.getValue());
        }
    }

    private static void testString() throws IOException {
        byte[] bytes = {0x00, 0x02, 0x48, 0x69};
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(bytes)));

        Tag tag = reader.readPayload(TagType.STRING);

        if (!(tag instanceof StringTag stringTag)) {
            throw new AssertionError("Expected StringTag, got " + tag.getClass().getSimpleName());
        }
        if (!Objects.equals(stringTag.getValue(), "Hi")) {
            throw new AssertionError("Expected \"Hi\", got " + stringTag.getValue());
        }
    }

    private static void testByteList(byte[] testCase, byte[] expected) throws IOException {
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(testCase)));
        Tag tag = reader.readPayload(TagType.BYTE_ARRAY);

        if (!(tag instanceof ByteArrayTag byteArrayTag)) {
            throw new AssertionError("Expected ByteArrayTag, got " + tag.getClass().getSimpleName());
        }
        if (!Arrays.equals(byteArrayTag.getValue(), expected)) {
            throw new AssertionError("Expected " + Arrays.toString(expected) + ", got " + Arrays.toString(byteArrayTag.getValue()));
        }
    }

    private static void testByteListThrows(byte[] testCase, Class<? extends Throwable> expectedException) {
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(testCase)));

        try {
            reader.readPayload(TagType.BYTE_ARRAY);
            throw new AssertionError("Expected " + expectedException.getSimpleName() + ", but nothing was thrown");
        } catch (Throwable actual) {
            if (!expectedException.isInstance(actual)) {
                throw new AssertionError("Expected " + expectedException.getSimpleName() + ", got " + actual.getClass().getSimpleName());
            }
        }
    }

    private static void testList(byte[] input, TagType expectedType, int expectedSize) throws IOException {
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(input)));
        Tag tag = reader.readPayload(TagType.LIST);

        if (!(tag instanceof ListTag listTag)) {
            throw new AssertionError("Expected ListTag, got " + tag.getClass().getSimpleName());
        }
        if (listTag.getElementType() != expectedType) {
            throw new AssertionError("Expected " + expectedType + " element type, got " + listTag.getElementType());
        }
        if (listTag.getValue().size() != expectedSize) {
            throw new AssertionError("Expected a size of " + expectedSize + ", got " + listTag.getValue().size());
        }
        for (Tag element : listTag.getValue()) {
            if (element.type() != expectedType) {
                throw new AssertionError("Expected element of type " + expectedType + ", got " + element.type());
            }
        }
    }

    private static void testListThrows(byte[] testCase, Class<? extends Throwable> expectedException) {
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(testCase)));

        try {
            reader.readPayload(TagType.LIST);
            throw new AssertionError("Expected " + expectedException.getSimpleName() + ", but nothing was thrown");
        } catch (Throwable actual) {
            if (!expectedException.isInstance(actual)) {
                throw new AssertionError("Expected " + expectedException.getSimpleName() + ", got " + actual.getClass().getSimpleName());
            }
        }
    }

    private static void testCompound(byte[] input, Map<String, TagType> expectedEntries) throws IOException {
        NBTReader reader = new NBTReader(new BinaryReader(new ByteArrayInputStream(input)));
        Tag tag = reader.readPayload(TagType.COMPOUND);

        if (tag.type() != TagType.COMPOUND) {
            throw new AssertionError("Expected a COMPOUND tag, got " + tag.type());
        }

        CompoundTag compoundTag = (CompoundTag) tag;
        Map<String, Tag> actualEntries = compoundTag.getValue();

        if (actualEntries.size() != expectedEntries.size()) {
            throw new AssertionError("Expected a size of " + expectedEntries.size() + ", got " + actualEntries.size() + " instead.");
        }

        boolean sameEntryOrder = new ArrayList<>(actualEntries.entrySet()).equals(new ArrayList<>(expectedEntries.entrySet()));
        if (sameEntryOrder) {
            System.out.println("Same order.");
        }
        else {
            System.out.println("different order");
        }
        for (Map.Entry<String, TagType> expected : expectedEntries.entrySet()) {
            String key = expected.getKey();
            TagType expectedType = expected.getValue();
    
            if (!(actualEntries.containsKey(key))) {
                throw new AssertionError("Missing expected key: \"" + key + "\"");
            }

            Tag actualTag = actualEntries.get(key);
            // wtf am i doin
            if (actualTag.type() != expectedType) {
                throw new AssertionError("Expected element \"" + key + "\" of type " + expectedType + ", got " + actualTag.type() + "instead.");
            }

            if (!new ArrayList<>(actualEntries.keySet()).equals(new ArrayList<>(expectedEntries.keySet()))) {
                throw new AssertionError("Order mismatch at root compound");
}

        }
    }
}
