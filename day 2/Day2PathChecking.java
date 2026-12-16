import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class Day2PathChecking {
    private static void addEdge(Map<String, List<String>> graph, String first, String second) {
        graph.computeIfAbsent(first, key -> new ArrayList<>()).add(second);
        graph.computeIfAbsent(second, key -> new ArrayList<>()).add(first);
    }

    private static boolean hasPath(Map<String, List<String>> graph, String start, String target) {
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.remove();
            if (current.equals(target)) {
                return true;
            }
            for (String neighbor : graph.getOrDefault(current, List.of())) {
                if (visited.add(neighbor)) {
                    queue.add(neighbor);
                }
            }
        }
        return false;
    }

    public static void main(String[] args) {
        Map<String, List<String>> learnerCourses = new HashMap<>();
        addEdge(learnerCourses, "Learner-101", "Java");
        addEdge(learnerCourses, "Java", "Trainer-Asha");
        addEdge(learnerCourses, "Trainer-Asha", "Python");
        addEdge(learnerCourses, "Python", "Learner-102");

        String start = "Learner-101";
        String target = "Learner-102";
        System.out.println(hasPath(learnerCourses, start, target)
                ? "Path exists between " + start + " and " + target
                : "No path exists between " + start + " and " + target);
    }
}
