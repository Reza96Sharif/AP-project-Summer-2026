package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;

import java.util.Scanner;

public class ShopMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;

    public ShopMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void show() {
        System.out.println("\n========== SHOP ==========");
        System.out.println("Coins: " + currentUser.getCoins() + " | Diamonds: " + currentUser.getDiamonds());
        System.out.println("\nItems:");
        System.out.println("  1. Gold (Pot)       - 2000 coins (Unlock greenhouse slot)");
        System.out.println("  2. Plant Food       - 3 diamonds (Max 3)");
        System.out.println("  3. Random Seed      - 1000 coins (5 packets)");
        System.out.println("  4. Selected Seed    - 5 diamonds (10 packets)");
        System.out.println("  5. Currency Exchange - 5 diamonds -> 500 coins");
        System.out.println("\nCommands:");
        System.out.println("  list                 - Show items");
        System.out.println("  daily                - Show daily offer");
        System.out.println("  buy -i <id> -n <count> [-t <type>] - Buy item");
        System.out.println("  back                 - Return to main menu");
        System.out.println("  exit                 - Exit game");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "list" -> showItems();
            case "daily" -> showDailyOffer();
            case "buy" -> handleBuy(parts);
            case "back" -> isRunning = false;
            case "exit" -> System.exit(0);
            default -> System.out.println("ERROR: Unknown command.");
        }
    }

    private void showItems() {
        System.out.println("\n========== SHOP ITEMS ==========");
        System.out.println("  1. Gold (Pot)       - 2000 coins");
        System.out.println("  2. Plant Food       - 3 diamonds");
        System.out.println("  3. Random Seed      - 1000 coins (5 packets)");
        System.out.println("  4. Selected Seed    - 5 diamonds (10 packets)");
        System.out.println("  5. Currency Exchange - 5 diamonds -> 500 coins");
        System.out.println("=================================");
    }

    private void showDailyOffer() {
        System.out.println("\n========== DAILY OFFER ==========");
        System.out.println("  🎁 Special Seed Packet");
        System.out.println("  Random plant (10 packets)");
        System.out.println("  Original price: 2000 coins");
        System.out.println("  DISCOUNT: 20% OFF!");
        System.out.println("  Today's price: 1600 coins");
        System.out.println("  (One time purchase only)");
        System.out.println("=================================");
    }

    private void handleBuy(String[] parts) {
        String itemId = getValue(parts, "-i");
        String countStr = getValue(parts, "-n");
        String type = getValue(parts, "-t");

        if (itemId == null || countStr == null) {
            System.out.println("ERROR: Missing item or count. Use: buy -i <id> -n <count> [-t <type>]");
            return;
        }
        int count;
        try {
            count = Integer.parseInt(countStr);
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid count.");
            return;
        }

        switch (itemId) {
            case "1" -> buyGold(count);
            case "2" -> buyPlantFood(count);
            case "3" -> buyRandomSeed(count);
            case "4" -> {
                if (type == null) {
                    System.out.println("ERROR: Selected seed requires -t <plant_type>");
                    return;
                }
                buySelectedSeed(count, type);
            }
            case "5" -> exchangeCurrency(count);
            default -> System.out.println("ERROR: Invalid item ID.");
        }
    }

    private void buyGold(int count) {
        int cost = 2000 * count;
        if (currentUser.getCoins() < cost) {
            System.out.println("ERROR: Not enough coins! Need " + cost);
            return;
        }
        currentUser.spendCoins(cost);
        DataSaver.saveUsers();
        System.out.println("Bought " + count + " gold (pot)!");
        System.out.println("Greenhouse slots unlocked!");
        System.out.println("💾 Progress saved!");
    }

    private void buyPlantFood(int count) {
        int cost = 3 * count;
        if (currentUser.getDiamonds() < cost) {
            System.out.println("ERROR: Not enough diamonds! Need " + cost);
            return;
        }
        if (currentUser.getPlantFoods() + count > 3) {
            System.out.println("ERROR: Maximum plant foods is 3! You have " + currentUser.getPlantFoods());
            return;
        }
        currentUser.spendDiamonds(cost);
        currentUser.setPlantFoods(currentUser.getPlantFoods() + count);
        DataSaver.saveUsers();
        System.out.println("Bought " + count + " plant food!");
        System.out.println("💾 Progress saved!");
    }

    private void buyRandomSeed(int count) {
        int cost = 1000 * count;
        if (currentUser.getCoins() < cost) {
            System.out.println("ERROR: Not enough coins! Need " + cost);
            return;
        }
        currentUser.spendCoins(cost);
        DataSaver.saveUsers();
        System.out.println("Bought " + (count * 5) + " random seed packets!");
        System.out.println("💾 Progress saved!");
    }

    private void buySelectedSeed(int count, String type) {
        int cost = 5 * count;
        if (currentUser.getDiamonds() < cost) {
            System.out.println("ERROR: Not enough diamonds! Need " + cost);
            return;
        }
        if (!currentUser.isPlantUnlocked(type)) {
            System.out.println("ERROR: Plant not unlocked: " + type);
            return;
        }
        currentUser.spendDiamonds(cost);
        DataSaver.saveUsers();
        System.out.println("Bought " + (count * 10) + " seed packets for " + type + "!");
        System.out.println("💾 Progress saved!");
    }

    private void exchangeCurrency(int count) {
        int cost = 5 * count;
        if (currentUser.getDiamonds() < cost) {
            System.out.println("ERROR: Not enough diamonds! Need " + cost);
            return;
        }
        currentUser.spendDiamonds(cost);
        currentUser.addCoins(500 * count);
        DataSaver.saveUsers();
        System.out.println("Exchanged " + cost + " diamonds for " + (500 * count) + " coins!");
        System.out.println("💾 Progress saved!");
    }

    private String getValue(String[] parts, String flag) {
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals(flag)) return parts[i + 1];
        }
        return null;
    }

    public boolean isRunning() { return isRunning; }
}
