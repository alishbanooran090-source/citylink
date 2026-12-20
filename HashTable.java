package citylink;

// Our own hash table. Key = location name, value = Location object.
// Collisions are handled with separate chaining (a linked list in each bucket).
public class HashTable {

    // One entry inside a bucket's chain.
    private static class Node {
        Location value;
        Node next;

        Node(Location value) {
            this.value = value;
        }
    }

    private final Node[] buckets;
    private final int capacity;
    private int size;

    public HashTable(int capacity) {
        this.capacity = capacity;
        this.buckets = new Node[capacity];
        this.size = 0;
    }

    // Our own hash function for strings (not case sensitive).
    public int hash(String key) {
        String text = key.toLowerCase();
        int h = 7;
        for (int i = 0; i < text.length(); i++) {
            h = (h * 31 + text.charAt(i)) % 100003;
        }
        return h % capacity;
    }

    // Add a location. Returns false if the name already exists.
    public boolean put(Location location) {
        if (get(location.getName()) != null) {
            return false;
        }
        int slot = hash(location.getName());
        Node newNode = new Node(location);
        if (buckets[slot] == null) {
            buckets[slot] = newNode;
        } else {
            Node current = buckets[slot];
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
        return true;
    }

    // Find a location by name. Returns null if it is not there.
    public Location get(String key) {
        Node current = buckets[hash(key)];
        while (current != null) {
            if (current.value.getName().equalsIgnoreCase(key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    // Delete a location by name. Returns false if it was not found.
    public boolean remove(String key) {
        int slot = hash(key);
        Node previous = null;
        Node current = buckets[slot];
        while (current != null) {
            if (current.value.getName().equalsIgnoreCase(key)) {
                if (previous == null) {
                    buckets[slot] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }
        return false;
    }

    public int size() {
        return size;
    }

    // Show every bucket, the number of collisions and the load factor.
    public void display() {
        System.out.println("\n----- HASH TABLE (" + capacity + " buckets) -----");
        int collisions = 0;
        int usedBuckets = 0;
        for (int i = 0; i < capacity; i++) {
            System.out.printf("Bucket %2d : ", i);
            Node current = buckets[i];
            if (current == null) {
                System.out.println("(empty)");
                continue;
            }
            usedBuckets++;
            int chainLength = 0;
            while (current != null) {
                if (chainLength > 0) {
                    System.out.print(" -> ");
                }
                System.out.print(current.value.getName() + " [" + current.value.getType() + "]");
                chainLength++;
                current = current.next;
            }
            collisions += chainLength - 1;
            System.out.println();
        }
        System.out.println("-------------------------------------");
        System.out.println("Locations stored : " + size);
        System.out.println("Buckets used     : " + usedBuckets + " of " + capacity);
        System.out.println("Collisions       : " + collisions);
        System.out.printf("Load factor      : %d / %d = %.2f%n", size, capacity, (double) size / capacity);
    }
}
