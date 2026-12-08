public class DoubleTag implements Tag{

    private final double payload;
    


    public DoubleTag(double payload) {
        this.payload = payload;
    }


    public double getValue() {
        return payload;
    }   

    @Override
    public TagType type() {
        return TagType.DOUBLE;
    }
}
