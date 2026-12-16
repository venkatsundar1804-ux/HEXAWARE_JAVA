public class Day2MaximumConsecutiveScore {
    private static int maximumWindowTotal(int[] scores, int windowSize) {
        if (windowSize <= 0 || windowSize > scores.length) {
            throw new IllegalArgumentException("Window size must be between 1 and the number of scores");
        }

        int windowTotal = 0;
        for (int i = 0; i < windowSize; i++) {
            windowTotal += scores[i];
        }

        int maximumTotal = windowTotal;
        for (int i = windowSize; i < scores.length; i++) {
            windowTotal += scores[i] - scores[i - windowSize];
            maximumTotal = Math.max(maximumTotal, windowTotal);
        }
        return maximumTotal;
    }

    public static void main(String[] args) {
        int[] assessmentScores = {72, 85, 68, 91, 88, 79, 95};
        int windowSize = 3;
        System.out.println("Maximum total across " + windowSize + " consecutive assessments: "
                + maximumWindowTotal(assessmentScores, windowSize));
    }
}
