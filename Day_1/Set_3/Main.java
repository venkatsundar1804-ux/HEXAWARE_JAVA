import java.nio.file.*;
import java.util.*;

// SET 3: HOSPITAL APPOINTMENT DESK
public class Main {

    // one row of patients.csv (urgency 1 = most urgent)
    static class Patient {
        int id;
        String name;
        int urgency;
        String arrivalAt;
        String slotStart;
    }

    static int swaps = 0;       // counts the swaps made while sorting

    public static void main(String[] args) throws Exception {
        List<String> lines = Files.readAllLines(Path.of("Set_3/data/patients.csv"));
        Patient[] patients = new Patient[lines.size() - 1];
        for (int i = 0; i < patients.length; i++) {
            String[] part = lines.get(i + 1).split(",");
            patients[i] = new Patient();
            patients[i].id = Integer.parseInt(part[0]);
            patients[i].name = part[1];
            patients[i].urgency = Integer.parseInt(part[2]);
            patients[i].arrivalAt = part[3];
            patients[i].slotStart = part[4];
        }
        System.out.println("SET 3 - Patient records loaded: " + patients.length);

        task1(patients);
        task2(patients);
        task3(patients);
        task4();
        task5();
    }

    // ===== TASK 1: linear and binary search =====
    static int linearSearch(Patient[] a, int id) {
        for (int i = 0; i < a.length; i++) {
            if (a[i].id == id) return i;
        }
        return -1;
    }

    // the file is already sorted by patient ID
    static int binarySearch(Patient[] a, int id) {
        int low = 0;
        int high = a.length - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            if (a[mid].id == id) return mid;
            if (a[mid].id < id) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }

    static void task1(Patient[] a) {
        System.out.println("\n--- Task 1: 1,000 look-ups ---");
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) linearSearch(a, a[i * 20].id);
        System.out.println("Linear search time (ms): " + (System.nanoTime() - start) / 1000000.0);

        start = System.nanoTime();
        for (int i = 0; i < 1000; i++) binarySearch(a, a[i * 20].id);
        System.out.println("Binary search time (ms): " + (System.nanoTime() - start) / 1000000.0);
        System.out.println("Binary halves the list each step, so it needs about 15 steps only.");
    }

    // ===== TASK 2: sort by urgency, then arrival time =====
    static boolean comesBefore(Patient x, Patient y) {
        if (x.urgency != y.urgency) return x.urgency < y.urgency;
        return x.arrivalAt.compareTo(y.arrivalAt) < 0;
    }

    static void swap(Patient[] a, int i, int j) {
        if (i == j) return;             // nothing to swap
        Patient temp = a[i];
        a[i] = a[j];
        a[j] = temp;
        swaps++;
    }

    static void selectionSort(Patient[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < a.length; j++) {
                if (comesBefore(a[j], a[smallest])) smallest = j;
            }
            swap(a, i, smallest);
        }
    }

    static void quickSort(Patient[] a, int low, int high) {
        if (low >= high) return;
        Patient pivot = a[(low + high) / 2];    // middle item
        int i = low;
        int j = high;
        while (i <= j) {
            while (comesBefore(a[i], pivot)) i++;
            while (comesBefore(pivot, a[j])) j--;
            if (i <= j) {
                swap(a, i, j);
                i++;
                j--;
            }
        }
        quickSort(a, low, j);
        quickSort(a, i, high);
    }

    static void task2(Patient[] patients) {
        System.out.println("\n--- Task 2: Sorting appointments ---");
        Patient[] first = patients.clone();
        Patient[] second = patients.clone();

        swaps = 0;
        long start = System.nanoTime();
        selectionSort(first);
        System.out.println("Selection sort: swaps " + swaps + ", time (ms) " + (System.nanoTime() - start) / 1000000.0);

        swaps = 0;
        start = System.nanoTime();
        quickSort(second, 0, second.length - 1);
        System.out.println("Quick sort: swaps " + swaps + ", time (ms) " + (System.nanoTime() - start) / 1000000.0);

        System.out.println("First patient to be seen: " + second[0].name + ", urgency " + second[0].urgency);
    }

    // ===== TASK 3: same patient and same slot =====
    static void task3(Patient[] patients) {
        System.out.println("\n--- Task 3: Double bookings ---");
        HashSet<String> booked = new HashSet<>();
        int count = 0;
        for (Patient p : patients) {
            String key = p.id + "," + p.slotStart;
            if (booked.contains(key)) count++;
            else booked.add(key);
        }
        System.out.println("Double bookings found: " + count);
        System.out.println("A list scan needs about 200 million checks. HashSet needs about 20,000.");
    }

    // ===== TASK 4: own Queue and Stack =====
    static class Queue {
        int[] items = new int[10];
        int front = 0;
        int rear = 0;

        void add(int value) {
            if (rear == items.length) System.out.println("Queue is full");
            else items[rear++] = value;
        }

        int remove() {
            if (front == rear) return -1;
            return items[front++];          // first in, first out
        }
    }

    static class Stack {
        int[] items = new int[10];
        int top = 0;

        void push(int value) {
            if (top == items.length) System.out.println("Stack is full");
            else items[top++] = value;
        }

        int pop() {
            if (top == 0) return -1;
            return items[--top];            // last in, first out
        }
    }

    static void task4() {
        System.out.println("\n--- Task 4: Token line and history ---");
        Queue tokens = new Queue();
        tokens.add(1);
        tokens.add(2);
        System.out.println("Calling token " + tokens.remove() + " then " + tokens.remove());

        Stack history = new Stack();
        history.push(30001);
        history.push(30002);
        System.out.println("Last viewed patient: " + history.pop());
    }

    // ===== TASK 5: maximum appointments =====
    // picks a slot only if it starts after the last picked slot ends
    static int greedy(int[][] slots) {
        int count = 0;
        int lastEnd = 0;
        for (int[] slot : slots) {
            if (slot[0] >= lastEnd) {
                count++;
                lastEnd = slot[1];
            }
        }
        return count;
    }

    // slots must be sorted by end time
    static int dynamicProgramming(int[][] slots) {
        int[] best = new int[slots.length + 1];     // best[i] = answer for first i slots
        for (int i = 1; i <= slots.length; i++) {
            int start = slots[i - 1][0];
            int previous = i - 1;
            // skip back over slots that overlap with this one
            while (previous > 0 && slots[previous - 1][1] > start) previous--;
            int take = 1 + best[previous];
            int skip = best[i - 1];
            best[i] = Math.max(take, skip);
        }
        return best[slots.length];
    }

    static void task5() {
        System.out.println("\n--- Task 5: Maximum appointments ---");
        // {start minute, end minute}
        int[][] byEndTime = {{10, 30}, {30, 75}, {60, 90}, {90, 105}, {0, 120}, {120, 150}, {100, 180}};
        int[][] byStartTime = {{0, 120}, {10, 30}, {30, 75}, {60, 90}, {90, 105}, {100, 180}, {120, 150}};

        System.out.println("Dynamic programming: " + dynamicProgramming(byEndTime));
        System.out.println("Greedy by start time: " + greedy(byStartTime) + " (not the best)");
        System.out.println("Greedy by end time: " + greedy(byEndTime) + " (same as DP)");
    }
}
