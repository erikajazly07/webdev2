package week1;
import java.util.ArrayList;
import java.util.List;

public class Roster {
    private List<Student> students;

    public Roster() {
        this.students = new ArrayList<>();
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public List<Student> getStudents() {
        return students;
    }
}