package Ap.Sut.controller.menus;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;

import java.util.Scanner;

public class CollectionMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;

    public CollectionMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void show() {
        System.out.println("\n========== COLLECTION MENU ==========");
        System.out.println("Type 'help' to see available commands.");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String[] parts = input.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show-plants" -> showUserPlants();
            case "show-all-plants" -> showAllPlants();
            case "show-zombies" -> showUserZombies();
            case "show-all-zombies" -> showAllZombies();
            case "show-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    showPlantDetails(parts[2]);
                } else {
                    System.out.println("Usage: show-plant -p <plant_name>");
                }
            }
            case "show-zombie" -> {
                if (parts.length >= 3 && parts[1].equals("-z")) {
                    showZombieDetails(parts[2]);
                } else {
                    System.out.println("Usage: show-zombie -z <zombie_name>");
                }
            }
            case "upgrade-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    upgradePlant(parts[2]);
                } else {
                    System.out.println("Usage: upgrade-plant -p <plant_name>");
                }
            }
            case "purchase-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    purchasePlant(parts[2]);
                } else {
                    System.out.println("Usage: purchase-plant -p <plant_name>");
                }
            }
            case "back" -> isRunning = false;
            case "exit" -> System.exit(0);
            case "help" -> showHelp();
            default -> System.out.println("Unknown command. Type 'help' for available commands.");
        }
    }

    private void showHelp() {
        System.out.println("""
                \nCommands:
                  show-plants          - Show your unlocked plants
                  show-all-plants      - Show all plants in game
                  show-zombies         - Show zombies you've seen
                  show-all-zombies     - Show all zombies in game
                  show-plant -p <name> - Show plant details
                  show-zombie -z <name> - Show zombie details
                  upgrade-plant -p <name> - Upgrade a plant
                  purchase-plant -p <name> - Purchase a plant
                  back                 - Return to game menu
                  exit                 - Exit game
                  help                 - Show this help""");
    }

    private void showUserPlants() {
        System.out.println("\n========== YOUR PLANTS ==========");
        if (currentUser.getUnlockedPlants().isEmpty()) {
            System.out.println("You haven't unlocked any plants yet!");
            return;
        }
        for (String plantName : currentUser.getUnlockedPlants()) {
            Plant plant = PlantFactory.createPlant(plantName);
            if (plant != null) {
                int seedPackets = currentUser.getSeedPackets(plantName);
                System.out.println("  - " + plantName + " (Level " + plant.getLevel() +
                        ", Seed Packets: " + seedPackets + ")");
            }
        }
        System.out.println("==================================");
    }

    private void showAllPlants() {
        System.out.println("\n========== ALL PLANTS ==========");
        for (String name : PlantFactory.getAllPlantNames()) {
            boolean isUnlocked = currentUser.isPlantUnlocked(name);
            String status = isUnlocked ? "[✓]" : "[LOCKED]";
            Plant plant = PlantFactory.createPlant(name);
            if (plant != null) {
                System.out.println("  " + status + " " + name +
                        " (Cost: " + plant.getSunCost() + " sun, Cat: " + plant.getCategory() + ")");
            }
        }
        System.out.println("==================================");
    }

    private void showUserZombies() {
        System.out.println("\n========== ZOMBIES SEEN ==========");
        if (currentUser.getSeenZombies().isEmpty()) {
            System.out.println("You haven't seen any zombies yet!");
            return;
        }
        for (String zombieName : currentUser.getSeenZombies()) {
            System.out.println("  - " + zombieName);
        }
        System.out.println("==================================");
    }

    private void showAllZombies() {
        System.out.println("\n========== ALL ZOMBIES ==========");
        for (String name : ZombieFactory.getAllZombieNames()) {
            boolean isSeen = currentUser.isZombieSeen(name);
            String status = isSeen ? "[✓]" : "[?]";
            Zombie zombie = ZombieFactory.createZombie(name);
            if (zombie != null) {
                System.out.println("  " + status + " " + name +
                        " (Health: " + zombie.getMaxHealth() + ", Speed: " + zombie.getSpeed() + ")");
            }
        }
        System.out.println("==================================");
    }

    private void showPlantDetails(String plantName) {
        Plant plant = PlantFactory.createPlant(plantName);
        if (plant == null) {
            System.out.println("Plant not found: " + plantName);
            return;
        }
        System.out.println("\n========== PLANT DETAILS ==========");
        System.out.println("  Name        : " + plant.getName());
        System.out.println("  Category    : " + plant.getCategory());
        System.out.println("  Sun Cost    : " + plant.getSunCost());
        System.out.println("  Health      : " + plant.getMaxHealth());
        System.out.println("  Damage      : " + plant.getDamage());
        System.out.println("  Cooldown    : " + plant.getCooldown() + " ticks");
        System.out.println("  Level       : " + plant.getLevel());
        System.out.println("  Tags        : " + plant.getTags());
        System.out.println("  Unlocked    : " + (plant.isUnlocked() ? "Yes" : "No"));
        int seedPackets = currentUser.getSeedPackets(plantName);
        System.out.println("  Seed Packets: " + seedPackets);
        System.out.println("  Upgrade Cost: " + plant.getUpgradeCostCoins() + " coins, " +
                plant.getUpgradeCostSeedPackets() + " seed packets");
        System.out.println("====================================");
    }

    private void showZombieDetails(String zombieName) {
        Zombie zombie = ZombieFactory.createZombie(zombieName);
        if (zombie == null) {
            System.out.println("Zombie not found: " + zombieName);
            return;
        }
        System.out.println("\n========== ZOMBIE DETAILS ==========");
        System.out.println("  Name        : " + zombie.getName());
        System.out.println("  Health      : " + zombie.getMaxHealth());
        System.out.println("  Speed       : " + zombie.getSpeed());
        System.out.println("  Damage      : " + zombie.getDamage());
        System.out.println("  Wave Cost   : " + zombie.getWaveCost());
        System.out.println("  Seen        : " + (currentUser.isZombieSeen(zombieName) ? "Yes" : "No"));
        if (!zombie.getArmors().isEmpty()) {
            System.out.println("  Armors      :");
            for (var armor : zombie.getArmors()) {
                System.out.println("    - " + armor.getType() + " (HP: " + armor.getMaxHealth() + ")");
            }
        }
        System.out.println("=====================================");
    }

    private void upgradePlant(String plantName) {
        if (!currentUser.isPlantUnlocked(plantName)) {
            System.out.println("Plant not unlocked: " + plantName);
            return;
        }
        Plant plant = PlantFactory.createPlant(plantName);
        if (plant == null) {
            System.out.println("Plant not found: " + plantName);
            return;
        }
        int coinCost = plant.getUpgradeCostCoins();
        int packetCost = plant.getUpgradeCostSeedPackets();

        if (currentUser.getCoins() < coinCost) {
            System.out.println("Not enough coins! Need " + coinCost + " (have " + currentUser.getCoins() + ")");
            return;
        }
        int userSeedPackets = currentUser.getSeedPackets(plantName);
        if (userSeedPackets < packetCost) {
            System.out.println("Not enough seed packets! Need " + packetCost + " (have " + userSeedPackets + ")");
            return;
        }

        currentUser.spendCoins(coinCost);
        currentUser.useSeedPackets(plantName, packetCost);
        plant.upgrade();
         DataSaver.saveUsers(); // ========== ذخیره‌سازی ==========
        System.out.println("Plant upgraded successfully!");
        System.out.println("  " + plantName + " is now Level " + plant.getLevel());
        System.out.println("  New stats: Health: " + plant.getMaxHealth() + ", Damage: " + plant.getDamage());
        System.out.println("💾 Progress saved!");
    }

    private void purchasePlant(String plantName) {
        if (currentUser.isPlantUnlocked(plantName)) {
            System.out.println("Plant already unlocked: " + plantName);
            return;
        }
        Plant plant = PlantFactory.createPlant(plantName);
        if (plant == null) {
            System.out.println("Plant not found: " + plantName);
            return;
        }
        int cost = 2000;
        if (currentUser.getCoins() < cost) {
            System.out.println("Not enough coins! Need " + cost + " (have " + currentUser.getCoins() + ")");
            return;
        }
        currentUser.spendCoins(cost);
        currentUser.addUnlockedPlant(plantName);
        currentUser.addSeedPackets(plantName, 5);
        DataSaver.saveUsers(); // ========== ذخیره‌سازی ==========
        System.out.println("Plant purchased successfully: " + plantName);
        System.out.println("You received 5 bonus seed packets!");
        System.out.println("💾 Progress saved!");
    }

    public boolean isRunning() { return isRunning; }
}
