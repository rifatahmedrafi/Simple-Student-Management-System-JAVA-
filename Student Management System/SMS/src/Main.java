import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        Scanner sc = new Scanner(System.in);

        // Start এ file থেকে load করবো (data.txt)
        manager.loadFromFile("data.txt");

        // Login first
        if (!AuthService.login(sc)) {
            sc.close();
            return;
        }

        while (true) {
            System.out.println("===== MENU =====");
            System.out.println("1. Add Student");
            System.out.println("2. Add Teacher");
            System.out.println("3. Show All");
            System.out.println("4. Update Student");
            System.out.println("5. Delete by ID");
            System.out.println("6. Save to File");
            System.out.println("7. Exit");
            System.out.print("Choose: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.\n");
                continue;
            }

            if (choice == 1) {
                System.out.print("Enter Student Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Age: ");
                int age = Integer.parseInt(sc.nextLine());
                System.out.print("Enter Department: ");
                String dept = sc.nextLine();
                manager.addStudent(name, age, dept);

            } else if (choice == 2) {
                System.out.print("Enter Teacher Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Age: ");
                int age = Integer.parseInt(sc.nextLine());
                System.out.print("Enter Subject: ");
                String subject = sc.nextLine();
                manager.addTeacher(name, age, subject);

            } else if (choice == 3) {
                manager.showAll();

            } else if (choice == 4) {
                System.out.print("Enter Student ID to update: ");
                int id = Integer.parseInt(sc.nextLine());
                System.out.print("New Name: ");
                String name = sc.nextLine();
                System.out.print("New Age: ");
                int age = Integer.parseInt(sc.nextLine());
                System.out.print("New Department: ");
                String dept = sc.nextLine();
                manager.updateStudent(id, name, age, dept);

            } else if (choice == 5) {
                System.out.print("Enter ID to delete: ");
                int id = Integer.parseInt(sc.nextLine());
                manager.deleteById(id);

            } else if (choice == 6) {
                manager.saveToFile("data.txt");

            } else if (choice == 7) {
                // Exit করার আগে auto save
                manager.saveToFile("data.txt");
                System.out.println("Exiting...");
                break;

            } else {
                System.out.println("Invalid option, try again.");
            }

            System.out.println();
        }

        sc.close();
    }
}
