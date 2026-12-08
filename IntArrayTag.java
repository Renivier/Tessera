public class IntArrayTag implements Tag{
    private final int[] payload;

    public IntArrayTag(int[] payload) {
        this.payload = payload;
    }

    public int[] getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.INT_ARRAY;
    }
}
