package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataLoader;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class LeaderboardMenu {

    private Scanner scanner;
    private boolean isRunning;

    // === وضعیت مرتب‌سازی فعلی (پیش‌فرض: stages نزولی) ===
    private String currentSortColumn = "stages";
    private String currentSortOrder = "desc";

    public LeaderboardMenu() {
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void show() {
        System.out.println("\n========== LEADERBOARD ==========");
        System.out.println("Commands:");
        System.out.println("  show                    - Show leaderboard");
        System.out.println("  sort <column> <asc|desc> - Sort by column");
        System.out.println("  back                    - Return to main menu");
        System.out.println("  exit                    - Exit game");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show":
                showLeaderboard();
                break;
            case "sort":
                if (parts.length >= 3) {
                    sortLeaderboard(parts[1], parts[2]);
                } else {
                    System.out.println("Usage: sort <column> <asc|desc>");
                    System.out.println("Columns: username, stages, coins, diamonds, mewo");
                }
                break;
            case "back":
                isRunning = false;
                break;
            case "exit":
                System.exit(0);
                break;
            default:
                System.out.println("ERROR: Unknown command.");
        }
    }

    private void showLeaderboard() {
        List<User> allUsers = new ArrayList<>(DataLoader.getUsers().values());

        if (allUsers.isEmpty()) {
            System.out.println("No users registered yet!");
            return;
        }

        // استفاده از وضعیت مرتب‌سازی فعلی
        Comparator<User> comparator = buildComparator(currentSortColumn, currentSortOrder.equalsIgnoreCase("asc"));
        // اگه به هر دلیلی comparator null بود (نباید بشه) fallback به stages نزولی
        if (comparator == null) {
            comparator = Comparator.comparing(User::getStagesCompleted).reversed();
        }
        allUsers.sort(comparator);

        System.out.println("\n========== LEADERBOARD ==========");
        System.out.println("Rank  Username     Stages  Coins   Diamonds  Mewo");
        System.out.println("----  ----------   ------  ------  --------  ----");

        int rank = 1;
        for (User user : allUsers) {
            if (rank > 10) break;
            String username = user.getUsername();
            if (username.length() > 12) username = username.substring(0, 12);
            System.out.printf("%-4d  %-12s %-6d %-6d %-8d %-4d%n",
                    rank++,
                    username,
                    user.getStagesCompleted(),
                    user.getCoins(),
                    user.getDiamonds(),
                    user.getMaxMewoPoint()
            );
        }
        System.out.println("===================================");
    }

    private void sortLeaderboard(String column, String order) {
        boolean ascending = order.equalsIgnoreCase("asc");
        Comparator<User> comparator = buildComparator(column.toLowerCase(), ascending);

        if (comparator == null) {
            System.out.println("Invalid column. Available: username, stages, coins, diamonds, mewo");
            return;
        }

        // آپدیت وضعیت مرتب‌سازی
        currentSortColumn = column.toLowerCase();
        currentSortOrder = order.toLowerCase();

        System.out.println("Sorted by " + currentSortColumn + " (" + currentSortOrder + ")");
        // حالا با همین تنظیمات جدید لیست رو نمایش بده
        showLeaderboard();
    }

    /**
     * ساختن Comparator بر اساس نام ستون و صعودی/نزولی
     */
    private Comparator<User> buildComparator(String column, boolean ascending) {
        Comparator<User> comp = switch (column) {
            case "username" -> Comparator.comparing(User::getUsername);
            case "stages" -> Comparator.comparing(User::getStagesCompleted);
            case "coins" -> Comparator.comparing(User::getCoins);
            case "diamonds" -> Comparator.comparing(User::getDiamonds);
            case "mewo" -> Comparator.comparing(User::getMaxMewoPoint);
            default -> null;
        };

        if (comp != null && !ascending) {
            comp = comp.reversed();
        }
        return comp;
    }

    public boolean isRunning() {
        return isRunning;
    }
}
