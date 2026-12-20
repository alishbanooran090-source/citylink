package citylink;

// Module 2: City Map (Graph Representation)
public class Module2CityMap {

    public static void run(City city) {
        int choice;
        do {
            System.out.println("\n--- Module 2: City Map (Graph) ---");
            System.out.println("1. Display adjacency list and adjacency matrix");
            System.out.println("2. Add a new road");
            System.out.println("3. Remove an existing road");
            System.out.println("4. City statistics (locations, roads, busiest junction)");
            System.out.println("0. Back to main menu");
            choice = Input.readInt("Enter choice: ", 0, 4);
            switch (choice) {
                case 1:
                    displayList(city.getGraph());
                    displayMatrix(city.getGraph());
                    break;
                case 2:
                    addRoad(city);
                    break;
                case 3:
                    removeRoad(city);
                    break;
                case 4:
                    statistics(city.getGraph());
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    private static void displayList(Graph g) {
        System.out.println("\n----- ADJACENCY LIST -----");
        for (int i = 0; i < g.slots(); i++) {
            if (!g.isActive(i)) {
                continue;
            }
            System.out.print(g.name(i) + " :");
            if (g.first(i) == null) {
                System.out.print(" (no roads)");
            }
            for (Graph.Edge e = g.first(i); e != null; e = e.next) {
                System.out.print(" -> " + g.name(e.to) + "(" + Graph.km(e.weight) + ")");
            }
            System.out.println();
        }
    }

    private static void displayMatrix(Graph g) {
        System.out.println("\n----- ADJACENCY MATRIX (distance in km, - = no road) -----");
        System.out.println("Numbers used in the matrix:");
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i)) {
                System.out.printf("  %2d = %s%n", i + 1, g.name(i));
            }
        }
        System.out.println();
        System.out.print("      ");
        for (int j = 0; j < g.slots(); j++) {
            if (g.isActive(j)) {
                System.out.printf("%6d", j + 1);
            }
        }
        System.out.println();
        for (int i = 0; i < g.slots(); i++) {
            if (!g.isActive(i)) {
                continue;
            }
            System.out.printf("%4d  ", i + 1);
            for (int j = 0; j < g.slots(); j++) {
                if (g.isActive(j)) {
                    String cell = g.hasRoad(i, j) ? Graph.km(g.roadLength(i, j)) : "-";
                    System.out.printf("%6s", cell);
                }
            }
            System.out.println();
        }
    }

    private static void addRoad(City city) {
        Graph g = city.getGraph();
        int a = Input.askLocation(city, "First location of the new road");
        if (a < 0) {
            System.out.println("Cancelled.");
            return;
        }
        int b = Input.askLocation(city, "Second location of the new road");
        if (b < 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (a == b) {
            System.out.println("A road must connect two different locations.");
            return;
        }
        if (g.hasRoad(a, b)) {
            System.out.println("There is already a road between these locations.");
            return;
        }
        double length = Input.readPositiveDouble("Road length in km: ");
        if (length <= 0) {
            System.out.println("Cancelled.");
            return;
        }
        g.addRoad(a, b, length);
        System.out.println("Road added: " + g.name(a) + " <-> " + g.name(b) + " (" + Graph.km(length) + " km)");
    }

    private static void removeRoad(City city) {
        Graph g = city.getGraph();
        int a = Input.askLocation(city, "First location of the road");
        if (a < 0) {
            System.out.println("Cancelled.");
            return;
        }
        int b = Input.askLocation(city, "Second location of the road");
        if (b < 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (!g.hasRoad(a, b)) {
            System.out.println("There is no road between these two locations.");
            return;
        }
        g.removeRoad(a, b);
        System.out.println("Road removed: " + g.name(a) + " <-> " + g.name(b));
    }

    private static void statistics(Graph g) {
        System.out.println("\n----- CITY STATISTICS -----");
        System.out.println("Number of locations : " + g.locationCount());
        System.out.println("Number of roads     : " + g.roadCount());
        int best = -1;
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i) && g.degree(i) > best) {
                best = g.degree(i);
            }
        }
        if (best <= 0) {
            System.out.println("Busiest junction    : none (there are no roads)");
            return;
        }
        System.out.print("Busiest junction    : ");
        boolean firstName = true;
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i) && g.degree(i) == best) {
                System.out.print((firstName ? "" : ", ") + g.name(i));
                firstName = false;
            }
        }
        System.out.println(" (" + best + " roads)");
    }
}
