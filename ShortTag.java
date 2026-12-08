public class ShortTag implements Tag{
    private final short payload;
    


    public ShortTag(short payload) {
        this.payload = payload;
    }


    public short getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.SHORT;
    }
    
}
