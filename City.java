package citylink;

// Holds the whole city: the graph (roads) and the hash table (name lookup).
public class City {
    private final Graph graph = new Graph();
    private final HashTable table = new HashTable(23);

    public Graph getGraph() { return graph; }
    public HashTable getTable() { return table; }

    // Use the hash table to turn a name into a graph index. Returns -1 if not found.
    public int find(String name) {
        Location location = table.get(name);
        if (location == null) {
            return -1;
        }
        return location.getIndex();
    }

    public boolean addLocation(String name, char type) {
        if (table.get(name) != null) {
            return false;
        }
        Location location = graph.addVertex(name, type);
        table.put(location);
        return true;
    }

    public boolean removeLocation(int index) {
        if (!graph.isActive(index)) {
            return false;
        }
        table.remove(graph.name(index));
        graph.removeVertex(index);
        return true;
    }

    public void printLocationList() {
        System.out.println("Locations in the city:");
        for (int i = 0; i < graph.slots(); i++) {
            if (graph.isActive(i)) {
                System.out.printf("  %2d. %s (%s)%n", i + 1, graph.name(i), graph.location(i).getTypeName());
            }
        }
    }
}
