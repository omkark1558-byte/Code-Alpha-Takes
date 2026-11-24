import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("===== Student Grade Tracker =====");
        try {
            boolean running = true;
            while (running) {
                System.out.println("\n1. Add new student");
                System.out.println("2. Add marks to existing student");
                System.out.println("3. View summary report");
                System.out.println("4. Exit");
                int choice = readInt("Choose an option (1-4): ", 1, 4);
                switch (choice) {
                    case 1: addStudent(); break;
                    case 2: addMarksToStudent(); break;
                    case 3: printReport(); break;
                    default: running = false;
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Exiting...");
        }
        System.out.println("Goodbye!");
    }

    // ---------- Input handling with validation ----------

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) return value;
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static double readMark(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (Double.isNaN(value) || value < 0 || value > 100) {
                    System.out.println("Marks must be between 0 and 100.");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }

    private static String readName() {
        while (true) {
            System.out.print("Enter student name: ");
            String name = sc.nextLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Name cannot be empty.");
        }
    }

    private static void addStudent() {
        Student s = new Student(readName());
        int count = readInt("How many marks to enter for " + s.getName() + "? (1-20): ", 1, 20);
        for (int i = 1; i <= count; i++) {
            s.addMark(readMark("  Mark " + i + " (0-100): "));
        }
        students.add(s);
        System.out.println("Student added successfully.");
    }

    private static void addMarksToStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add a student first.");
            return;
        }
        for (int i = 0; i < students.size(); i++) {
            System.out.println((i + 1) + ". " + students.get(i).getName());
        }
        int idx = readInt("Select student number: ", 1, students.size()) - 1;
        students.get(idx).addMark(readMark("Enter new mark (0-100): "));
        System.out.println("Mark added.");
    }

    // ---------- Calculation helpers ----------

    private static Student studentWithHighest() {
        Student best = null;
        for (Student s : students) {
            if (best == null || s.getHighest() > best.getHighest()) best = s;
        }
        return best;
    }

    private static Student studentWithLowest() {
        Student worst = null;
        for (Student s : students) {
            if (worst == null || s.getLowest() < worst.getLowest()) worst = s;
        }
        return worst;
    }

    private static double classAverage() {
        double sum = 0;
        int count = 0;
        for (Student s : students) {
            for (double m : s.getMarks()) {
                sum += m;
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    // ---------- Report ----------

    private static void printReport() {
        if (students.isEmpty()) {
            System.out.println("No student data available.");
            return;
        }
        System.out.println("\n=============== SUMMARY REPORT ===============");
        System.out.printf("%-15s %-25s %-8s%n", "Name", "Marks", "Average");
        System.out.println("----------------------------------------------");
        for (Student s : students) {
            StringBuilder sb = new StringBuilder();
            for (double m : s.getMarks()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(String.format("%.1f", m));
            }
            System.out.printf("%-15s %-25s %-8.2f%n", s.getName(), sb, s.getAverage());
        }
        System.out.println("----------------------------------------------");
        Student hi = studentWithHighest();
        Student lo = studentWithLowest();
        System.out.printf("Class Average : %.2f%n", classAverage());
        System.out.printf("Highest Score : %.1f (%s)%n", hi.getHighest(), hi.getName());
        System.out.printf("Lowest Score  : %.1f (%s)%n", lo.getLowest(), lo.getName());
        System.out.println("==============================================");
    }
}
