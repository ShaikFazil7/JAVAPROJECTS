import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Scanner;

public class D4MiniProject1 {

    static ArrayList<String> studentNames = new ArrayList<>();
    static ArrayList<Integer> studentMarks = new ArrayList<>();

    static LinkedList<String> attendanceList = new LinkedList<>();

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n====================================");
            System.out.println("       STUDENT MANAGEMENT SYSTEM");
            System.out.println("====================================");
            System.out.println("1. Add Student");
            System.out.println("2. Display All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student Marks");
            System.out.println("5. Remove Student");
            System.out.println("6. Add Student Attendance");
            System.out.println("7. Display Attendance");
            System.out.println("8. Remove Attendance");
            System.out.println("9. Display Student Statistics");
            System.out.println("10. Sort Student Names");
            System.out.println("11. Exit");
            System.out.println("====================================");

            System.out.print("Enter Your Choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    displayStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateStudentMarks();
                    break;
                case 5:
                    removeStudent();
                    break;
                case 6:
                    addAttendance();
                    break;
                case 7:
                    displayAttendance();
                    break;
                case 8:
                    removeAttendance();
                    break;
                case 9:
                    displayStatistics();
                    break;
                case 10:
                    sortStudentNames();
                    break;
                case 11:
                    System.out.println("\nThank you for using Student Management System!");
                    break;
                default:
                    System.out.println("\nInvalid choice!");
            }

        } while (choice != 11);

        sc.close();
    }

    static void addStudent() {

        System.out.println("\n--------- ADD STUDENT ---------");

        System.out.print("Enter Student ID: ");
        String studentId = sc.nextLine();

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        if (name.trim().isEmpty()) {
            System.out.println("Student name cannot be empty.");
            return;
        }

        int marks;

        while (true) {
            System.out.print("Enter Student Marks (0-100): ");
            marks = sc.nextInt();
            sc.nextLine();

            if (marks >= 0 && marks <= 100) {
                break;
            }

            System.out.println("Invalid marks! Enter marks between 0 and 100.");
        }

        studentNames.add(name);
        studentMarks.add(marks);

        System.out.println("\nStudent Added Successfully!");
        System.out.println("Student ID: " + studentId);
        System.out.println("Name: " + name);
        System.out.println("Marks: " + marks);
    }

    static void displayStudents() {

        System.out.println("\n--------- STUDENT RECORDS ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        System.out.printf("%-20s %-10s%n", "Student Name", "Marks");
        System.out.println("----------------------------------");

        for (int i = 0; i < studentNames.size(); i++) {
            System.out.printf("%-20s %-10d%n",
                    studentNames.get(i),
                    studentMarks.get(i));
        }

        System.out.println("----------------------------------");
        System.out.println("Total Students: " + studentNames.size());
    }

    static void searchStudent() {

        System.out.println("\n--------- SEARCH STUDENT ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        if (studentNames.contains(name)) {

            int index = studentNames.indexOf(name);

            System.out.println("\nStudent Found!");
            System.out.println("Name: " + studentNames.get(index));
            System.out.println("Marks: " + studentMarks.get(index));

        } else {
            System.out.println("\nStudent not found!");
        }
    }

    static void updateStudentMarks() {

        System.out.println("\n--------- UPDATE MARKS ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        int index = studentNames.indexOf(name);

        if (index == -1) {
            System.out.println("Student not found!");
            return;
        }

        int newMarks;

        while (true) {
            System.out.print("Enter New Marks (0-100): ");
            newMarks = sc.nextInt();
            sc.nextLine();

            if (newMarks >= 0 && newMarks <= 100) {
                break;
            }

            System.out.println("Invalid marks! Enter marks between 0 and 100.");
        }

        studentMarks.set(index, newMarks);

        System.out.println("\nStudent Marks Updated Successfully!");
        System.out.println("Name: " + studentNames.get(index));
        System.out.println("Updated Marks: " + studentMarks.get(index));
    }

    static void removeStudent() {

        System.out.println("\n--------- REMOVE STUDENT ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        int index = studentNames.indexOf(name);

        if (index == -1) {
            System.out.println("Student not found!");
            return;
        }

        studentNames.remove(index);
        studentMarks.remove(index);

        System.out.println("\nStudent Removed Successfully!");
    }

    static void addAttendance() {

        System.out.println("\n--------- ADD ATTENDANCE ---------");

        if (studentNames.isEmpty()) {
            System.out.println("Please add students first.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        if (!studentNames.contains(name)) {
            System.out.println("Student does not exist.");
            return;
        }

        if (attendanceList.contains(name)) {
            System.out.println("Student is already marked present.");
            return;
        }

        System.out.println("\n1. Add at Beginning");
        System.out.println("2. Add at End");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        if (choice == 1) {
            attendanceList.addFirst(name);
            System.out.println("Student added at beginning.");
        } else if (choice == 2) {
            attendanceList.addLast(name);
            System.out.println("Student added at end.");
        } else {
            System.out.println("Invalid choice!");
        }
    }

    static void displayAttendance() {

        System.out.println("\n--------- ATTENDANCE LIST ---------");

        if (attendanceList.isEmpty()) {
            System.out.println("No students are present.");
            return;
        }

        for (int i = 0; i < attendanceList.size(); i++) {
            System.out.println((i + 1) + ". " + attendanceList.get(i));
        }

        System.out.println("-----------------------------------");
        System.out.println("Total Present Students: "
                + attendanceList.size());
    }

    static void removeAttendance() {

        System.out.println("\n--------- REMOVE ATTENDANCE ---------");

        if (attendanceList.isEmpty()) {
            System.out.println("Attendance list is empty.");
            return;
        }

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine();

        if (attendanceList.contains(name)) {
            attendanceList.remove(name);
            System.out.println("Student removed from attendance.");
        } else {
            System.out.println("Student is not present.");
        }
    }

    static void displayStatistics() {

        System.out.println("\n--------- STUDENT STATISTICS ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        int highest = Collections.max(studentMarks);
        int lowest = Collections.min(studentMarks);

        int total = 0;
        int above75 = 0;

        for (int marks : studentMarks) {
            total += marks;

            if (marks > 75) {
                above75++;
            }
        }

        double average = (double) total / studentMarks.size();

        System.out.println("Total Students: " + studentNames.size());
        System.out.println("Highest Marks: " + highest);
        System.out.println("Lowest Marks: " + lowest);
        System.out.printf("Average Marks: %.2f%n", average);
        System.out.println("Students Above 75: " + above75);
    }

    static void sortStudentNames() {

        System.out.println("\n--------- SORT STUDENT NAMES ---------");

        if (studentNames.isEmpty()) {
            System.out.println("No student records available.");
            return;
        }

        ArrayList<String> sortedNames =
                new ArrayList<>(studentNames);

        Collections.sort(sortedNames);

        System.out.println("\nNames in Alphabetical Order:");

        for (String name : sortedNames) {
            System.out.println(name);
        }

        Collections.reverse(sortedNames);

        System.out.println("\nNames in Reverse Order:");

        for (String name : sortedNames) {
            System.out.println(name);
        }
    }
}