package citylink;

import java.util.Arrays;

// Our own Min-Heap. The item with the smallest key is always on top.
// Used by Prim, Kruskal and Dijkstra.
public class MinHeap {

    public static class Item {
        public int id;       // vertex number (or road number in Kruskal)
        public int from;     // where we came from (used by Prim and Dijkstra)
        public double key;   // the value the heap sorts by

        public Item(int id, int from, double key) {
            this.id = id;
            this.from = from;
            this.key = key;
        }
    }

    private Item[] data = new Item[32];
    private int size = 0;

    public boolean isEmpty() {
        return size == 0;
    }

    public void insert(Item item) {
        if (size == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
        data[size] = item;
        moveUp(size);
        size++;
    }

    // Remove and return the item with the smallest key.
    public Item extractMin() {
        Item smallest = data[0];
        size--;
        data[0] = data[size];
        data[size] = null;
        if (size > 0) {
            moveDown(0);
        }
        return smallest;
    }

    private void moveUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (data[i].key < data[parent].key) {
                swap(i, parent);
                i = parent;
            } else {
                break;
            }
        }
    }

    private void moveDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int smallest = i;
            if (left < size && data[left].key < data[smallest].key) {
                smallest = left;
            }
            if (right < size && data[right].key < data[smallest].key) {
                smallest = right;
            }
            if (smallest == i) {
                return;
            }
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int a, int b) {
        Item temp = data[a];
        data[a] = data[b];
        data[b] = temp;
    }
}
