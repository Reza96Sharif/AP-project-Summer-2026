package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.user.Gender;
import Ap.Sut.model.user.SecurityQuestion;
import Ap.Sut.model.util.ValidationUtil;
import Ap.Sut.model.util.HashUtil;

import java.util.Map;
import java.util.Scanner;

public class RegisterMenu {

    private Scanner scanner;
    private boolean isRunning;
    private Map<String, User> users;

    private String tempUsername;
    private String tempPassword;
    private String tempNickname;
    private String tempEmail;
    private String tempGender;

    private boolean waitingForSecurityQuestion;
    private boolean registrationFailed;

    public RegisterMenu(Map<String, User> users) {
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.users = users;
        this.waitingForSecurityQuestion = false;
        this.registrationFailed = false;
    }

    public void show() {
        System.out.println("\n========== REGISTER MENU ==========");
        System.out.println("Commands:");
        System.out.println("  register -u <username> -p <password> <confirm> -n <nickname> -e <email> -g <gender>");
        System.out.println("  pick question -q <number> -a <answer> -c <confirm>");
        System.out.println("  login");
        System.out.println("  exit");
        System.out.println("  help");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "register":
                handleRegister(parts);
                break;
            case "pick":
                handlePickQuestion(parts);
                break;
            case "login":
                if (waitingForSecurityQuestion) {
                    System.out.println("ERROR: Please complete security question first!");
                    System.out.println("Use: pick question -q <number> -a <answer> -c <confirm>");
                } else {
                    isRunning = false;
                }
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

    private void handleRegister(String[] parts) {
        waitingForSecurityQuestion = false;
        registrationFailed = false;

        if (parts.length < 9) {
            System.out.println("ERROR: Invalid format. Use: register -u <username> -p <password> <confirm> -n <nickname> -e <email> -g <gender>");
            System.out.println("Example: register -u ali -p Test@1234 Test@1234 -n alireza -e ali@gmail.com -g M");
            registrationFailed = true;
            return;
        }

        String username = getValue(parts, "-u");
        String password = getValue(parts, "-p");
        String confirm = getValueAfter(parts, "-p");
        String nickname = getValue(parts, "-n");
        String email = getValue(parts, "-e");
        String gender = getValue(parts, "-g");

        if (username == null || username.trim().isEmpty()) {
            System.out.println("ERROR: Username is required! Use -u <username>");
            registrationFailed = true;
            return;
        }
        if (password == null || password.trim().isEmpty()) {
            System.out.println("ERROR: Password is required! Use -p <password>");
            registrationFailed = true;
            return;
        }
        if (confirm == null || confirm.trim().isEmpty()) {
            System.out.println("ERROR: Password confirmation is required!");
            registrationFailed = true;
            return;
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            System.out.println("ERROR: Nickname is required! Use -n <nickname>");
            registrationFailed = true;
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            System.out.println("ERROR: Email is required! Use -e <email>");
            registrationFailed = true;
            return;
        }
        if (gender == null || gender.trim().isEmpty()) {
            System.out.println("ERROR: Gender is required! Use -g <male/female> or -g <M/F>");
            registrationFailed = true;
            return;
        }

        try {
            ValidationUtil.validateUsername(username);
            ValidationUtil.validatePassword(password);
            ValidationUtil.validatePasswordMatch(password, confirm);
            ValidationUtil.validateNickname(nickname);
            ValidationUtil.validateEmail(email);
            ValidationUtil.validateGender(gender);

            if (users.containsKey(username)) {
                System.out.println("ERROR: Username '" + username + "' already exists.");
                registrationFailed = true;
                return;
            }

            tempUsername = username;
            tempPassword = password;
            tempNickname = nickname;
            tempEmail = email;
            tempGender = gender;

            waitingForSecurityQuestion = true;

            System.out.println("\n✅ User data validated!");
            System.out.println("Now choose a security question:\n");
            showSecurityQuestions();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            registrationFailed = true;
        }
    }

    private void showSecurityQuestions() {
        System.out.println("\n========== SECURITY QUESTIONS ==========");
        for (SecurityQuestion q : SecurityQuestion.getAllQuestions()) {
            System.out.println(q);
        }
        System.out.println("========================================");
        System.out.println("Pick a question: pick question -q <number> -a <answer> -c <confirm>");
        System.out.print("> ");
    }

    private void handlePickQuestion(String[] parts) {
        if (!waitingForSecurityQuestion) {
            System.out.println("ERROR: Please register first using 'register' command.");
            return;
        }

        if (parts.length < 7) {
            System.out.println("ERROR: Invalid format. Use: pick question -q <number> -a <answer> -c <confirm>");
            System.out.println("Example: pick question -q 1 -a mydog -c mydog");
            return;
        }

        try {
            int qNumber = -1;
            String answer = null;
            String confirm = null;

            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals("-q") && i + 1 < parts.length) {
                    qNumber = Integer.parseInt(parts[i + 1]);
                }
                if (parts[i].equals("-a") && i + 1 < parts.length) {
                    answer = parts[i + 1];
                }
                if (parts[i].equals("-c") && i + 1 < parts.length) {
                    confirm = parts[i + 1];
                }
            }

            if (qNumber < 1 || qNumber > 7) {
                System.out.println("ERROR: Invalid question number. Must be 1-7.");
                return;
            }

            if (answer == null || answer.trim().isEmpty()) {
                System.out.println("ERROR: Answer cannot be empty.");
                return;
            }

            if (!answer.equals(confirm)) {
                System.out.println("ERROR: Security answers do not match.");
                return;
            }

            SecurityQuestion question = SecurityQuestion.fromNumber(qNumber);
            if (question == null) {
                System.out.println("ERROR: Invalid question number.");
                return;
            }

            String passwordHash = HashUtil.sha256(tempPassword);
            Gender userGender = Gender.fromString(tempGender);

            User newUser = new User(
                    tempUsername,
                    passwordHash,
                    tempNickname,
                    tempEmail,
                    userGender,
                    question,
                    answer
            );

            users.put(tempUsername, newUser);

            System.out.println("\n✅ Security answer verified!");
            System.out.println("✅ User registered successfully!");
            System.out.println("   Username: " + tempUsername);
            System.out.println("   Security Question: " + question.getQuestionText());
            System.out.println("   Please login to continue.");

            tempUsername = null;
            tempPassword = null;
            tempNickname = null;
            tempEmail = null;
            tempGender = null;
            waitingForSecurityQuestion = false;

            isRunning = false;

        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid question number. Must be a number (1-7).");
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

    private String getValueAfter(String[] parts, String flag) {
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals(flag) && i + 2 < parts.length) {
                return parts[i + 2];
            }
        }
        return null;
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  register -u <username> -p <password> <confirm> -n <nickname> -e <email> -g <gender>");
        System.out.println("  pick question -q <number> -a <answer> -c <confirm>");
        System.out.println("  login");
        System.out.println("  exit");
        System.out.println("  help");
        System.out.println("\nExample:");
        System.out.println("  register -u ali -p Test@1234 Test@1234 -n alireza -e ali@gmail.com -g M");
        System.out.println("  pick question -q 1 -a mydog -c mydog");
    }

    public boolean isRunning() {
        return isRunning;
    }

    public boolean isWaitingForSecurityQuestion() {
        return waitingForSecurityQuestion;
    }
}
