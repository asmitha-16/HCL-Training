import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentManagement {

    public static void main(String[] args) {

        // 1. Add 10 student records using immutable collection
        List<Student> students = List.of(

            new Student(101, "Arun", "CSE", 7, 85, 90, 88),
            new Student(102, "Priya", "IT", 7, 78, 82, 80),
            new Student(103, "Karthik", "ECE", 7, 65, 70, 68),
            new Student(104, "Divya", "CSE", 7, 92, 95, 94),
            new Student(105, "Rahul", "IT", 7, 88, 84, 86),
            new Student(106, "Sneha", "EEE", 7, 72, 75, 70),
            new Student(107, "Vijay", "ECE", 7, 90, 88, 92),
            new Student(108, "Meena", "CSE", 7, 80, 85, 82),
            new Student(109, "Ajay", "EEE", 7, 60, 65, 62),
            new Student(110, "Nisha", "IT", 7, 95, 92, 96)

        );

        // 2. Display all student details
        System.out.println("\n===== ALL STUDENT RECORDS =====");

        students.forEach(System.out::println);


        // 3. Filter students scoring more than 75%
        System.out.println("\n===== STUDENTS ABOVE 75% =====");

        Predicate<Student> highScorer =
                s -> s.getAverageMarks() > 75;

        List<Student> highScorers = students.stream()
                .filter(highScorer)
                .collect(Collectors.toList());

        highScorers.forEach(System.out::println);


        // 4. Calculate average marks using mapToDouble()
        System.out.println("\n===== OVERALL AVERAGE =====");

        double overallAverage = students.stream()
                .mapToDouble(Student::getAverageMarks)
                .average()
                .orElse(0.0);

        System.out.printf("Overall Average: %.2f%%\n",
                overallAverage);


        // 5. Find student with highest total marks
        System.out.println("\n===== TOPPER =====");

        Optional<Student> topper = students.stream()
                .max(Comparator.comparingDouble(
                        Student::getTotalMarks));

        topper.ifPresent(System.out::println);


        // 6. Group students by department
        System.out.println("\n===== DEPARTMENT-WISE GROUPING =====");

        Map<String, List<Student>> departmentGroups =
                students.stream()
                .collect(Collectors.groupingBy(
                        Student::getDepartment));

        departmentGroups.forEach((department, studentList) -> {

            System.out.println("\nDepartment: " + department);

            studentList.forEach(System.out::println);
        });


        // 7. Sort students based on total marks
        System.out.println("\n===== STUDENTS SORTED BY TOTAL MARKS =====");

        List<Student> sortedStudents = students.stream()
                .sorted(Comparator.comparingDouble(
                        Student::getTotalMarks).reversed())
                .collect(Collectors.toList());

        sortedStudents.forEach(System.out::println);


        // 8. Optional - Search student by ID
        System.out.println("\n===== SEARCH STUDENT =====");

        int searchId = 104;

        Optional<Student> foundStudent = students.stream()
                .filter(s -> s.getStudentId() == searchId)
                .findFirst();

        foundStudent.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Student not found!")
        );


        // 9. Top 3 students
        System.out.println("\n===== TOP 3 STUDENTS =====");

        students.stream()
                .sorted(Comparator.comparingDouble(
                        Student::getTotalMarks).reversed())
                .limit(3)
                .forEach(System.out::println);


        // 10. Asynchronous department-wise report
        System.out.println("\n===== ASYNC PERFORMANCE REPORT =====");

        CompletableFuture<String> reportFuture =
                CompletableFuture.supplyAsync(
                        () -> generateDepartmentReport(departmentGroups)
                );

        String report = reportFuture.join();

        System.out.println(report);

        System.out.println("\n===== APPLICATION COMPLETED =====");
    }


    // Department-wise performance report
    public static String generateDepartmentReport(
            Map<String, List<Student>> departmentGroups) {

        StringBuilder report = new StringBuilder();

        report.append("\nDEPARTMENT PERFORMANCE REPORT\n");

        report.append("==============================\n");

        departmentGroups.forEach((department, studentList) -> {

            double average = studentList.stream()
                    .mapToDouble(Student::getAverageMarks)
                    .average()
                    .orElse(0.0);

            double highest = studentList.stream()
                    .mapToDouble(Student::getTotalMarks)
                    .max()
                    .orElse(0.0);

            long totalStudents = studentList.size();

            report.append("\nDepartment: ")
                    .append(department);

            report.append("\nTotal Students: ")
                    .append(totalStudents);

            report.append("\nAverage Performance: ")
                    .append(String.format("%.2f%%", average));

            report.append("\nHighest Total Marks: ")
                    .append(highest);

            report.append("\n------------------------------\n");
        });

        return report.toString();
    }
}
