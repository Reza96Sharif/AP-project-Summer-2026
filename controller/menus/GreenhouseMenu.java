package Ap.Sut.controller.menus;

import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;

import java.util.Scanner;

public class GreenhouseMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;
    private String[][] greenhouse;

    public GreenhouseMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.greenhouse = new String[4][5];
        initializeGreenhouse();
    }

    private void initializeGreenhouse() {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 5; c++) {
                greenhouse[r][c] = "EMPTY";
            }
        }
        // Some pots are locked initially
        for (int c = 0; c < 5; c++) {
            greenhouse[0][c] = "LOCKED";
        }
    }

    public void show() {
        System.out.println("\n========== GREENHOUSE ==========");
        showGreenhouseStatus();
        System.out.println("\nCommands:");
        System.out.println("  show                     - Show greenhouse status");
        System.out.println("  plant at (<x>, <y>)      - Plant in pot");
        System.out.println("  collect (<x>, <y>)       - Collect grown plant");
        System.out.println("  grow (<x>, <y>)          - Speed up growth (with diamonds)");
        System.out.println("  back                     - Return to main menu");
        System.out.println("  exit                     - Exit game");
        System.out.print("> ");
    }

    private void showGreenhouseStatus() {
        System.out.println("\n========== GREENHOUSE STATUS ==========");
        for (int r = 0; r < 4; r++) {
            System.out.print("Row " + (r+1) + ": ");
            for (int c = 0; c < 5; c++) {
                String status = greenhouse[r][c];
                String display = switch (status) {
                    case "LOCKED" -> "[🔒]";
                    case "EMPTY" -> "[  ]";
                    case "GROWING" -> "[🌱]";
                    case "READY" -> "[🌻]";
                    default -> "[??]";
                };
                System.out.print(display + " ");
            }
            System.out.println();
        }
        System.out.println("========================================");
        System.out.println("🔒 = Locked | [  ] = Empty | 🌱 = Growing | 🌻 = Ready to collect");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show" -> showGreenhouseStatus();
            case "plant" -> {
                if (parts.length >= 3 && parts[1].equals("at")) {
                    plantInPot(parts[2]);
                } else {
                    System.out.println("Usage: plant at (<x>, <y>)");
                }
            }
            case "collect" -> {
                if (parts.length >= 2) {
                    collectPlant(parts[1]);
                } else {
                    System.out.println("Usage: collect (<x>, <y>)");
                }
            }
            case "grow" -> {
                if (parts.length >= 2) {
                    growPlant(parts[1]);
                } else {
                    System.out.println("Usage: grow (<x>, <y>)");
                }
            }
            case "back" -> isRunning = false;
            case "exit" -> System.exit(0);
            default -> System.out.println("ERROR: Unknown command.");
        }
    }

    private void plantInPot(String location) {
        int[] coords = parseLocation(location);
        if (coords == null) return;
        int x = coords[0], y = coords[1];

        if (y < 0 || y >= 4 || x < 0 || x >= 5) {
            System.out.println("ERROR: Invalid position!");
            return;
        }
        String status = greenhouse[y][x];
        if (status.equals("LOCKED")) {
            System.out.println("ERROR: This pot is locked! Buy unlock in shop.");
            return;
        }
        if (!status.equals("EMPTY")) {
            System.out.println("ERROR: Pot is not empty!");
            return;
        }
        String[] plants = PlantFactory.getAllPlantNames();
        String randomPlant = plants[(int)(Math.random() * plants.length)];
        greenhouse[y][x] = "GROWING";
        System.out.println("Planted " + randomPlant + " at (" + x + ", " + y + ")");
        System.out.println("It will be ready in 2 hours (game time).");
    }

    private void collectPlant(String location) {
        int[] coords = parseLocation(location);
        if (coords == null) return;
        int x = coords[0], y = coords[1];

        if (y < 0 || y >= 4 || x < 0 || x >= 5) {
            System.out.println("ERROR: Invalid position!");
            return;
        }
        String status = greenhouse[y][x];
        if (!status.equals("READY")) {
            System.out.println("ERROR: Plant is not ready yet! Status: " + status);
            return;
        }
        int reward = 500 + (int)(Math.random() * 500);
        currentUser.addCoins(reward);
        greenhouse[y][x] = "EMPTY";
        DataSaver.saveUsers();
        System.out.println("Collected plant! Earned " + reward + " coins!");
        System.out.println("💾 Progress saved!");
    }

    private void growPlant(String location) {
        int[] coords = parseLocation(location);
        if (coords == null) return;
        int x = coords[0], y = coords[1];

        if (y < 0 || y >= 4 || x < 0 || x >= 5) {
            System.out.println("ERROR: Invalid position!");
            return;
        }
        String status = greenhouse[y][x];
        if (!status.equals("GROWING")) {
            System.out.println("ERROR: Plant is not growing! Status: " + status);
            return;
        }
        int cost = 3;
        if (currentUser.getDiamonds() < cost) {
            System.out.println("ERROR: Not enough diamonds! Need " + cost);
            return;
        }
        currentUser.spendDiamonds(cost);
        greenhouse[y][x] = "READY";
        DataSaver.saveUsers();
        System.out.println("Growth accelerated! Plant is now ready!");
        System.out.println("💾 Progress saved!");
    }

    private int[] parseLocation(String location) {
        String cleaned = location.replaceAll("[()]", "");
        String[] parts = cleaned.split(",");
        if (parts.length != 2) {
            System.out.println("ERROR: Invalid location format. Use: (x, y)");
            return null;
        }
        try {
            return new int[]{Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())};
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid numbers.");
            return null;
        }
    }

    public boolean isRunning() { return isRunning; }
}
