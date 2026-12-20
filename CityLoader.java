package citylink;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

// Reads city.txt and fills the hash table and the graph.
// File format:
//   line 1      : number of locations, number of roads
//   next lines  : name type   (type is H for hospital, N for normal)
//   last lines  : from to distance
public class CityLoader {

    public static boolean load(String path, City city) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = nextLine(reader);
            if (line == null) {
                System.out.println("The file is empty.");
                return false;
            }
            String[] first = line.split("\\s+");
            int locationTotal;
            int roadTotal;
            try {
                locationTotal = Integer.parseInt(first[0]);
                roadTotal = Integer.parseInt(first[1]);
            } catch (Exception e) {
                System.out.println("The first line must contain two numbers: locations and roads.");
                return false;
            }

            for (int i = 0; i < locationTotal; i++) {
                line = nextLine(reader);
                if (line == null) {
                    System.out.println("The file ended before all locations were read.");
                    break;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 2 || !isType(parts[1])) {
                    System.out.println("Skipped a bad location line: " + line);
                    continue;
                }
                char type = Character.toUpperCase(parts[1].charAt(0));
                if (!city.addLocation(parts[0], type)) {
                    System.out.println("Skipped a duplicate location: " + parts[0]);
                }
            }

            for (int i = 0; i < roadTotal; i++) {
                line = nextLine(reader);
                if (line == null) {
                    System.out.println("The file ended before all roads were read.");
                    break;
                }
                String[] parts = line.split("\\s+");
                if (parts.length < 3) {
                    System.out.println("Skipped a bad road line: " + line);
                    continue;
                }
                // The hash table turns each name into a graph index.
                int a = city.find(parts[0]);
                int b = city.find(parts[1]);
                if (a < 0 || b < 0) {
                    System.out.println("Skipped a road with an unknown location: " + line);
                    continue;
                }
                double length;
                try {
                    length = Double.parseDouble(parts[2]);
                } catch (NumberFormatException e) {
                    System.out.println("Skipped a road with a bad distance: " + line);
                    continue;
                }
                if (!city.getGraph().addRoad(a, b, length)) {
                    System.out.println("Skipped an invalid or repeated road: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read the file: " + path);
            return false;
        }
        System.out.println("City loaded: " + city.getGraph().locationCount() + " locations and "
                + city.getGraph().roadCount() + " roads.");
        return city.getGraph().locationCount() > 0;
    }

    private static boolean isType(String text) {
        return text.equalsIgnoreCase("H") || text.equalsIgnoreCase("N");
    }

    // Read the next line that is not empty.
    private static String nextLine(BufferedReader reader) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                return line;
            }
        }
        return null;
    }
}
