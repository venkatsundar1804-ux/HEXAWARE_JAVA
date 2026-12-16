class Duplicate {
    public static void main(String[] args) {

        String[] students = {
            "Venkat", "Ram", "Ashok",
            "Raja", "Kali", "Sharef", "Mobeen"
        };

        String[] courses = {
            "Java", "Python", "Java",
            "Python", "Java", "Java", "Python"
        };

        boolean duplicateFound = false;

        // Compare each student with the remaining students
        for (int i = 0; i < students.length; i++) {

            for (int j = i + 1; j < students.length; j++) {

                if (students[i].equalsIgnoreCase(students[j])
                    && courses[i].equalsIgnoreCase(courses[j])) {

                    System.out.println("Duplicate Enrollment Found!");

                    System.out.println("Student: " + students[i]);

                    System.out.println("Course: " + courses[i]);

                    duplicateFound = true;
                }
            }
        }

        if (duplicateFound == false) {
            System.out.println("No Duplicate Enrollment Found!");
        }
    }
}
