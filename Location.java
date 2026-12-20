package citylink;

// One place in the city (sector, hospital, market, university ...).
public class Location {
    private final String name;
    private final char type;   // 'H' = hospital, 'N' = normal
    private final int index;   // position of this location in the graph

    public Location(String name, char type, int index) {
        this.name = name;
        this.type = type;
        this.index = index;
    }

    public String getName() { return name; }
    public char getType() { return type; }
    public int getIndex() { return index; }
    public boolean isHospital() { return type == 'H'; }

    public String getTypeName() {
        return isHospital() ? "Hospital" : "Normal";
    }
}
