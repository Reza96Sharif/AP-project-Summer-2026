package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.util.HashUtil;
import Ap.Sut.model.util.ValidationUtil;
import Ap.Sut.model.repository.DataSaver;

import java.util.Scanner;

public class ProfileMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;

    public ProfileMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void show() {
        System.out.println("\n========== PROFILE MENU ==========");
        System.out.println("Commands:");
        System.out.println("  show-info                    - Show user info");
        System.out.println("  change-username -u <name>    - Change username");
        System.out.println("  change-nickname -u <name>    - Change nickname");
        System.out.println("  change-email -e <email>      - Change email");
        System.out.println("  change-password -p <new> -o <old> - Change password");
        System.out.println("  back                         - Return to main menu");
        System.out.println("  exit                         - Exit game");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show-info" -> showUserInfo();
            case "change-username" -> {
                if (parts.length >= 3 && parts[1].equals("-u")) {
                    changeUsername(parts[2]);
                } else {
                    System.out.println("Usage: change-username -u <new_username>");
                }
            }
            case "change-nickname" -> {
                if (parts.length >= 3 && parts[1].equals("-u")) {
                    changeNickname(parts[2]);
                } else {
                    System.out.println("Usage: change-nickname -u <new_nickname>");
                }
            }
            case "change-email" -> {
                if (parts.length >= 3 && parts[1].equals("-e")) {
                    changeEmail(parts[2]);
                } else {
                    System.out.println("Usage: change-email -e <new_email>");
                }
            }
            case "change-password" -> {
                if (parts.length >= 5 && parts[1].equals("-p") && parts[3].equals("-o")) {
                    changePassword(parts[2], parts[4]);
                } else {
                    System.out.println("Usage: change-password -p <new_password> -o <old_password>");
                }
            }
            case "back" -> isRunning = false;
            case "exit" -> System.exit(0);
            default -> System.out.println("Unknown command.");
        }
    }

    private void showUserInfo() {
        System.out.println("\n========================================");
        System.out.println("  USER PROFILE");
        System.out.println("========================================");
        System.out.println("  Username        : " + currentUser.getUsername());
        System.out.println("  Nickname        : " + currentUser.getNickname());
        System.out.println("  Email           : " + currentUser.getEmail());
        System.out.println("  Gender          : " + currentUser.getGender());
        System.out.println("  Coins           : " + currentUser.getCoins());
        System.out.println("  Diamonds        : " + currentUser.getDiamonds());
        System.out.println("  Plant Foods     : " + currentUser.getPlantFoods() + "/3");
        System.out.println("  Games Played    : " + currentUser.getTotalGamesPlayed());
        System.out.println("  Stages Completed: " + currentUser.getStagesCompleted());
        System.out.println("  Max Mewo Points : " + currentUser.getMaxMewoPoint());
        System.out.println("  Plants Unlocked : " + currentUser.getUnlockedPlants().size());
        System.out.println("  Zombies Seen    : " + currentUser.getSeenZombies().size());
        System.out.println("  Difficulty Level: " + currentUser.getDifficultyLevel());
        System.out.println("========================================");
    }

    private void changeUsername(String newUsername) {
        try {
            ValidationUtil.validateUsername(newUsername);
            currentUser.setUsername(newUsername);
            DataSaver.saveUsers();
            System.out.println("Username changed to: " + newUsername);
            System.out.println("💾 Progress saved!");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void changeNickname(String newNickname) {
        try {
            ValidationUtil.validateNickname(newNickname);
            currentUser.setNickname(newNickname);
            DataSaver.saveUsers();
            System.out.println("Nickname changed to: " + newNickname);
            System.out.println("💾 Progress saved!");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void changeEmail(String newEmail) {
        try {
            ValidationUtil.validateEmail(newEmail);
            currentUser.setEmail(newEmail);
            DataSaver.saveUsers();
            System.out.println("Email changed to: " + newEmail);
            System.out.println("💾 Progress saved!");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void changePassword(String newPassword, String oldPassword) {
        try {
            String oldHash = HashUtil.sha256(oldPassword);
            if (!currentUser.getPasswordHash().equals(oldHash)) {
                System.out.println("ERROR: Old password is incorrect!");
                return;
            }
            ValidationUtil.validatePassword(newPassword);
            currentUser.setPasswordHash(HashUtil.sha256(newPassword));
            DataSaver.saveUsers();
            System.out.println("Password changed successfully!");
            System.out.println("💾 Progress saved!");
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    public boolean isRunning() { return isRunning; }
}
