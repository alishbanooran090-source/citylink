package citylink;

// Module 6: Fire Station Planner (Floyd-Warshall)
public class Module6FireStation {

    private static final double INF = Double.POSITIVE_INFINITY;

    public static void run(City city) {
        int choice;
        do {
            System.out.println("\n--- Module 6: Fire Station Planner (Floyd-Warshall) ---");
            System.out.println("1. Shortest distance table (all pairs)");
            System.out.println("2. Shortest path between two locations");
            System.out.println("3. Recommend the best place for a fire station");
            System.out.println("0. Back to main menu");
            choice = Input.readInt("Enter choice: ", 0, 3);
            Graph g = city.getGraph();
            switch (choice) {
                case 1:
                    printTable(g, floyd(g, null));
                    break;
                case 2:
                    shortestPath(city);
                    break;
                case 3:
                    recommend(g);
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    // Floyd-Warshall. Returns the distance table.
    // next[i][j] is filled with the first step on the best path from i to j.
    public static double[][] floyd(Graph g, int[][] next) {
        int n = g.slots();
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = INF;
                if (next != null) {
                    next[i][j] = -1;
                }
            }
            if (g.isActive(i)) {
                d[i][i] = 0;
            }
        }
        for (int u = 0; u < n; u++) {
            if (!g.isActive(u)) {
                continue;
            }
            for (Graph.Edge e = g.first(u); e != null; e = e.next) {
                d[u][e.to] = e.weight;
                if (next != null) {
                    next[u][e.to] = e.to;
                }
            }
        }
        for (int k = 0; k < n; k++) {
            if (!g.isActive(k)) {
                continue;
            }
            for (int i = 0; i < n; i++) {
                if (!g.isActive(i) || d[i][k] == INF) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (g.isActive(j) && d[i][k] + d[k][j] < d[i][j]) {
                        d[i][j] = d[i][k] + d[k][j];
                        if (next != null) {
                            next[i][j] = next[i][k];
                        }
                    }
                }
            }
        }
        return d;
    }

    private static void printTable(Graph g, double[][] d) {
        System.out.println("\n----- SHORTEST DISTANCE BETWEEN EVERY PAIR (km) -----");
        System.out.println("Numbers used in the table:");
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
                    System.out.printf("%6s", d[i][j] == INF ? "INF" : Graph.km(d[i][j]));
                }
            }
            System.out.println();
        }
    }

    private static void shortestPath(City city) {
        Graph g = city.getGraph();
        int from = Input.askLocation(city, "From location");
        if (from < 0) {
            System.out.println("Cancelled.");
            return;
        }
        int to = Input.askLocation(city, "To location");
        if (to < 0) {
            System.out.println("Cancelled.");
            return;
        }
        int[][] next = new int[g.slots()][g.slots()];
        double[][] d = floyd(g, next);
        if (from == to) {
            System.out.println("Both locations are the same. Distance: 0 km");
            return;
        }
        if (d[from][to] == INF) {
            System.out.println("There is no route between " + g.name(from) + " and " + g.name(to) + " (INF).");
            return;
        }
        System.out.print("\nShortest path: ");
        int v = from;
        System.out.print(g.name(v));
        while (v != to) {
            v = next[v][to];
            System.out.print(" -> " + g.name(v));
        }
        System.out.println("\nDistance: " + Graph.km(d[from][to]) + " km");
    }

    // The best fire station is the location whose farthest location is the closest.
    // If the city is not connected, only the biggest connected area is considered.
    private static void recommend(Graph g) {
        if (g.locationCount() < 2) {
            System.out.println("There must be at least two locations.");
            return;
        }
        double[][] d = floyd(g, null);
        int n = g.slots();
        double[] farthest = new double[n];
        int[] farthestPlace = new int[n];
        int[] reachable = new int[n];
        int biggestArea = 0;
        System.out.println("\n----- FARTHEST DISTANCE FROM EACH LOCATION -----");
        for (int i = 0; i < n; i++) {
            if (!g.isActive(i)) {
                continue;
            }
            farthest[i] = -1;
            farthestPlace[i] = -1;
            for (int j = 0; j < n; j++) {
                if (g.isActive(j) && j != i && d[i][j] != INF) {
                    reachable[i]++;
                    if (d[i][j] > farthest[i]) {
                        farthest[i] = d[i][j];
                        farthestPlace[i] = j;
                    }
                }
            }
            if (reachable[i] > biggestArea) {
                biggestArea = reachable[i];
            }
            if (farthestPlace[i] < 0) {
                System.out.printf("%-22s : no other location can be reached%n", g.name(i));
            } else {
                System.out.printf("%-22s : %6s km  (to %s)%n", g.name(i), Graph.km(farthest[i]), g.name(farthestPlace[i]));
            }
        }
        if (biggestArea == 0) {
            System.out.println("\nNo recommendation is possible because no roads connect the locations.");
            return;
        }
        // Find the smallest "farthest distance" among locations of the biggest area.
        double best = INF;
        for (int i = 0; i < n; i++) {
            if (g.isActive(i) && reachable[i] == biggestArea && farthest[i] < best) {
                best = farthest[i];
            }
        }
        System.out.print("\nRecommended place for the new fire station: ");
        boolean firstName = true;
        for (int i = 0; i < n; i++) {
            if (g.isActive(i) && reachable[i] == biggestArea && Math.abs(farthest[i] - best) < 1e-9) {
                System.out.print((firstName ? "" : " or ") + g.name(i));
                firstName = false;
            }
        }
        System.out.println("\nReason: its farthest location is only " + Graph.km(best) + " km away, the smallest of all.");
        if (biggestArea < g.locationCount() - 1) {
            System.out.println("Warning: the city is not connected. Only the biggest connected area was considered.");
        }
    }
}
