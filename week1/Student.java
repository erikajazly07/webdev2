package week1;
public class Student implements Gradable {
    private String name;
    private int age;
    private String course;

    public Student(String name, int age, String course) throws InvalidAgeException {
        this.name = name;
        setAge(age);
        this.course = course;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCourse() {
        return course;
    }

    public void setAge(int age) throws InvalidAgeException {
        if (age <= 0) {
            throw new InvalidAgeException("Age must be greater than zero: " + age);
        }
        this.age = age;
    }

    @Override
    public String computeStanding() {
        return "Good Standing";
    }
}