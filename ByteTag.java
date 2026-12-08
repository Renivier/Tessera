public class ByteTag implements Tag{

    private final byte payload;
    


    public ByteTag(byte payload) {
        this.payload = payload;
    }


    public byte getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.BYTE;
    }
    
}
