import java.util.ArrayDeque;
import java.util.Queue;

public class Day2LevelOrderTraversal {
    private static class Node {
        int learnerId;
        Node left;
        Node right;

        Node(int learnerId) {
            this.learnerId = learnerId;
        }
    }

    private static void printLevelOrder(Node root) {
        if (root == null) {
            return;
        }

        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            int nodesAtLevel = queue.size();
            for (int i = 0; i < nodesAtLevel; i++) {
                Node current = queue.remove();
                System.out.print(current.learnerId);
                if (i < nodesAtLevel - 1) {
                    System.out.print(" ");
                }
                if (current.left != null) {
                    queue.add(current.left);
                }
                if (current.right != null) {
                    queue.add(current.right);
                }
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        Node root = new Node(105);
        root.left = new Node(102);
        root.right = new Node(108);
        root.left.left = new Node(101);
        root.left.right = new Node(103);
        root.right.left = new Node(107);
        root.right.right = new Node(110);

        printLevelOrder(root);
    }
}
