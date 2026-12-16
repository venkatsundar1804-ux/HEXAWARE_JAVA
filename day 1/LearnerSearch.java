public class LearnerSearch {
    public static void main(String[] args) {
        int[] regNo = {101, 102, 103, 104, 105};
        String[] names = {
            "Venkat", "Ashok", "Raja", "Kumar", "Mani"
        };

        int target = 103;
        boolean found = false;

        for (int i = 0; i < regNo.length; i++) {
            if (regNo[i] == target) {
                System.out.println("Learner Found!");
                System.out.println("Register Number: " + regNo[i]);
                System.out.println("Name: " + names[i]);
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("Learner Not Found");
        }
    }
}
