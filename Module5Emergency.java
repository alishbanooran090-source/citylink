package citylink;

// Module 5: Emergency Dispatch (Dijkstra)
public class Module5Emergency {

    private static final double INF = Double.POSITIVE_INFINITY;

    public static void run(City city) {
        Graph g = city.getGraph();
        System.out.println("\n--- Module 5: Emergency Dispatch (Dijkstra) ---");
        boolean hospitalExists = false;
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i) && g.isHospital(i)) {
                hospitalExists = true;
            }
        }
        if (!hospitalExists) {
            System.out.println("There is no hospital in the city. Add one in Module 1 first.");
            return;
        }
        int emergency = Input.askLocation(city, "Emergency location");
        if (emergency < 0) {
            System.out.println("Cancelled.");
            return;
        }

        double[] dist = new double[g.slots()];
        int[] prev = new int[g.slots()];
        dijkstra(g, emergency, -1, -1, dist, prev);
        int hospital = nearestHospital(g, dist);
        if (hospital < 0) {
            System.out.println("\nNo hospital can reach " + g.name(emergency)
                    + ". This location is cut off from every hospital.");
            return;
        }
        double oldDistance = dist[hospital];
        System.out.println("\nNearest hospital : " + g.name(hospital));
        printRoute(g, prev, hospital, oldDistance);

        if (!Input.askYesNo("\nDo you want to close a road and check again?")) {
            return;
        }
        int a = Input.askLocation(city, "First location of the road to close");
        if (a < 0) {
            System.out.println("Cancelled.");
            return;
        }
        int b = Input.askLocation(city, "Second location of the road to close");
        if (b < 0) {
            System.out.println("Cancelled.");
            return;
        }
        if (!g.hasRoad(a, b)) {
            System.out.println("There is no road between these two locations.");
            return;
        }
        System.out.println("\nRoad closed for this test: " + g.name(a) + " <-> " + g.name(b));
        double[] newDist = new double[g.slots()];
        int[] newPrev = new int[g.slots()];
        dijkstra(g, emergency, a, b, newDist, newPrev);
        int newHospital = nearestHospital(g, newDist);
        if (newHospital < 0) {
            System.out.println("With this road closed, NO hospital can reach " + g.name(emergency)
                    + ". The ambulance cannot be sent.");
        } else {
            System.out.println("Nearest hospital : " + g.name(newHospital));
            printRoute(g, newPrev, newHospital, newDist[newHospital]);
            double extra = newDist[newHospital] - oldDistance;
            if (extra < 1e-9) {
                System.out.println("The closed road was not needed, so the distance is the same.");
            } else {
                System.out.println("The new route is " + Graph.km(extra) + " km longer ("
                        + Graph.km(oldDistance) + " km -> " + Graph.km(newDist[newHospital]) + " km).");
            }
        }
        System.out.println("(The road is only closed for this test. It is still open on the city map.)");
    }

    // Dijkstra with our own Min-Heap. One road (blockA - blockB) can be skipped (closed).
    public static void dijkstra(Graph g, int source, int blockA, int blockB, double[] dist, int[] prev) {
        for (int i = 0; i < dist.length; i++) {
            dist[i] = INF;
            prev[i] = -1;
        }
        dist[source] = 0;
        MinHeap heap = new MinHeap();
        heap.insert(new MinHeap.Item(source, -1, 0));
        while (!heap.isEmpty()) {
            MinHeap.Item item = heap.extractMin();
            int u = item.id;
            if (item.key > dist[u]) {
                continue; // an old, longer entry
            }
            for (Graph.Edge e = g.first(u); e != null; e = e.next) {
                boolean closed = (u == blockA && e.to == blockB) || (u == blockB && e.to == blockA);
                if (closed) {
                    continue;
                }
                double newDistance = dist[u] + e.weight;
                if (newDistance < dist[e.to]) {
                    dist[e.to] = newDistance;
                    prev[e.to] = u;
                    heap.insert(new MinHeap.Item(e.to, u, newDistance));
                }
            }
        }
    }

    private static int nearestHospital(Graph g, double[] dist) {
        int best = -1;
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i) && g.isHospital(i) && dist[i] < INF) {
                if (best < 0 || dist[i] < dist[best]) {
                    best = i;
                }
            }
        }
        return best;
    }

    // prev[] leads from the hospital back to the emergency location,
    // which is exactly the way the ambulance drives.
    private static void printRoute(Graph g, int[] prev, int hospital, double distance) {
        if (prev[hospital] == -1) {
            System.out.println("This location is itself a hospital. Distance: 0 km");
            return;
        }
        System.out.print("Ambulance route  : ");
        for (int v = hospital; v != -1; v = prev[v]) {
            System.out.print(g.name(v) + (prev[v] != -1 ? " -> " : ""));
        }
        System.out.println(" : " + Graph.km(distance) + " km");
    }
}
