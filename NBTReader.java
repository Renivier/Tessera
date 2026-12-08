import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class NBTReader {
    private final BinaryReader reader;
    public NBTReader(BinaryReader reader) {
        this.reader = reader;
    }



    public Tag readPayload(TagType type) throws IOException{

        return switch (type) {
            case BYTE -> new ByteTag(reader.readS1());
            case SHORT -> new ShortTag(reader.readS2());
            case INT -> new IntTag(reader.readS4());
            case LONG -> new LongTag(reader.readS8());
            case FLOAT -> new FloatTag(reader.readF4());
            case DOUBLE -> new DoubleTag(reader.readF8());
            case STRING -> new StringTag(reader.readString());
            case BYTE_ARRAY -> new ByteArrayTag(reader.readBytes(reader.readS4()));
            case INT_ARRAY -> new IntArrayTag(readIntArray());
            case LONG_ARRAY -> new LongArrayTag(readLongArray());
            case LIST -> readList();
            case COMPOUND -> readCompound();
            case END -> throw new IOException("Unsupported payload type: " + type);
        };
           
    }

    private int[] readIntArray() throws IOException{
        int size = reader.readS4();
        if (size < 0 ) {
            throw new IOException("Not gud. Size not positive, how do you expect it to work?");
        }
        int[] results = new int[size];
        for (int i = 0; i < size; i++) {
            results[i] = reader.readS4();
        }
        return results;
    }


    private long[] readLongArray() throws IOException{
        int size = reader.readS4();
        if (size < 0 ) {
            throw new IOException("Not gud. Size not positive, how do you expect it to work?");
        }
        long[] results = new long[size];
        for (int i = 0; i < size; i++) {
            results[i] = reader.readS8();
        }
        return results;
    }


    private ListTag readList() throws IOException{
        int tagID = reader.readU1();
        TagType tag = TagType.fromId(tagID);
        int size = reader.readS4();
        List<Tag> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(readPayload(tag));
        } 
        return new ListTag(list, tag);
    }


    private CompoundTag readCompound() throws IOException {
        Map<String, Tag> hash = new LinkedHashMap<>();
        int tagId;

        while ((tagId = reader.readU1()) != TagType.END.getId()) {
            String tagName = reader.readString();
            TagType tag = TagType.fromId(tagId);
            Tag payload = readPayload(tag);
            hash.putIfAbsent(tagName, payload);      
        }
        return new CompoundTag(hash);
    }


    public NBTFile readFile() throws IOException {
        int rootId = reader.readU1();
        TagType rootType = TagType.fromId(rootId);
        if (rootType == TagType.END) {
            throw new IOException("The ID from the TAG 'END' has been found." );
        }
        String rootName = reader.readString();
        Tag tag = readPayload(rootType);
        return new NBTFile(rootName, tag);
    }
}


    

