public class Student {

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;
    private final double subject1;
    private final double subject2;
    private final double subject3;

    public Student(int studentId, String studentName,
                   String department, int semester,
                   double subject1, double subject2,
                   double subject3) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public double getSubject1() {
        return subject1;
    }

    public double getSubject2() {
        return subject2;
    }

    public double getSubject3() {
        return subject3;
    }

    public double getTotalMarks() {
        return subject1 + subject2 + subject3;
    }

    public double getAverageMarks() {
        return getTotalMarks() / 3.0;
    }

    @Override
    public String toString() {
        return "ID: " + studentId
                + " | Name: " + studentName
                + " | Department: " + department
                + " | Semester: " + semester
                + " | Marks: " + subject1 + ", "
                + subject2 + ", " + subject3
                + " | Total: " + getTotalMarks()
                + " | Average: " + String.format("%.2f", getAverageMarks());
    }
}
