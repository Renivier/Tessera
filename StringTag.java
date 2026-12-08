public class StringTag implements Tag{
    private final String payload;
    


    public StringTag(String payload) {
        this.payload = payload;
    }


    public String getValue() {
        return payload;
    }

    @Override
    public TagType type() {
        return TagType.STRING;
    }
    
}
