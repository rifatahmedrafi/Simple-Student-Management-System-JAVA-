import java.util.Scanner;

class AuthService {
    // খুব simple hard-coded login system
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "1234";

    public static boolean login(Scanner sc) {
        System.out.println("=== Login Required ===");
        int attempts = 3;

        while (attempts > 0) {
            System.out.print("Username: ");
            String u = sc.nextLine();
            System.out.print("Password: ");
            String p = sc.nextLine();

            if (u.equals(USERNAME) && p.equals(PASSWORD)) {
                System.out.println("Login successful!\n");
                return true;
            } else {
                attempts--;
                System.out.println("Invalid credentials. Attempts left: " + attempts);
            }
        }

        System.out.println("Too many failed attempts. Exiting program.");
        return false;
    }
}
