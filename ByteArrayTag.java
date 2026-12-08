public class ByteArrayTag implements Tag{

    private final byte[] payload;
    


    public ByteArrayTag(byte[] payload) {
        this.payload = payload;
    }


    public byte[] getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.BYTE_ARRAY;
    }
}
