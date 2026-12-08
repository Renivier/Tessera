import java.util.List;
import java.util.Objects;

public class ListTag implements Tag{
    private final List<Tag> payload;
    private TagType elementType;

    public ListTag(List<Tag> payload, TagType elementType) {
        this.payload = payload;
        this.elementType = Objects.requireNonNull(elementType, "elementType cannot be null");
    }

    public List<Tag> getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.LIST;
    }


    public TagType getElementType() {
        return elementType;
    }
}
