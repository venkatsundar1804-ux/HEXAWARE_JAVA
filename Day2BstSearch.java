public class Day2BstSearch {
    private static class Node {
        int learnerId;
        Node left;
        Node right;

        Node(int learnerId) {
            this.learnerId = learnerId;
        }
    }

    private static Node insert(Node root, int learnerId) {
        if (root == null) {
            return new Node(learnerId);
        }
        if (learnerId < root.learnerId) {
            root.left = insert(root.left, learnerId);
        } else if (learnerId > root.learnerId) {
            root.right = insert(root.right, learnerId);
        }
        return root;
    }

    private static boolean search(Node root, int learnerId) {
        if (root == null) {
            return false;
        }
        if (root.learnerId == learnerId) {
            return true;
        }
        return learnerId < root.learnerId
                ? search(root.left, learnerId)
                : search(root.right, learnerId);
    }

    public static void main(String[] args) {
        int[] learnerIds = {105, 102, 108, 101, 103, 107, 110};
        Node root = null;
        for (int learnerId : learnerIds) {
            root = insert(root, learnerId);
        }

        int targetId = 103;
        System.out.println(search(root, targetId)
                ? "Learner ID " + targetId + " found"
                : "Learner ID " + targetId + " not found");
    }
}
