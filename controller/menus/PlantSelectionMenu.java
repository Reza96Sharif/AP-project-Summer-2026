package Ap.Sut.controller.menus;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.user.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class PlantSelectionMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;
    private List<String> selectedPlants;
    private int maxPlants;
    private List<String> lockedPlants; // ← لیست گیاهان قفل‌شده

    public PlantSelectionMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.selectedPlants = new ArrayList<>();
        this.maxPlants = 8;
        this.lockedPlants = new ArrayList<>(); // ← مقداردهی اولیه
    }

    // ========== متد جدید برای تنظیم گیاهان قفل‌شده ==========
    public void setLockedPlants(String[] locked) {
        if (locked != null) {
            this.lockedPlants = Arrays.asList(locked);
            System.out.println("🔒 Locked plants for this stage: " + String.join(", ", lockedPlants));
        }
    }

    public void show() {
        System.out.println("\n========== PLANT SELECTION MENU ==========");
        System.out.println("Choose up to " + maxPlants + " plants for this stage");
        System.out.println("Current selection (" + selectedPlants.size() + "/" + maxPlants + "):");
        if (selectedPlants.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (String p : selectedPlants) {
                System.out.println("  - " + p);
            }
        }
        System.out.println("\nCommands:");
        System.out.println("  show [available]  - Show all plants or available plants");
        System.out.println("  add -t <type>     - Add a plant to your selection");
        System.out.println("  remove -t <type>  - Remove a plant from your selection");
        System.out.println("  boost -t <type>   - Boost a plant (costs 2 diamonds)");
        System.out.println("  start             - Start the game with selected plants");
        System.out.println("  back              - Return to game menu");
        System.out.println("  exit              - Exit game");
        System.out.println("  help              - Show this help");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show":
                if (parts.length > 1 && parts[1].equals("available")) {
                    showAvailablePlants();
                } else {
                    showAllPlants();
                }
                break;
            case "add":
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    addPlant(parts[2]);
                } else {
                    System.out.println("Usage: add -t <plant_type>");
                }
                break;
            case "remove":
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    removePlant(parts[2]);
                } else {
                    System.out.println("Usage: remove -t <plant_type>");
                }
                break;
            case "boost":
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    boostPlant(parts[2]);
                } else {
                    System.out.println("Usage: boost -t <plant_type>");
                }
                break;
            case "start":
                startGame();
                break;
            case "back":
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

    // ==================== نمایش گیاهان ====================

    private void showAllPlants() {
        System.out.println("\n========== ALL PLANTS ==========");
        String[] allPlants = PlantFactory.getAllPlantNames() ;
        for (String name : allPlants) {
            boolean isUnlocked = currentUser.isPlantUnlocked(name);
            String status = isUnlocked ? "[✓]" : "[LOCKED]";
            boolean isLockedForStage = lockedPlants.contains(name);
            String locked = isLockedForStage ? " 🔒" : "";
            boolean isSelected = selectedPlants.contains(name);
            String selected = isSelected ? " ★" : "";
            Plant plant = PlantFactory.createPlant(name);
            if (plant != null) {
                System.out.println("  " + status + " " + name + " (Cost: " + plant.getSunCost() + " sun)" + locked + selected);
            }
        }
        System.out.println("==================================");
    }

    private void showAvailablePlants() {
        System.out.println("\n========== AVAILABLE PLANTS ==========");
        String[] allPlants = PlantFactory.getAllPlantNames();
        boolean hasAvailable = false;
        for (String name : allPlants) {
            if (currentUser.isPlantUnlocked(name)) {
                boolean isLockedForStage = lockedPlants.contains(name);
                String locked = isLockedForStage ? " [🔒 LOCKED FOR THIS STAGE]" : "";
                boolean isSelected = selectedPlants.contains(name);
                String selected = isSelected ? " [SELECTED]" : "";
                Plant plant = PlantFactory.createPlant(name);
                if (plant != null) {
                    System.out.println("  ✅ " + name + " (Cost: " + plant.getSunCost() + " sun)" + locked + selected);
                    hasAvailable = true;
                }
            }
        }
        if (!hasAvailable) {
            System.out.println("  No plants available! Please unlock some plants first.");
        }
        System.out.println("=======================================");
    }

    // ==================== مدیریت انتخاب ====================

    private void addPlant(String plantType) {
        if (selectedPlants.size() >= maxPlants) {
            System.out.println("❌ Maximum " + maxPlants + " plants already selected!");
            return;
        }
        if (!currentUser.isPlantUnlocked(plantType)) {
            System.out.println("❌ Plant not unlocked: " + plantType);
            return;
        }
        // ========== چک کردن قفل برای این مرحله ==========
        if (lockedPlants.contains(plantType)) {
            System.out.println("❌ Plant is locked for this stage: " + plantType);
            return;
        }
        if (selectedPlants.contains(plantType)) {
            System.out.println("❌ Plant already selected: " + plantType);
            return;
        }
        selectedPlants.add(plantType);
        System.out.println("✅ Plant added to selection: " + plantType);
    }

    private void removePlant(String plantType) {
        if (!selectedPlants.contains(plantType)) {
            System.out.println("❌ Plant not in selection: " + plantType);
            return;
        }
        selectedPlants.remove(plantType);
        System.out.println("✅ Plant removed from selection: " + plantType);
    }

    private void boostPlant(String plantType) {
        if (!selectedPlants.contains(plantType)) {
            System.out.println("❌ Plant not in selection: " + plantType);
            return;
        }
        if (currentUser.getDiamonds() < 2) {
            System.out.println("ERROR: Not enough diamonds! Need 2 diamonds.");
            return;
        }
        currentUser.spendDiamonds(2);
        System.out.println("✅ Plant boosted: " + plantType + " (cost: 2 diamonds)");
    }

    private void startGame() {
        if (selectedPlants.isEmpty()) {
            System.out.println("❌ Please select at least one plant!");
            return;
        }
        System.out.println("🚀 Game starting with selected plants: " + selectedPlants);
        isRunning = false;
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show [available]  - Show all plants or available plants");
        System.out.println("  add -t <type>     - Add a plant to your selection");
        System.out.println("  remove -t <type>  - Remove a plant from your selection");
        System.out.println("  boost -t <type>   - Boost a plant (costs 2 diamonds)");
        System.out.println("  start             - Start the game with selected plants");
        System.out.println("  back              - Return to game menu");
        System.out.println("  exit              - Exit game");
        System.out.println("  help              - Show this help");
    }

    // ==================== GETTERS ====================

    public List<String> getSelectedPlants() {
        return selectedPlants;
    }

    public boolean isRunning() {
        return isRunning;
    }
}
