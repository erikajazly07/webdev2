package week1;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        Roster roster = new Roster();

        try {
            roster.addStudent(new Student("Erika", 20, "Computer Science"));
            roster.addStudent(new Student("Dylan", 23, "Architect"));
            roster.addStudent(new Student("Kenneth", 22, "Hospitality Management"));
            roster.addStudent(new Student("Lysle", 24, "Nursing"));
            roster.addStudent(new Student("Jayyan", 20, "Hospitality Management"));
            roster.addStudent(new Student("Rieza", 19, "Business Accountancy"));
        } catch (InvalidAgeException e) {
            System.err.println("Error adding student: " + e.getMessage());
        }

        System.out.println("=== TASK 5: STREAM API REPORT ===");

        System.out.println("\n--- Students Older than 20 ---");
        List<Student> olderStudents = roster.getStudents().stream()
                .filter(s -> s.getAge() > 20)
                .sorted(Comparator.comparingInt(Student::getAge))
                .collect(Collectors.toList());

        olderStudents.forEach(s -> 
            System.out.println(s.getName() + " (Age: " + s.getAge() + ", Course: " + s.getCourse() + ")")
        );

        double avgAge = roster.getStudents().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);

        System.out.printf("\nAverage Student Age: %.2f years\n", avgAge);

        System.out.println("\n--- Hospitality Management Students ---");
        roster.getStudents().stream()
                .filter(s -> "Hospitality Management".equalsIgnoreCase(s.getCourse()))
                .forEach(s -> System.out.println("- " + s.getName()));
    }
}