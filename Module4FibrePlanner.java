package citylink;

// Module 4: Fibre Network Planner (Kruskal and Prim)
public class Module4FibrePlanner {

    public static void run(City city) {
        int choice;
        do {
            System.out.println("\n--- Module 4: Fibre Network Planner ---");
            System.out.println("1. Kruskal's algorithm (shows accepted / rejected roads)");
            System.out.println("2. Prim's algorithm");
            System.out.println("3. Run both and compare the totals");
            System.out.println("0. Back to main menu");
            choice = Input.readInt("Enter choice: ", 0, 3);
            Graph g = city.getGraph();
            switch (choice) {
                case 1:
                    if (g.locationCount() == 0) {
                        System.out.println("The city has no locations.");
                    } else {
                        kruskal(g, true);
                    }
                    break;
                case 2:
                    if (g.locationCount() == 0) {
                        System.out.println("The city has no locations.");
                    } else {
                        int start = Input.askLocation(city, "Start location (central office)");
                        if (start < 0) {
                            System.out.println("Cancelled.");
                        } else {
                            prim(g, start);
                        }
                    }
                    break;
                case 3:
                    compare(city);
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    // Kruskal: take the cheapest road first, skip it if it makes a cycle.
    // Returns the total cable length.
    public static double kruskal(Graph g, boolean showSteps) {
        // Collect every road once (from the smaller index to the bigger index).
        int total = g.roadCount();
        int[] from = new int[total];
        int[] to = new int[total];
        double[] length = new double[total];
        int count = 0;
        MinHeap heap = new MinHeap();
        for (int u = 0; u < g.slots(); u++) {
            if (!g.isActive(u)) {
                continue;
            }
            for (Graph.Edge e = g.first(u); e != null; e = e.next) {
                if (u < e.to) {
                    from[count] = u;
                    to[count] = e.to;
                    length[count] = e.weight;
                    heap.insert(new MinHeap.Item(count, -1, e.weight));
                    count++;
                }
            }
        }

        DisjointSet sets = new DisjointSet(g.slots());
        int[] chosen = new int[count];
        int chosenCount = 0;
        double sum = 0;
        System.out.println("\n===== KRUSKAL'S ALGORITHM =====");
        while (!heap.isEmpty()) {
            int r = heap.extractMin().id;
            String road = g.name(from[r]) + " - " + g.name(to[r]) + " (" + Graph.km(length[r]) + " km)";
            if (sets.union(from[r], to[r])) {
                chosen[chosenCount++] = r;
                sum += length[r];
                if (showSteps) {
                    System.out.println("ACCEPTED : " + road + "  -> joins two separate groups");
                }
            } else if (showSteps) {
                System.out.println("REJECTED : " + road + "  -> both ends are already connected (cycle)");
            }
        }
        System.out.println("\nRoads selected by Kruskal:");
        for (int i = 0; i < chosenCount; i++) {
            int r = chosen[i];
            System.out.println("  " + g.name(from[r]) + " - " + g.name(to[r]) + " (" + Graph.km(length[r]) + " km)");
        }
        System.out.println("Roads selected : " + chosenCount);
        System.out.println("Total cable    : " + Graph.km(sum) + " km");
        if (chosenCount < g.locationCount() - 1) {
            System.out.println("Note: the city is not connected, so this is a spanning forest (one tree per area).");
        }
        return sum;
    }

    // Prim: grow one tree from the start location using a Min-Heap.
    // Returns the total cable length.
    public static double prim(Graph g, int start) {
        boolean[] inTree = new boolean[g.slots()];
        MinHeap heap = new MinHeap();
        heap.insert(new MinHeap.Item(start, -1, 0));
        double sum = 0;
        int reached = 0;
        System.out.println("\n===== PRIM'S ALGORITHM (start: " + g.name(start) + ") =====");
        System.out.println("Roads selected by Prim, in the order they are added:");
        while (!heap.isEmpty()) {
            MinHeap.Item item = heap.extractMin();
            int v = item.id;
            if (inTree[v]) {
                continue;
            }
            inTree[v] = true;
            reached++;
            if (item.from >= 0) {
                sum += item.key;
                System.out.println("  " + g.name(item.from) + " - " + g.name(v) + " (" + Graph.km(item.key) + " km)");
            }
            for (Graph.Edge e = g.first(v); e != null; e = e.next) {
                if (!inTree[e.to]) {
                    heap.insert(new MinHeap.Item(e.to, v, e.weight));
                }
            }
        }
        System.out.println("Roads selected : " + (reached - 1));
        System.out.println("Total cable    : " + Graph.km(sum) + " km");
        if (reached < g.locationCount()) {
            System.out.println("Note: the city is not connected. Prim only reached " + reached + " of "
                    + g.locationCount() + " locations (the area of the start location).");
        }
        return sum;
    }

    private static void compare(City city) {
        Graph g = city.getGraph();
        if (g.locationCount() == 0) {
            System.out.println("The city has no locations.");
            return;
        }
        int start = Input.askLocation(city, "Start location for Prim (central office)");
        if (start < 0) {
            System.out.println("Cancelled.");
            return;
        }
        double k = kruskal(g, false);
        double p = prim(g, start);
        System.out.println("\n===== COMPARISON =====");
        System.out.println("Kruskal total : " + Graph.km(k) + " km");
        System.out.println("Prim total    : " + Graph.km(p) + " km");
        if (Math.abs(k - p) < 1e-9) {
            System.out.println("Both totals are the same.");
        } else {
            System.out.println("The totals are different because the city is not connected.");
        }
    }
}
