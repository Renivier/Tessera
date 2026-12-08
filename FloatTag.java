public class FloatTag implements Tag{

    private final float payload;
    


    public FloatTag(float payload) {
        this.payload = payload;
    }


    public float getValue() {
        return payload;
    }   


    @Override
    public TagType type() {
        return TagType.FLOAT;
    }
}
