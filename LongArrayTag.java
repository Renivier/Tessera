public class LongArrayTag implements Tag{
    private final long[] payload;

    public LongArrayTag(long[] payload) {
        this.payload = payload;
    }

    public long[] getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.LONG_ARRAY;
    }
}
