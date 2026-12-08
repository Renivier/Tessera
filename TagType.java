import java.io.IOException;

public enum TagType {
    END(0),
    BYTE(1),
    SHORT(2),
    INT(3),
    LONG(4),
    FLOAT(5),
    DOUBLE(6),
    BYTE_ARRAY(7),
    STRING(8),
    LIST(9),
    COMPOUND(10),
    INT_ARRAY(11),
    LONG_ARRAY(12);

    private final int id;

    TagType(int id) { 
        this.id = id;
    }


    public static TagType fromId(int id) throws IOException{
        for(TagType tagType : values()) {
            if (tagType.id == id) {
                return tagType;
            }
        }
        throw new IOException("Unknown value for an ID.");
    }

    public int getId() {
        return id;
    }
}
