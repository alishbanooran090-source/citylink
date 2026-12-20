package citylink;

// Module 1: Location Directory (Hashing)
public class Module1Directory {

    public static void run(City city) {
        int choice;
        do {
            System.out.println("\n--- Module 1: Location Directory (Hashing) ---");
            System.out.println("1. Search a location by name");
            System.out.println("2. Add a new location");
            System.out.println("3. Delete a location");
            System.out.println("4. Display the hash table");
            System.out.println("0. Back to main menu");
            choice = Input.readInt("Enter choice: ", 0, 4);
            switch (choice) {
                case 1:
                    searchLocation(city);
                    break;
                case 2:
                    addLocation(city);
                    break;
                case 3:
                    deleteLocation(city);
                    break;
                case 4:
                    city.getTable().display();
                    break;
                default:
                    break;
            }
        } while (choice != 0);
    }

    // Search by name using the hash table and show the details.
    private static void searchLocation(City city) {
        int index = Input.askLocation(city, "Enter the location name");
        if (index < 0) {
            System.out.println("Search cancelled.");
            return;
        }
        Graph g = city.getGraph();
        System.out.println("\nName        : " + g.name(index));
        System.out.println("Type        : " + g.location(index).getTypeName());
        System.out.println("Graph index : " + index);
        System.out.println("Hash bucket : " + city.getTable().hash(g.name(index)));
        System.out.println("Roads (" + g.degree(index) + "):");
        if (g.degree(index) == 0) {
            System.out.println("  This location has no roads yet.");
        }
        for (Graph.Edge e = g.first(index); e != null; e = e.next) {
            System.out.println("  " + g.name(index) + " <-> " + g.name(e.to) + "  (" + Graph.km(e.weight) + " km)");
        }
    }

    private static void addLocation(City city) {
        String name = Input.readLine("Enter the new location name (no spaces, use _): ");
        if (name.isEmpty()) {
            System.out.println("The name cannot be empty.");
            return;
        }
        if (name.contains(" ")) {
            System.out.println("The name cannot contain spaces. Use _ instead, for example Model_Town.");
            return;
        }
        if (city.find(name) >= 0) {
            System.out.println("A location with this name already exists.");
            return;
        }
        char type = ' ';
        while (type != 'H' && type != 'N') {
            String text = Input.readLine("Type - H for hospital, N for normal: ");
            if (Input.hasEnded()) {
                return;
            }
            if (text.equalsIgnoreCase("H")) {
                type = 'H';
            } else if (text.equalsIgnoreCase("N")) {
                type = 'N';
            } else {
                System.out.println("Please type H or N.");
            }
        }
        city.addLocation(name, type);
        System.out.println(name + " was added. Use Module 2 to connect it with roads.");
    }

    private static void deleteLocation(City city) {
        int index = Input.askLocation(city, "Enter the location to delete");
        if (index < 0) {
            System.out.println("Delete cancelled.");
            return;
        }
        Graph g = city.getGraph();
        String name = g.name(index);
        int roads = g.degree(index);
        if (!Input.askYesNo("Delete " + name + " and its " + roads + " road(s)?")) {
            System.out.println("Nothing was deleted.");
            return;
        }
        city.removeLocation(index);
        System.out.println(name + " and its " + roads + " road(s) were deleted.");
    }
}
