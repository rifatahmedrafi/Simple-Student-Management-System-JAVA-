import java.util.Scanner;

public class AuthService {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "1234";
    private static int attemptsLeft = 3;

    // ✅ GUI/AWT login
    public static boolean login(String u, String p) {
        if (attemptsLeft <= 0) return false;

        if (USERNAME.equals(u) && PASSWORD.equals(p)) {
            attemptsLeft = 3; // reset on success
            return true;
        }
        attemptsLeft--;
        return false;
    }

    // ✅ Console login (Main.java এর জন্য)
    public static boolean login(Scanner sc) {
        while (attemptsLeft > 0) {
            System.out.println("=== Login Required ===");
            System.out.print("Username: ");
            String u = sc.nextLine();
            System.out.print("Password: ");
            String p = sc.nextLine();

            if (login(u, p)) return true; // same logic reuse

            System.out.println("Invalid! Attempts left: " + attemptsLeft);
        }
        System.out.println("Too many failed attempts.");
        return false;
    }

    public static int getAttemptsLeft() {
        return attemptsLeft;
    }
}
