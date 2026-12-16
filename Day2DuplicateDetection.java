import java.util.HashSet;
import java.util.Set;

public class Day2DuplicateDetection {
    public static void main(String[] args) {
        int[] learnerIds = {101, 104, 102, 101, 105, 104};
        Set<Integer> seenIds = new HashSet<>();
        Set<Integer> duplicateIds = new HashSet<>();

        for (int learnerId : learnerIds) {
            if (!seenIds.add(learnerId)) {
                duplicateIds.add(learnerId);
            }
        }

        if (duplicateIds.isEmpty()) {
            System.out.println("No duplicate learner IDs found");
        } else {
            System.out.println("Duplicate learner IDs: " + duplicateIds);
        }
    }
}
