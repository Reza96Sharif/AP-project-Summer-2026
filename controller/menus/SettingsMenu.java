package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;

import java.util.Scanner;

public class SettingsMenu {

    private Scanner scanner;
    private boolean isRunning;
    private User currentUser;

    public SettingsMenu(User user) {
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.currentUser = user;
    }

    public void show() {
        System.out.println("\n========== SETTINGS MENU ==========");
        System.out.println("Current Difficulty: " + currentUser.getDifficultyLevel() + " (1-5)");
        System.out.println("\nCommands:");
        System.out.println("  change-difficulty -l <1-5>  - Change difficulty");
        System.out.println("  show                        - Show current settings");
        System.out.println("  back                        - Return to main menu");
        System.out.println("  exit                        - Exit game");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "change-difficulty" -> {
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    try {
                        int level = Integer.parseInt(parts[2]);
                        changeDifficulty(level);
                    } catch (NumberFormatException e) {
                        System.out.println("ERROR: Invalid difficulty level!");
                    }
                } else {
                    System.out.println("Usage: change-difficulty -l <1-5>");
                }
            }
            case "show" -> showSettings();
            case "back" -> isRunning = false;
            case "exit" -> System.exit(0);
            default -> System.out.println("Unknown command. Type 'help' for available commands.");
        }
    }

    private void changeDifficulty(int level) {
        if (level < 1 || level > 5) {
            System.out.println("ERROR: Difficulty must be between 1 and 5!");
            return;
        }
        currentUser.setDifficultyLevel(level);
        DataSaver.saveUsers();
        System.out.println("Difficulty changed to: " + level);
        showDifficultyEffects(level);
        System.out.println("💾 Progress saved!");
    }

    private void showDifficultyEffects(int level) {
        double multiplier = 1.0 + ((level - 3) * 0.2);
        System.out.println("\nDifficulty Effects:");
        System.out.println("  Zombie HP    : x" + String.format("%.1f", multiplier));
        System.out.println("  Zombie Damage: x" + String.format("%.1f", multiplier));
        System.out.println("  Zombie Speed : x" + String.format("%.1f", multiplier));
        double sunRate = 1.0 - ((level - 3) * 0.05);
        System.out.println("  Sun Drop Rate: x" + String.format("%.1f", Math.max(sunRate, 0.5)));
        double gameSpeed = 1.0 + ((level - 3) * 0.05);
        System.out.println("  Game Speed   : x" + String.format("%.1f", gameSpeed));
        System.out.println();
    }

    private void showSettings() {
        System.out.println("\n========== CURRENT SETTINGS ==========");
        System.out.println("  Difficulty Level     : " + currentUser.getDifficultyLevel() + " / 5");
        double hpMult = 1.0 + ((currentUser.getDifficultyLevel() - 3) * 0.2);
        double dmgMult = 1.0 + ((currentUser.getDifficultyLevel() - 3) * 0.2);
        double sunMult = Math.max(1.0 - ((currentUser.getDifficultyLevel() - 3) * 0.05), 0.5);
        double speedMult = 1.0 + ((currentUser.getDifficultyLevel() - 3) * 0.05);
        System.out.println("  Zombie HP Multiplier : x" + String.format("%.1f", hpMult));
        System.out.println("  Zombie Damage Multi  : x" + String.format("%.1f", dmgMult));
        System.out.println("  Sun Drop Rate Multi  : x" + String.format("%.1f", sunMult));
        System.out.println("  Game Speed Multi     : x" + String.format("%.1f", speedMult));
        System.out.println("=======================================");
    }

    public boolean isRunning() { return isRunning; }
}
