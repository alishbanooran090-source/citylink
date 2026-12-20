package citylink;

// Our own queue of int values (first in, first out). Used by BFS.
public class IntQueue {
    private int[] data = new int[16];
    private int front = 0;
    private int count = 0;

    public void enqueue(int value) {
        if (count == data.length) {
            int[] bigger = new int[data.length * 2];
            for (int i = 0; i < count; i++) {
                bigger[i] = data[(front + i) % data.length];
            }
            data = bigger;
            front = 0;
        }
        data[(front + count) % data.length] = value;
        count++;
    }

    public int dequeue() {
        int value = data[front];
        front = (front + 1) % data.length;
        count--;
        return value;
    }

    public boolean isEmpty() {
        return count == 0;
    }
}
