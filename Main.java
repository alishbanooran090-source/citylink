package citylink;

import java.io.File;

// CityLink - Smart City Network Planner
// Lab Mini Project, Data Structures Lab (CS 216L)
// Author: Alishba Noor
public class Main {

    public static void main(String[] args) {
        City city = new City();
        System.out.println("=====================================================");
        System.out.println("   CityLink - Smart City Network Planner");
        System.out.println("=====================================================");

        if (!loadCity(city)) {
            System.out.println("Program ended because no city was loaded.");
            return;
        }

        int choice;
        do {
            System.out.println("\n===== CITYLINK MAIN MENU =====");
            System.out.println("1. Location Directory     (Hashing)");
            System.out.println("2. City Map               (Graph Representation)");
            System.out.println("3. Network Check          (BFS and DFS)");
            System.out.println("4. Fibre Network Planner  (Kruskal and Prim)");
            System.out.println("5. Emergency Dispatch     (Dijkstra)");
            System.out.println("6. Fire Station Planner   (Floyd-Warshall)");
            System.out.println("0. Exit");
            choice = Input.readInt("Enter choice: ", 0, 6);
            switch (choice) {
                case 1:
                    Module1Directory.run(city);
                    break;
                case 2:
                    Module2CityMap.run(city);
                    break;
                case 3:
                    Module3NetworkCheck.run(city);
                    break;
                case 4:
                    Module4FibrePlanner.run(city);
                    break;
                case 5:
                    Module5Emergency.run(city);
                    break;
                case 6:
                    Module6FireStation.run(city);
                    break;
                default:
                    break;
            }
        } while (choice != 0);
        System.out.println("Thank you for using CityLink!");
    }

    // Load data/city.txt. If it is not found, ask the user for the file path.
    private static boolean loadCity(City city) {
        String[] places = {"data/city.txt", "city.txt", "../data/city.txt"};
        for (String path : places) {
            if (new File(path).exists()) {
                return CityLoader.load(path, city);
            }
        }
        while (true) {
            String path = Input.readLine("city.txt was not found. Enter the file path (or 0 to exit): ");
            if (Input.hasEnded() || path.equals("0")) {
                return false;
            }
            if (new File(path).exists()) {
                return CityLoader.load(path, city);
            }
            System.out.println("That file does not exist.");
        }
    }
}
