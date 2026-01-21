import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

class StudentManager {
    private List<Person> people = new ArrayList<>();
    private int nextId = 1;

    // Getter for GUI (AWT) to show all people
    public List<Person> getAllPeople() {
        return new ArrayList<>(people); // return a copy
    }

    // =========================
    //        DB METHODS
    // =========================

    // Load all data from MySQL (call this at program start)
    public void loadFromDB() {
        people.clear();

        String sql = "SELECT id, type, name, age, dept, subject FROM people ORDER BY id";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot load data.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                int maxId = 0;

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String type = rs.getString("type");
                    String name = rs.getString("name");
                    int age = rs.getInt("age");

                    if ("S".equalsIgnoreCase(type)) {
                        String dept = rs.getString("dept");
                        people.add(new Student(id, name, age, dept));
                    } else if ("T".equalsIgnoreCase(type)) {
                        String subject = rs.getString("subject");
                        people.add(new Teacher(id, name, age, subject));
                    }

                    if (id > maxId) maxId = id;
                }

                nextId = maxId + 1;
                System.out.println("Loaded " + people.size() + " records from DB.");
            }

        } catch (SQLException e) {
            System.out.println("DB load error: " + e.getMessage());
        }
    }

    // Add Student to DB and list
    public void addStudent(String name, int age, String dept) {
        String sql = "INSERT INTO people (type, name, age, dept) VALUES ('S', ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot add student.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, dept);

                ps.executeUpdate();

                int id = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) id = keys.getInt(1);
                }

                if (id != -1) {
                    people.add(new Student(id, name, age, dept));
                    if (id >= nextId) nextId = id + 1;
                    System.out.println("Student added with ID: " + id);
                }
            }

        } catch (SQLException e) {
            System.out.println("DB insert error (student): " + e.getMessage());
        }
    }

    // Add Teacher to DB and list
    public void addTeacher(String name, int age, String subject) {
        String sql = "INSERT INTO people (type, name, age, subject) VALUES ('T', ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot add teacher.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, subject);

                ps.executeUpdate();

                int id = -1;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) id = keys.getInt(1);
                }

                if (id != -1) {
                    people.add(new Teacher(id, name, age, subject));
                    if (id >= nextId) nextId = id + 1;
                    System.out.println("Teacher added with ID: " + id);
                }
            }

        } catch (SQLException e) {
            System.out.println("DB insert error (teacher): " + e.getMessage());
        }
    }

    // Find person by ID (from list)
    public Person findById(int id) {
        for (Person p : people) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    // Update Student
    public boolean updateStudent(int id, String name, int age, String dept) {
        Person p = findById(id);
        if (!(p instanceof Student)) return false;

        String sql = "UPDATE people SET name=?, age=?, dept=? WHERE id=? AND type='S'";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot update student.");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, dept);
                ps.setInt(4, id);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    p.name = name;
                    p.age = age;
                    ((Student) p).setDept(dept);
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("DB update error (student): " + e.getMessage());
        }

        return false;
    }

    // Update Teacher
    public boolean updateTeacher(int id, String name, int age, String subject) {
        Person p = findById(id);
        if (!(p instanceof Teacher)) return false;

        String sql = "UPDATE people SET name=?, age=?, subject=? WHERE id=? AND type='T'";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot update teacher.");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setInt(2, age);
                ps.setString(3, subject);
                ps.setInt(4, id);

                int rows = ps.executeUpdate();
                if (rows > 0) {
                    p.name = name;
                    p.age = age;
                    ((Teacher) p).setSubject(subject);
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("DB update error (teacher): " + e.getMessage());
        }

        return false;
    }

    // Delete by ID (works for both Student & Teacher)
    public boolean deleteById(int id) {
        Person p = findById(id);
        if (p == null) return false;

        String sql = "DELETE FROM people WHERE id=?";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                System.out.println("DB connection is null. Cannot delete.");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    people.remove(p);
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("DB delete error: " + e.getMessage());
        }

        return false;
    }

    // =========================
    //       FILE METHODS
    // =========================

    // Save to file
    public void saveToFile(String fileName) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            for (Person p : people) {
                if (p instanceof Student) {
                    Student s = (Student) p;
                    pw.println(p.getId() + ",S," + p.name + "," + p.age + "," + s.getDept());
                } else if (p instanceof Teacher) {
                    Teacher t = (Teacher) p;
                    pw.println(p.getId() + ",T," + p.name + "," + p.age + "," + t.getSubject());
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

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int maxId = 0;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                int id = Integer.parseInt(parts[0]);
                String type = parts[1];
                String name = parts[2];
                int age = Integer.parseInt(parts[3]);
                String extra = parts[4];

                if (type.equals("S")) people.add(new Student(id, name, age, extra));
                else if (type.equals("T")) people.add(new Teacher(id, name, age, extra));

                if (id > maxId) maxId = id;
            }

            nextId = maxId + 1;
            System.out.println("Data loaded from file.");
        } catch (IOException e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
    }
}
