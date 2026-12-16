class Rooster {
    public static void main(String[] args) {

        String[] students = {
            "Venkat", "Raja", "Ashok",
            "Kali", "Ram", "Mani", "Haro"
        };

        // Bubble Sort
        for (int i = 0; i < students.length - 1; i++) {

            for (int j = 0; j < students.length - 1 - i; j++) {

                if (students[j].compareToIgnoreCase(students[j + 1]) > 0) {

                    // Swap the names
                    String temp = students[j];

                    students[j] = students[j + 1];

                    students[j + 1] = temp;
                }
            }
        }

        System.out.println("Sorted Student Roster:");

        for (int i = 0; i < students.length; i++) {
            System.out.println(students[i]);
        }
    }
}
