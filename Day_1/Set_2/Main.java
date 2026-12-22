import java.nio.file.*;
import java.time.*;
import java.util.*;

// SET 2: RETAIL BANKING TRANSACTION REVIEW
public class Main {

    // one row of transactions.csv
    static class Txn {
        int id;
        String account;
        double amount;
        String merchant;
        String postedAt;

        Txn(int id, String account, double amount, String merchant, String postedAt) {
            this.id = id;
            this.account = account;
            this.amount = amount;
            this.merchant = merchant;
            this.postedAt = postedAt;
        }
    }

    public static void main(String[] args) throws Exception {
        List<String> lines = Files.readAllLines(Path.of("Set_2/data/transactions.csv"));
        Txn[] txns = new Txn[lines.size() - 1];
        for (int i = 0; i < txns.length; i++) {
            String[] p = lines.get(i + 1).split(",");
            txns[i] = new Txn(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]), p[3], p[4]);
        }
        System.out.println("SET 2 - Transactions loaded: " + txns.length);

        task1(txns);
        task2(txns);
        task3(txns);
        task4();
        task5(txns);
    }

    // ===== TASK 1: count comparisons (the file is sorted by ID) =====
    static int linearCount(Txn[] a, int id) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            count++;
            if (a[i].id == id) break;
        }
        return count;
    }

    static int binaryCount(Txn[] a, int id) {
        int low = 0;
        int high = a.length - 1;
        int count = 0;
        while (low <= high) {
            int mid = (low + high) / 2;
            count++;
            if (a[mid].id == id) break;
            if (a[mid].id < id) low = mid + 1;
            else high = mid - 1;
        }
        return count;
    }

    static void task1(Txn[] a) {
        System.out.println("\n--- Task 1: Number of comparisons ---");
        int middle = (a.length - 1) / 2;
        int missing = a[a.length - 1].id + 1;           // an ID that is not in the file

        // average = search every ID once and divide the total
        long binaryTotal = 0;
        long linearTotal = 0;
        for (int i = 0; i < a.length; i++) {
            binaryTotal += binaryCount(a, a[i].id);
            linearTotal += i + 1;                       // linear search needs i+1 checks
        }

        System.out.println("Binary: best " + binaryCount(a, a[middle].id)
                + ", average " + (double) binaryTotal / a.length
                + ", worst " + binaryCount(a, missing));
        System.out.println("Linear: best " + linearCount(a, a[0].id)
                + ", average " + (double) linearTotal / a.length
                + ", worst " + linearCount(a, missing));
    }

    // ===== TASK 2: sort by posting date =====
    static void insertionSort(Txn[] a) {
        for (int i = 1; i < a.length; i++) {
            Txn current = a[i];
            int j = i - 1;
            // move only LATER dates, so equal dates keep their order (stable)
            while (j >= 0 && a[j].postedAt.compareTo(current.postedAt) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = current;
        }
    }

    static void mergeSort(Txn[] a, int low, int high) {
        if (low >= high) return;
        int mid = (low + high) / 2;
        mergeSort(a, low, mid);
        mergeSort(a, mid + 1, high);

        Txn[] temp = new Txn[high - low + 1];
        int i = low;
        int j = mid + 1;
        int k = 0;
        while (i <= mid && j <= high) {
            // when dates are equal, take the left one first (stable)
            if (a[i].postedAt.compareTo(a[j].postedAt) <= 0) temp[k++] = a[i++];
            else temp[k++] = a[j++];
        }
        while (i <= mid) temp[k++] = a[i++];
        while (j <= high) temp[k++] = a[j++];
        for (k = 0; k < temp.length; k++) a[low + k] = temp[k];
    }

    static void print(Txn[] a) {
        for (Txn t : a) {
            System.out.println("  " + t.id + " " + t.postedAt + " " + t.merchant + " " + t.amount);
        }
    }

    static void task2(Txn[] txns) {
        System.out.println("\n--- Task 2: Statement of account A1 ---");
        List<Txn> list = new ArrayList<>();
        for (Txn t : txns) {
            if (t.account.equals("A1")) list.add(t);
        }
        Collections.shuffle(list, new Random(5));       // mix first, then sort
        Txn[] first = list.toArray(new Txn[0]);
        Txn[] second = first.clone();

        insertionSort(first);
        System.out.println("Insertion sort:");
        print(first);
        mergeSort(second, 0, second.length - 1);
        System.out.println("Merge sort:");
        print(second);

        // two transactions with the same time
        Txn[] same = {
            new Txn(1, "A1", 1000, "Deposit", "2026-12-20T10:00:00"),
            new Txn(2, "A1", 800, "Withdrawal", "2026-12-20T10:00:00"),
            new Txn(3, "A1", 50, "Fee", "2026-12-20T09:00:00")
        };
        Txn[] same2 = same.clone();
        System.out.println("Stability, insertion sort (1 stays before 2):");
        insertionSort(same);
        print(same);
        System.out.println("Stability, merge sort (1 stays before 2):");
        mergeSort(same2, 0, same2.length - 1);
        print(same2);
        System.out.println("This matters: withdrawal before deposit could show a negative balance.");
    }

    // ===== TASK 3: same account, amount, merchant within 60 seconds =====
    static void task3(Txn[] txns) {
        System.out.println("\n--- Task 3: Duplicate postings ---");
        // key = account,amount,merchant   value = times already seen for that key
        HashMap<String, ArrayList<Long>> map = new HashMap<>();
        int count = 0;
        for (Txn t : txns) {
            String key = t.account + "," + t.amount + "," + t.merchant;
            long seconds = LocalDateTime.parse(t.postedAt).toEpochSecond(ZoneOffset.UTC);
            if (!map.containsKey(key)) {
                map.put(key, new ArrayList<>());
            }
            for (long old : map.get(key)) {
                if (Math.abs(seconds - old) <= 60) {
                    count++;
                    break;
                }
            }
            map.get(key).add(seconds);
        }
        System.out.println("Duplicates found: " + count);
        System.out.println("HashMap is used because it finds the matching key directly.");
    }

    // ===== TASK 4: own Queue and Stack, no library collections =====
    static class Queue {
        int[] items = new int[10];
        int front = 0;
        int rear = 0;

        void add(int value) {
            if (rear == items.length) System.out.println("Queue is full");
            else items[rear++] = value;
        }

        int remove() {
            if (front == rear) return -1;       // empty
            return items[front++];
        }
    }

    static class Stack {
        double[] items = new double[10];
        int top = 0;

        void push(double value) {
            if (top == items.length) System.out.println("Stack is full");
            else items[top++] = value;
        }

        double pop() {
            if (top == 0) return 0;             // nothing to reverse
            return items[--top];
        }
    }

    static void task4() {
        System.out.println("\n--- Task 4: Queue and Stack ---");
        Queue review = new Queue();
        review.add(20001);
        review.add(20002);
        System.out.println("Manual review order: " + review.remove() + " then " + review.remove());

        double balance = 5000;
        Stack adjustments = new Stack();
        balance = balance + 200;
        adjustments.push(200);
        balance = balance - 50;
        adjustments.push(-50);
        System.out.println("Balance after adjustments: " + balance);
        balance = balance - adjustments.pop();
        System.out.println("Balance after reversing the last one: " + balance);
    }

    // ===== TASK 5: divide and conquer =====
    static double findMax(Txn[] a, int low, int high) {
        if (low == high) return a[low].amount;          // only one item
        int mid = (low + high) / 2;
        double left = findMax(a, low, mid);
        double right = findMax(a, mid + 1, high);
        return Math.max(left, right);
    }

    static double findMin(Txn[] a, int low, int high) {
        if (low == high) return a[low].amount;
        int mid = (low + high) / 2;
        double left = findMin(a, low, mid);
        double right = findMin(a, mid + 1, high);
        return Math.min(left, right);
    }

    static void task5(Txn[] a) {
        System.out.println("\n--- Task 5: Highest and lowest amount ---");
        System.out.println("Divide and conquer: highest " + findMax(a, 0, a.length - 1)
                + ", lowest " + findMin(a, 0, a.length - 1));

        // brute force: check every item once
        double max = a[0].amount;
        double min = a[0].amount;
        for (Txn t : a) {
            if (t.amount > max) max = t.amount;
            if (t.amount < min) min = t.amount;
        }
        System.out.println("Brute force: highest " + max + ", lowest " + min);
        System.out.println("Both are O(n). The simple loop has no recursion cost.");
    }
}
