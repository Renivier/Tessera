import java.io.IOException;
import java.io.InputStream;
import java.io.UTFDataFormatException;
import java.io.EOFException;

public class BinaryReader implements AutoCloseable {

    private final InputStream in;


    public BinaryReader(InputStream in) {
        this.in = in;
    }


    @Override
    public void close() throws IOException {
        in.close();
    }


    private int readByte() throws IOException {
        int val = in.read();
        if (val == -1) {
            throw new EOFException("Unexpected end of input");
        }
        return val;
    }


    public byte[] readBytes(int length) throws IOException {
        if (length < 0) {
            throw new IOException("Negative length");
            }
        byte[] bytes = new byte[length];
        for (int i = 0; i < length ; i++) {
            bytes[i] = (byte) (readByte());
            }
        return bytes;
    }


    public int readU1() throws IOException {
        return readByte();
    }


    public int readU2() throws IOException {
        int val1 = readByte();
        int val2 = readByte();
        return (val1 << 8) | val2;
    }


    public long readU4() throws IOException {
        return ((readByte() & 0xFFL) << 24)
            | ((readByte() & 0xFFL) << 16)
            | ((readByte() & 0xFFL) << 8)
            | (readByte() & 0xFFL);
            }
    
    public byte readS1() throws IOException {
        return((byte) readU1());
        }


    public short readS2() throws IOException {
        return((short) readU2());
        }


    public int readS4() throws IOException {
        return((int) readU4());
        }


    public long readS8() throws IOException {
        return ((readByte() & 0xFFL) << 56)
            | ((readByte() & 0xFFL) << 48)
            | ((readByte() & 0xFFL) << 40)
            | ((readByte() & 0xFFL) << 32)
            | ((readByte() & 0xFFL) << 24)
            | ((readByte() & 0xFFL) << 16)
            | ((readByte() & 0xFFL) << 8)
            | (readByte() & 0xFFL);
    }


    // My reimplementation of Java's DataInputStream.readUTF().
    public String readString() throws IOException {
        int size = readU2();
        byte[] bytes = readBytes(size);
        return decodeModifiedUtf8(bytes);
    }

    private static String decodeModifiedUtf8(byte[] bytes) throws  UTFDataFormatException {
        char[] characters = new char[bytes.length];
        int byteIndex = 0;
        int charIndex = 0;

        while (byteIndex < bytes.length) {
            int b1 = Byte.toUnsignedInt(bytes[byteIndex]);
            if (b1 < 128) {
                characters[charIndex] = (char) (b1);
                charIndex++;
                byteIndex += 1;
            }
            else if (b1 >= 192 && b1 <= 223) {
                if (byteIndex + 1 >= bytes.length) {
                     throw new UTFDataFormatException("Incomplete 2-byte character");
                }
                int b2 = Byte.toUnsignedInt(bytes[byteIndex + 1]);
                if (b2 < 128 || b2 > 191) {
                    throw new UTFDataFormatException("Invalid continuation byte");
                    }
                characters[charIndex] = (char) (((b1 & 0x1F) << 6) | (b2 & 0x3F));
                charIndex++;
                byteIndex += 2; 
                }

            else if (b1 >= 224 && b1 <= 239) {
                if (byteIndex + 2 >= bytes.length) {
                    throw new UTFDataFormatException("Incomplete 3 byte character");
            }
                int b2 = Byte.toUnsignedInt(bytes[byteIndex + 1]);
                int b3 = Byte.toUnsignedInt(bytes[byteIndex + 2]);
                if ((b2 < 128 || b2 > 191) || (b3 < 128 || b3 > 191)) {
                    throw new UTFDataFormatException("Invalid continuation byte");
                        }
                characters[charIndex] = (char) (((b1 & 0x0F) << 12) | ((b2 & 0x3F) << 6) | (b3 & 0x3F));
                charIndex++;
                byteIndex+=3;
        }

            else {
                throw new UTFDataFormatException("Malformed byte at index " + byteIndex);
            }
    }
            return new String(characters, 0, charIndex);

    }


    public float readF4() throws IOException {
        return(Float.intBitsToFloat(readS4()));
    }

    
    public double readF8() throws IOException {
        return  (Double.longBitsToDouble(readS8()));
    }
}


 