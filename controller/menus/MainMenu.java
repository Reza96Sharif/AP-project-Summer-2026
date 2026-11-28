package Ap.Sut.controller.menus;

import Ap.Sut.model.user.User;
import Ap.Sut.model.repository.DataSaver;

import java.util.Scanner;

public class MainMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;

    public MainMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
    }

    public void show() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("Welcome, " + currentUser.getNickname() + "!");
        System.out.println("Coins: " + currentUser.getCoins() + " | Diamonds: " + currentUser.getDiamonds());
        System.out.println("\nCommands:");
        System.out.println("  play          - Enter game menu");
        System.out.println("  settings      - Change game settings");
        System.out.println("  news          - View news");
        System.out.println("  profile       - View/Edit profile");
        System.out.println("  collection    - View collection");
        System.out.println("  travel        - Travel log (Quests & Mini-games)");
        System.out.println("  leaderboard   - View leaderboard");
        System.out.println("  shop          - Enter shop");
        System.out.println("  greenhouse    - Enter greenhouse");
        System.out.println("  logout        - Logout");
        System.out.println("  exit          - Exit game");
        System.out.println("  help          - Show help");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String command = input.trim().toLowerCase();

        switch (command) {
            case "play":
                GameMenu gameMenu = new GameMenu(currentUser);
                gameMenu.show();
                break;
            case "settings":
                // ========== اصلاح: ارسال currentUser به SettingsMenu ==========
                SettingsMenu settingsMenu = new SettingsMenu(currentUser);
                settingsMenu.show();
                break;
            case "news":
                NewsMenu newsMenu = new NewsMenu(currentUser);
                newsMenu.show();
                break;
            case "profile":
                ProfileMenu profileMenu = new ProfileMenu(currentUser);
                profileMenu.show();
                break;
            case "collection":
                CollectionMenu collectionMenu = new CollectionMenu(currentUser);
                collectionMenu.show();
                break;
            case "travel":
                System.out.println("Travel log menu coming soon!");
                break;
            case "leaderboard":
                LeaderboardMenu leaderboardMenu = new LeaderboardMenu();
                leaderboardMenu.show();
                break;
            case "shop":
                ShopMenu shopMenu = new ShopMenu(currentUser);
                shopMenu.show();
                break;
            case "greenhouse":
                GreenhouseMenu greenhouseMenu = new GreenhouseMenu(currentUser);
                greenhouseMenu.show();
                break;
            case "login":
                System.out.println("❌ ERROR: You are already logged in! Use 'logout' first.");
                break;
            case "forget":
                System.out.println("❌ ERROR: Please logout first, then use 'forget password' from login menu.");
                break;
            case "pick":
                System.out.println("❌ ERROR: You are already logged in! Security questions are for registration only.");
                break;
            case "logout":
                currentUser.setLoggedIn(false);
                currentUser.setStayLoggedIn(false);
                System.out.println("✅ Logged out successfully!");
                DataSaver.saveUsers();
                isRunning = false;
                break;
            case "exit":
                DataSaver.saveUsers();
                System.exit(0);
                break;
            case "help":
                showHelp();
                break;
            default:
                System.out.println("ERROR: Unknown command. Type 'help' for available commands.");
        }
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  play          - Enter game menu");
        System.out.println("  settings      - Change game settings");
        System.out.println("  news          - View news");
        System.out.println("  profile       - View/Edit profile");
        System.out.println("  collection    - View collection");
        System.out.println("  travel        - Travel log (Quests & Mini-games)");
        System.out.println("  leaderboard   - View leaderboard");
        System.out.println("  shop          - Enter shop");
        System.out.println("  greenhouse    - Enter greenhouse");
        System.out.println("  logout        - Logout");
        System.out.println("  exit          - Exit game");
        System.out.println("  help          - Show this help");
    }

    public boolean isRunning() {
        return isRunning;
    }
}
