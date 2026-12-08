public class IntTag implements Tag {
    private final int payload;

    public IntTag(int payload) {
        this.payload = payload;
    }

    public int getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.INT;
    }
}
