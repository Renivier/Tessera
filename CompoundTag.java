import java.util.Map;

public class CompoundTag implements Tag{
    private final Map<String, Tag> payload;

    public CompoundTag(Map<String, Tag> payload ) {
        this.payload = payload;
    }

    public Map<String, Tag> getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.COMPOUND;
    }
}
