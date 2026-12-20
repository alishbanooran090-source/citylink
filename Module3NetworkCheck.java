package citylink;

import java.util.Arrays;

// Module 3: Network Check (BFS and DFS)
public class Module3NetworkCheck {

    public static void run(City city) {
        int choice;
        do {
            System.out.println("\n--- Module 3: Network Check (BFS and DFS) ---");
            System.out.println("1. BFS and DFS visiting order");
            System.out.println("2. Is the whole city connected?");
            System.out.println("3. Fewest roads between two locations");
            System.out.println("0. Back to main menu");
            choice = Input.readInt("Enter choice: ", 0, 3);
            switch (choice) {
                case 1:
                    showOrders(city);
                    break;
                case 2:
                    checkConnected(city.getGraph());
                    break;
                case 3:
                    fewestRoads(city);
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    // Breadth First Search using our own queue. Returns the visiting order.
    // parent[] is filled so that paths can be rebuilt (-2 = not reached, -1 = start).
    public static int[] bfs(Graph g, int start, int[] parent) {
        int n = g.slots();
        boolean[] seen = new boolean[n];
        int[] order = new int[n];
        int count = 0;
        if (parent != null) {
            Arrays.fill(parent, -2);
            parent[start] = -1;
        }
        IntQueue queue = new IntQueue();
        queue.enqueue(start);
        seen[start] = true;
        while (!queue.isEmpty()) {
            int u = queue.dequeue();
            order[count++] = u;
            for (Graph.Edge e = g.first(u); e != null; e = e.next) {
                if (!seen[e.to]) {
                    seen[e.to] = true;
                    if (parent != null) {
                        parent[e.to] = u;
                    }
                    queue.enqueue(e.to);
                }
            }
        }
        return Arrays.copyOf(order, count);
    }

    // Depth First Search using our own stack. Returns the visiting order.
    public static int[] dfs(Graph g, int start) {
        int n = g.slots();
        boolean[] seen = new boolean[n];
        int[] order = new int[n];
        int count = 0;
        IntStack stack = new IntStack();
        stack.push(start);
        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (seen[u]) {
                continue;
            }
            seen[u] = true;
            order[count++] = u;
            // Push neighbours in reverse so the first road is visited first.
            int[] next = g.neighbours(u);
            for (int i = next.length - 1; i >= 0; i--) {
                if (!seen[next[i]]) {
                    stack.push(next[i]);
                }
            }
        }
        return Arrays.copyOf(order, count);
    }

    // Print names with arrows, four names on each line so it is easy to read.
    private static void printOrder(Graph g, int[] order) {
        for (int i = 0; i < order.length; i++) {
            if (i > 0) {
                System.out.print(i % 4 == 0 ? " ->\n    " : " -> ");
            } else {
                System.out.print("    ");
            }
            System.out.print(g.name(order[i]));
        }
        System.out.println();
    }

    private static void showOrders(City city) {
        Graph g = city.getGraph();
        int start = Input.askLocation(city, "Start location");
        if (start < 0) {
            System.out.println("Cancelled.");
            return;
        }
        System.out.println("\nBFS order from " + g.name(start) + ":");
        printOrder(g, bfs(g, start, null));
        System.out.println("\nDFS order from " + g.name(start) + ":");
        printOrder(g, dfs(g, start));
    }

    private static void checkConnected(Graph g) {
        boolean[] done = new boolean[g.slots()];
        int areas = 0;
        int[][] groups = new int[g.slots()][];
        for (int i = 0; i < g.slots(); i++) {
            if (g.isActive(i) && !done[i]) {
                int[] group = bfs(g, i, null);
                for (int v : group) {
                    done[v] = true;
                }
                groups[areas++] = group;
            }
        }
        if (areas == 0) {
            System.out.println("The city has no locations.");
            return;
        }
        if (areas == 1) {
            System.out.println("\nYes, the whole city is connected. Every location can be reached from every other location.");
            return;
        }
        System.out.println("\nNo, the city is NOT connected. It has " + areas + " separate areas:");
        for (int k = 0; k < areas; k++) {
            System.out.println("  Area " + (k + 1) + " (" + groups[k].length + " locations):");
            for (int i = 0; i < groups[k].length; i++) {
                System.out.print(i % 4 == 0 ? "    " : ", ");
                System.out.print(g.name(groups[k][i]));
                if (i % 4 == 3 && i < groups[k].length - 1) {
                    System.out.println(",");
                }
            }
            System.out.println();
        }
    }

    // BFS finds the path with the fewest roads.
    private static void fewestRoads(City city) {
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
        if (from == to) {
            System.out.println("Both locations are the same. 0 roads are needed.");
            return;
        }
        int[] parent = new int[g.slots()];
        bfs(g, from, parent);
        if (parent[to] == -2) {
            System.out.println("There is no way to travel from " + g.name(from) + " to " + g.name(to) + ".");
            return;
        }
        // Use a stack to turn the path around (it is built from the end).
        IntStack stack = new IntStack();
        int roads = 0;
        for (int v = to; v != -1; v = parent[v]) {
            stack.push(v);
            roads++;
        }
        roads--;
        System.out.print("\nShortest path: ");
        boolean firstName = true;
        while (!stack.isEmpty()) {
            System.out.print((firstName ? "" : " -> ") + g.name(stack.pop()));
            firstName = false;
        }
        System.out.println("\nFewest roads needed: " + roads);
    }
}
