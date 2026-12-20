package citylink;

import java.util.Arrays;

// The city map. Roads are two-way, so every road is stored in both directions.
// The graph keeps BOTH an adjacency list and an adjacency matrix.
public class Graph {

    // One road in an adjacency list (linked list node).
    public static class Edge {
        public int to;
        public double weight;
        public Edge next;

        Edge(int to, double weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private Location[] locations = new Location[16];
    private boolean[] active = new boolean[16];
    private Edge[] head = new Edge[16];          // adjacency list
    private double[][] matrix = new double[16][16]; // adjacency matrix (0 = no road)
    private int slots = 0;        // how many index numbers have been used
    private int activeCount = 0;  // how many locations are really in the city
    private int roadCount = 0;

    // Make the arrays bigger when they are full.
    private void grow() {
        int newSize = locations.length * 2;
        locations = Arrays.copyOf(locations, newSize);
        active = Arrays.copyOf(active, newSize);
        head = Arrays.copyOf(head, newSize);
        double[][] bigger = new double[newSize][newSize];
        for (int i = 0; i < slots; i++) {
            System.arraycopy(matrix[i], 0, bigger[i], 0, slots);
        }
        matrix = bigger;
    }

    public Location addVertex(String name, char type) {
        if (slots == locations.length) {
            grow();
        }
        Location location = new Location(name, type, slots);
        locations[slots] = location;
        active[slots] = true;
        head[slots] = null;
        slots++;
        activeCount++;
        return location;
    }

    // Delete a location and every road that touches it.
    public void removeVertex(int index) {
        while (head[index] != null) {
            removeRoad(index, head[index].to);
        }
        active[index] = false;
        activeCount--;
    }

    public boolean addRoad(int a, int b, double length) {
        if (!isActive(a) || !isActive(b) || a == b || length <= 0 || hasRoad(a, b)) {
            return false;
        }
        appendEdge(a, b, length);
        appendEdge(b, a, length);
        matrix[a][b] = length;
        matrix[b][a] = length;
        roadCount++;
        return true;
    }

    private void appendEdge(int from, int to, double length) {
        Edge newEdge = new Edge(to, length);
        if (head[from] == null) {
            head[from] = newEdge;
        } else {
            Edge current = head[from];
            while (current.next != null) {
                current = current.next;
            }
            current.next = newEdge;
        }
    }

    public boolean removeRoad(int a, int b) {
        if (!hasRoad(a, b)) {
            return false;
        }
        unlink(a, b);
        unlink(b, a);
        matrix[a][b] = 0;
        matrix[b][a] = 0;
        roadCount--;
        return true;
    }

    private void unlink(int from, int to) {
        Edge previous = null;
        Edge current = head[from];
        while (current != null) {
            if (current.to == to) {
                if (previous == null) {
                    head[from] = current.next;
                } else {
                    previous.next = current.next;
                }
                return;
            }
            previous = current;
            current = current.next;
        }
    }

    public boolean hasRoad(int a, int b) {
        if (a < 0 || b < 0 || a >= slots || b >= slots) {
            return false;
        }
        return matrix[a][b] > 0;
    }

    public double roadLength(int a, int b) { return matrix[a][b]; }
    public int slots() { return slots; }
    public int locationCount() { return activeCount; }
    public int roadCount() { return roadCount; }
    public boolean isActive(int i) { return i >= 0 && i < slots && active[i]; }
    public Location location(int i) { return locations[i]; }
    public String name(int i) { return locations[i].getName(); }
    public boolean isHospital(int i) { return locations[i].isHospital(); }
    public Edge first(int i) { return head[i]; }

    // Number of roads at a location.
    public int degree(int i) {
        int count = 0;
        for (Edge e = head[i]; e != null; e = e.next) {
            count++;
        }
        return count;
    }

    // Neighbours of a location, in the order the roads were added.
    public int[] neighbours(int i) {
        int[] result = new int[degree(i)];
        int k = 0;
        for (Edge e = head[i]; e != null; e = e.next) {
            result[k++] = e.to;
        }
        return result;
    }

    // Write a distance nicely: 2.1 or 2.25
    public static String km(double d) {
        double rounded = Math.round(d * 10) / 10.0;
        if (Math.abs(rounded - d) < 1e-9) {
            return String.format("%.1f", d);
        }
        return String.format("%.2f", d);
    }
}
