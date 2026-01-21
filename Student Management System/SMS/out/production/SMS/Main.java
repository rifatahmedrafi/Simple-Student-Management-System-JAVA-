import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        Scanner sc = new Scanner(System.in);

        // Load saved data from MySQL at startup
        manager.loadFromDB();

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
            System.out.println("4. Show Only Students");
            System.out.println("5. Show Only Teachers");
            System.out.println("6. Search by ID");
            System.out.println("7. Update Student");
            System.out.println("8. Update Teacher");
            System.out.println("9. Delete by ID");
            System.out.println("10. Reload from Database");
            System.out.println("11. Exit");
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
                int age = readInt(sc);
                System.out.print("Enter Department: ");
                String dept = sc.nextLine();

                manager.addStudent(name, age, dept);
                System.out.println("Student added.");

            } else if (choice == 2) {
                System.out.print("Enter Teacher Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Age: ");
                int age = readInt(sc);
                System.out.print("Enter Subject: ");
                String subject = sc.nextLine();

                manager.addTeacher(name, age, subject);
                System.out.println("Teacher added.");

            } else if (choice == 3) {
                showAll(manager);

            } else if (choice == 4) {
                showStudents(manager);

            } else if (choice == 5) {
                showTeachers(manager);

            } else if (choice == 6) {
                System.out.print("Enter ID to search: ");
                int id = readInt(sc);
                showById(manager, id);

            } else if (choice == 7) {
                System.out.print("Enter Student ID to update: ");
                int id = readInt(sc);
                System.out.print("New Name: ");
                String name = sc.nextLine();
                System.out.print("New Age: ");
                int age = readInt(sc);
                System.out.print("New Department: ");
                String dept = sc.nextLine();

                boolean ok = manager.updateStudent(id, name, age, dept);
                System.out.println(ok ? "Student updated." : "Update failed (ID not found or not a Student).");

            } else if (choice == 8) {
                System.out.print("Enter Teacher ID to update: ");
                int id = readInt(sc);
                System.out.print("New Name: ");
                String name = sc.nextLine();
                System.out.print("New Age: ");
                int age = readInt(sc);
                System.out.print("New Subject: ");
                String subject = sc.nextLine();

                boolean ok = manager.updateTeacher(id, name, age, subject);
                System.out.println(ok ? "Teacher updated." : "Update failed (ID not found or not a Teacher).");

            } else if (choice == 9) {
                System.out.print("Enter ID to delete: ");
                int id = readInt(sc);

                boolean ok = manager.deleteById(id);
                System.out.println(ok ? "Deleted." : "Delete failed (ID not found).");

            } else if (choice == 10) {
                manager.loadFromDB();
                System.out.println("Reloaded from DB.");

            } else if (choice == 11) {
                System.out.println("Exiting...");
                break;

            } else {
                System.out.println("Invalid option, try again.");
            }

            System.out.println();
        }

        sc.close();
    }

    // ---------- Helper methods (Console Views) ----------

    private static void showAll(StudentManager manager) {
        List<Person> list = manager.getAllPeople();
        if (list.isEmpty()) {
            System.out.println("No data found.");
            return;
        }
        for (Person p : list) {
            printPerson(p);
            System.out.println("-------------------------");
        }
    }

    private static void showStudents(StudentManager manager) {
        List<Person> list = manager.getAllPeople();
        int count = 0;
        for (Person p : list) {
            if (p instanceof Student) {
                printPerson(p);
                System.out.println("-------------------------");
                count++;
            }
        }
        if (count == 0) System.out.println("No students found.");
    }

    private static void showTeachers(StudentManager manager) {
        List<Person> list = manager.getAllPeople();
        int count = 0;
        for (Person p : list) {
            if (p instanceof Teacher) {
                printPerson(p);
                System.out.println("-------------------------");
                count++;
            }
        }
        if (count == 0) System.out.println("No teachers found.");
    }

    private static void showById(StudentManager manager, int id) {
        Person p = manager.findById(id);
        if (p == null) {
            System.out.println("No person found with ID: " + id);
            return;
        }
        printPerson(p);
    }

    private static void printPerson(Person p) {
        if (p instanceof Student) {
            Student s = (Student) p;
            System.out.println("Type: Student");
            System.out.println("ID: " + p.getId());
            System.out.println("Name: " + p.name);
            System.out.println("Age: " + p.age);
            System.out.println("Department: " + s.getDept());
        } else if (p instanceof Teacher) {
            Teacher t = (Teacher) p;
            System.out.println("Type: Teacher");
            System.out.println("ID: " + p.getId());
            System.out.println("Name: " + p.name);
            System.out.println("Age: " + p.age);
            System.out.println("Subject: " + t.getSubject());
        } else {
            System.out.println("Type: Unknown");
            System.out.println("ID: " + p.getId());
            System.out.println("Name: " + p.name);
            System.out.println("Age: " + p.age);
        }
    }

    private static int readInt(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
