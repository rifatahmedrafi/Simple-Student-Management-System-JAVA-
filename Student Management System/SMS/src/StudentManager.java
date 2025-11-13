import java.io.*;
import java.util.ArrayList;
import java.util.List;

class StudentManager {
    private List<Person> people = new ArrayList<>();
    private int nextId = 1;

    // Add Student
    public void addStudent(String name, int age, String dept) {
        Student s = new Student(nextId++, name, age, dept);
        people.add(s);
        System.out.println("Student added with ID: " + s.getId());
    }

    // Add Teacher
    public void addTeacher(String name, int age, String subject) {
        Teacher t = new Teacher(nextId++, name, age, subject);
        people.add(t);
        System.out.println("Teacher added with ID: " + t.getId());
    }

    // Show all
    public void showAll() {
        if (people.isEmpty()) {
            System.out.println("No data to show.");
            return;
        }
        for (Person p : people) {
            p.displayInfo(); // Polymorphism: Student/Teacher অনুযায়ী আলাদা output
        }
    }

    // Find by ID
    public Person findById(int id) {
        for (Person p : people) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    // Update Student (name, age, dept)
    public boolean updateStudent(int id, String name, int age, String dept) {
        Person p = findById(id);
        if (p instanceof Student) {
            Student s = (Student) p;
            s.name = name;
            s.age = age;
            s.setDept(dept);
            System.out.println("Student updated successfully.");
            return true;
        } else {
            System.out.println("No student found with this ID.");
            return false;
        }
    }

    // Delete Person by ID
    public boolean deleteById(int id) {
        Person p = findById(id);
        if (p != null) {
            people.remove(p);
            System.out.println("Person deleted successfully.");
            return true;
        } else {
            System.out.println("No person found with this ID.");
            return false;
        }
    }

    // Save to file
    public void saveToFile(String fileName) {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (Person p : people) {
                if (p instanceof Student s) {
                    out.println("S;" + p.id + ";" + p.name + ";" + p.age + ";" + s.getDept());
                } else if (p instanceof Teacher t) {
                    out.println("T;" + p.id + ";" + p.name + ";" + p.age + ";" + t.getSubject());
                }
            }
            System.out.println("Data saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    // Load from file
    public void loadFromFile(String fileName) {
        people.clear();
        nextId = 1;
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("No existing file found. Starting fresh.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int maxId = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 5) continue;

                String type = parts[0];
                int id = Integer.parseInt(parts[1]);
                String name = parts[2];
                int age = Integer.parseInt(parts[3]);
                String extra = parts[4];

                if (type.equals("S")) {
                    people.add(new Student(id, name, age, extra));
                } else if (type.equals("T")) {
                    people.add(new Teacher(id, name, age, extra));
                }

                if (id > maxId) {
                    maxId = id;
                }
            }
            nextId = maxId + 1;
            System.out.println("Data loaded from file.");
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }
}
