package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.util.HashUtil;
import Ap.Sut.model.util.ValidationUtil;
import Ap.Sut.model.repository.DataSaver;

import java.util.Map;
import java.util.Scanner;

public class LoginMenu {

    private Scanner scanner;
    private boolean isRunning;
    private Map<String, User> users;
    private User currentUser;
    private String resetUsername;  // ← این باید مقداردهی بشه

    public LoginMenu(Map<String, User> users) {
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.users = users;
        this.resetUsername = null;  // ← مقداردهی اولیه
    }

    public void show() {
        System.out.println("\n========== LOGIN MENU ==========");
        System.out.println("Commands:");
        System.out.println("  login -u <username> -p <password> [-stay-logged-in]");
        System.out.println("  forget password -u <username> -e <email>");
        System.out.println("  answer -a <answer>");
        System.out.println("  register");
        System.out.println("  exit");
        System.out.println("  help");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "login":
                handleLogin(parts);
                break;
            case "forget":
                if (parts.length >= 3 && parts[1].equals("password")) {
                    handleForgetPassword(parts);
                } else {
                    System.out.println("Usage: forget password -u <username> -e <email>");
                }
                break;
            case "answer":
                handleAnswer(parts);
                break;
            case "pick":
                System.out.println("ERROR: Please register first using 'register' command.");
                break;
            case "register":
                isRunning = false;
                break;
            case "exit":
                System.exit(0);
                break;
            case "help":
                showHelp();
                break;
            default:
                System.out.println("ERROR: Unknown command. Type 'help' for available commands.");
        }
    }

    private void handleLogin(String[] parts) {
        String username = getValue(parts, "-u");
        String password = getValue(parts, "-p");
        boolean stayLoggedIn = hasFlag(parts, "-stay-logged-in");

        if (username == null || password == null) {
            System.out.println("ERROR: Missing username or password.");
            return;
        }

        User user = users.get(username);
        if (user == null) {
            System.out.println("ERROR: User not found.");
            return;
        }

        String passwordHash = HashUtil.sha256(password);
        if (!user.getPasswordHash().equals(passwordHash)) {
            System.out.println("ERROR: Invalid password.");
            return;
        }

        // Reset the resetUsername when login is successful
        resetUsername = null;

        currentUser = user;
        currentUser.setLoggedIn(true);
        currentUser.setStayLoggedIn(stayLoggedIn);
        System.out.println("✅ Login successful! Welcome " + user.getNickname() + "!");

        DataSaver.saveUsers();
        isRunning = false;
    }

    private void handleForgetPassword(String[] parts) {
        String username = getValue(parts, "-u");
        String email = getValue(parts, "-e");

        if (username == null || email == null) {
            System.out.println("ERROR: Missing username or email.");
            return;
        }

        User user = users.get(username);
        if (user == null) {
            System.out.println("ERROR: User not found.");
            return;
        }

        if (!user.getEmail().equals(email)) {
            System.out.println("ERROR: Email does not match.");
            return;
        }

        // ========== CRITICAL: Store username for answer ==========
        resetUsername = username;

        System.out.println("\n🔐 Security Question:");
        System.out.println("   " + user.getSecurityQuestion().getQuestionText());
        System.out.println("\nUse: answer -a <answer>");
    }

    private void handleAnswer(String[] parts) {
        String answer = getValue(parts, "-a");

        if (answer == null) {
            System.out.println("ERROR: Missing answer.");
            return;
        }

        // ========== CRITICAL: Check if reset is in progress ==========
        if (resetUsername == null) {
            System.out.println("ERROR: No password reset in progress. Use 'forget password' first.");
            return;
        }

        User user = users.get(resetUsername);
        if (user == null) {
            System.out.println("ERROR: User not found.");
            resetUsername = null;
            return;
        }

        if (!user.checkSecurityAnswer(answer)) {
            System.out.println("❌ ERROR: Incorrect answer.");
            return;
        }

        System.out.println("✅ Answer verified!");
        System.out.println("Enter new password:");
        System.out.print("> ");
        String newPassword = scanner.nextLine().trim();
        System.out.print("Confirm new password: ");
        String confirmPassword = scanner.nextLine().trim();

        try {
            ValidationUtil.validatePassword(newPassword);
            ValidationUtil.validatePasswordMatch(newPassword, confirmPassword);

            user.setPasswordHash(HashUtil.sha256(newPassword));
            System.out.println("✅ Password reset successfully! Please login.");

            // ========== CRITICAL: Clear resetUsername after successful reset ==========
            resetUsername = null;

            DataSaver.saveUsers();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private String getValue(String[] parts, String flag) {
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals(flag)) {
                return parts[i + 1];
            }
        }
        return null;
    }

    private boolean hasFlag(String[] parts, String flag) {
        for (String part : parts) {
            if (part.equals(flag)) {
                return true;
            }
        }
        return false;
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  login -u <username> -p <password> [-stay-logged-in]");
        System.out.println("  forget password -u <username> -e <email>");
        System.out.println("  answer -a <answer>");
        System.out.println("  register");
        System.out.println("  exit");
        System.out.println("  help");
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isRunning() {
        return isRunning;
    }
}
