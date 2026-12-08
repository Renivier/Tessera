public class LongTag implements Tag{

    private final long payload;
    


    public LongTag(long payload) {
        this.payload = payload;
    }


    public long getValue() {
        return payload;
    }
    
    @Override
    public TagType type() {
        return TagType.LONG;
    }
}
