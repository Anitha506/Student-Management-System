
public class Student {

    int studentId;
    String studentName;
    int age;
    String course;
    int marks;

    Student(int studentId, String studentName, int age, String course, int marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.age = age;
        this.course = course;
        this.marks = marks;
    }

    void display() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Student Name: " + studentName);
        System.out.println("Age: " + age);
        System.out.println("Course: " + course);
        System.out.println("Marks: " + marks);
    }
}
