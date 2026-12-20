package citylink;

import java.util.Arrays;

// Our own stack of int values (last in, first out). Used by DFS and by path printing.
public class IntStack {
    private int[] data = new int[16];
    private int top = 0;

    public void push(int value) {
        if (top == data.length) {
            data = Arrays.copyOf(data, data.length * 2);
        }
        data[top++] = value;
    }

    public int pop() {
        return data[--top];
    }

    public boolean isEmpty() {
        return top == 0;
    }
}
