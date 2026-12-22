import java.nio.file.*;
import java.util.*;

// SET 1: RETAIL ORDER DESK
public class Main {

    // one row of orders.csv
    static class Order {
        int orderId;
        String customerId;
        double amount;
        String createdAt;
    }

    public static void main(String[] args) throws Exception {
        // load the file (line 0 is the heading, so we skip it)
        List<String> lines = Files.readAllLines(Path.of("Set_1/data/orders.csv"));
        Order[] orders = new Order[lines.size() - 1];
        for (int i = 0; i < orders.length; i++) {
            String[] part = lines.get(i + 1).split(",");
            orders[i] = new Order();
            orders[i].orderId = Integer.parseInt(part[0]);
            orders[i].customerId = part[1];
            orders[i].amount = Double.parseDouble(part[2]);
            orders[i].createdAt = part[3];
        }
        System.out.println("SET 1 - Orders loaded: " + orders.length);

        task1(orders);
        task2(orders);
        task3(orders);
        task4();
        task5();
    }

    // ===== TASK 1: linear search and binary search =====
    static int linearSearch(Order[] orders, int id) {
        for (int i = 0; i < orders.length; i++) {
            if (orders[i].orderId == id) {
                return i;                       // found at position i
            }
        }
        return -1;                              // not found
    }

    // the file is already sorted by orderId, so binary search works
    static int binarySearch(Order[] orders, int id) {
        int low = 0;
        int high = orders.length - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (orders[mid].orderId == id) {
                return mid;
            } else if (orders[mid].orderId < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    static void task1(Order[] orders) {
        System.out.println("\n--- Task 1: Searching ---");
        int position = binarySearch(orders, 35000);
        System.out.println("Order 35000 amount: " + orders[position].amount);

        // search 1000 different orders and measure the time
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            linearSearch(orders, orders[i * 50].orderId);
        }
        long linearTime = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            binarySearch(orders, orders[i * 50].orderId);
        }
        long binaryTime = System.nanoTime() - start;

        System.out.println("Linear search time (ms): " + linearTime / 1000000.0);
        System.out.println("Binary search time (ms): " + binaryTime / 1000000.0);
        System.out.println("Binary is faster because it removes half of the list at every step.");
    }

    // ===== TASK 2: sort by amount, highest first =====
    static void bubbleSort(Order[] a, boolean showPasses) {
        for (int pass = 0; pass < a.length - 1; pass++) {
            for (int j = 0; j < a.length - 1 - pass; j++) {
                if (a[j].amount < a[j + 1].amount) {
                    Order temp = a[j];          // swap
                    a[j] = a[j + 1];
                    a[j + 1] = temp;
                }
            }
            if (showPasses && pass < 3) {
                System.out.print("Pass " + (pass + 1) + ":");
                for (Order o : a) {
                    System.out.print(" " + (int) o.amount);
                }
                System.out.println();
            }
        }
    }

    // sorts positions from low to high
    static void mergeSort(Order[] a, int low, int high) {
        if (low >= high) {
            return;
        }
        int mid = (low + high) / 2;
        mergeSort(a, low, mid);                 // sort left half
        mergeSort(a, mid + 1, high);            // sort right half

        Order[] temp = new Order[high - low + 1];
        int i = low;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= high) {         // pick the bigger amount first
            if (a[i].amount >= a[j].amount) {
                temp[k++] = a[i++];
            } else {
                temp[k++] = a[j++];
            }
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= high) temp[k++] = a[j++];
        for (k = 0; k < temp.length; k++) {
            a[low + k] = temp[k];
        }
    }

    static void task2(Order[] orders) {
        System.out.println("\n--- Task 2: Sorting 10,000 orders ---");
        Order[] first = Arrays.copyOf(orders, 10000);
        // the file amounts are already in order, so mix them first
        Collections.shuffle(Arrays.asList(first), new Random(42));
        Order[] second = first.clone();
        Order[] third = first.clone();

        long start = System.nanoTime();
        bubbleSort(first, false);
        System.out.println("Bubble sort time (ms): " + (System.nanoTime() - start) / 1000000.0);

        start = System.nanoTime();
        mergeSort(second, 0, second.length - 1);
        System.out.println("Merge sort time (ms): " + (System.nanoTime() - start) / 1000000.0);

        start = System.nanoTime();
        Arrays.sort(third, (x, y) -> Double.compare(y.amount, x.amount));   // built-in, highest first
        System.out.println("Built-in sort time (ms): " + (System.nanoTime() - start) / 1000000.0);

        System.out.println("Highest amount: " + first[0].amount + ", " + second[0].amount + ", " + third[0].amount);

        // small example for the paper trace
        int[] values = {20, 60, 10, 80, 40, 90, 30, 70};
        Order[] small = new Order[values.length];
        for (int i = 0; i < values.length; i++) {
            small[i] = new Order();
            small[i].amount = values[i];
        }
        System.out.println("Bubble sort trace of 20 60 10 80 40 90 30 70");
        bubbleSort(small, true);
    }

    // ===== TASK 3: duplicate orders using a HashSet =====
    static void task3(Order[] orders) {
        System.out.println("\n--- Task 3: Duplicate orders ---");
        HashSet<String> seen = new HashSet<>();
        int count = 0;
        for (Order o : orders) {
            String minute = o.createdAt.substring(0, 16);       // cut off the seconds
            String key = o.customerId + "," + o.amount + "," + minute;
            if (seen.contains(key)) {
                count++;
            } else {
                seen.add(key);
            }
        }
        System.out.println("Duplicates found: " + count);
        System.out.println("Time O(n), Space O(n)");
    }

    // ===== TASK 4: our own Stack and Queue =====
    static class Stack {
        double[] items = new double[10];
        int top = 0;

        void push(double value) {
            if (top == items.length) {
                System.out.println("Stack is full");
            } else {
                items[top++] = value;
            }
        }

        double pop() {
            if (top == 0) return -1;            // empty
            return items[--top];                // last in, first out
        }
    }

    static class Queue {
        int[] items = new int[10];
        int front = 0;
        int rear = 0;

        void add(int value) {
            if (rear == items.length) {
                System.out.println("Queue is full");
            } else {
                items[rear++] = value;
            }
        }

        int remove() {
            if (front == rear) return -1;       // empty
            return items[front++];              // first in, first out
        }
    }

    static void task4() {
        System.out.println("\n--- Task 4: Stack and Queue ---");
        double amount = 500;
        Stack undo = new Stack();
        undo.push(amount);                      // remember old amount
        amount = 650;
        System.out.println("Edited amount: " + amount);
        System.out.println("After undo (own stack): " + undo.pop());

        Queue dispatch = new Queue();
        dispatch.add(101);
        dispatch.add(102);
        System.out.println("Dispatched (own queue): " + dispatch.remove() + " then " + dispatch.remove());

        // the same using Java's built-in ArrayDeque
        ArrayDeque<Double> builtStack = new ArrayDeque<>();
        builtStack.push(500.0);
        System.out.println("After undo (built-in): " + builtStack.pop());

        ArrayDeque<Integer> builtQueue = new ArrayDeque<>();
        builtQueue.add(101);
        builtQueue.add(102);
        System.out.println("Dispatched (built-in): " + builtQueue.remove() + " then " + builtQueue.remove());
        System.out.println("Compare: same output; built-in grows automatically, ours has a fixed size.");
    }

    // ===== TASK 5: minimum notes/coins =====
    static int greedy(int amount, int[] coins) {    // coins are listed biggest first
        int count = 0;
        for (int coin : coins) {
            while (amount >= coin) {
                amount = amount - coin;
                count++;
            }
        }
        return count;
    }

    static int dynamicProgramming(int amount, int[] coins) {
        int[] best = new int[amount + 1];           // best[i] = fewest coins for amount i
        for (int i = 1; i <= amount; i++) {
            best[i] = 1000000;                      // start with a very big number
            for (int coin : coins) {
                if (coin <= i && best[i - coin] + 1 < best[i]) {
                    best[i] = best[i - coin] + 1;
                }
            }
        }
        return best[amount];
    }

    static void task5() {
        System.out.println("\n--- Task 5: Refund ---");
        int[] notes = {500, 200, 100, 50, 20, 10, 5, 2, 1};
        System.out.println("Refund 786, greedy: " + greedy(786, notes));

        int[] coins = {4, 3, 1};
        System.out.println("Coins 4,3,1 amount 6, greedy: " + greedy(6, coins) + " (not the best)");
        System.out.println("Coins 4,3,1 amount 6, dynamic programming: " + dynamicProgramming(6, coins));
    }
}
