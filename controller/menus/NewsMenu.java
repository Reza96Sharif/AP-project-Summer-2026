package Ap.Sut.controller.menus;

 import Ap.Sut.model.user.User;

 import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class NewsMenu {

    private User currentUser;
    private Scanner scanner;
    private boolean isRunning;
    private List<String> unreadNews;
    private List<String> allNews;

    public NewsMenu(User user) {
        this.currentUser = user;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.unreadNews = new ArrayList<>();
        this.allNews = new ArrayList<>();
        initializeNews();
    }

    private void initializeNews() {
        // Simulate news based on user progress
        if (currentUser.isPlantUnlocked("Sunflower")) {
            addNews("New plant unlocked: Sunflower!");
        }
        if (currentUser.isPlantUnlocked("Peashooter")) {
            addNews("New plant unlocked: Peashooter!");
        }
        if (!currentUser.getSeenZombies().isEmpty()) {
            addNews("New zombie seen: " + currentUser.getSeenZombies().get(0) + "!");
        }
        if (currentUser.getStagesCompleted() > 0) {
            addNews("Stage completed! Keep going!");
        }
    }

    void addNews(String message) {
        allNews.add(message);
        unreadNews.add(message);
    }

    public void show() {
        System.out.println("\n========== NEWS MENU ==========");
        int unreadCount = unreadNews.size();
        System.out.println("You have " + unreadCount + " unread news" + (unreadCount > 0 ? " 🔴" : ""));
        System.out.println("\nCommands:");
        System.out.println("  show-unread  - Show unread news");
        System.out.println("  show-all     - Show all news");
        System.out.println("  back         - Return to main menu");
        System.out.println("  exit         - Exit game");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String command = input.trim().toLowerCase();

        switch (command) {
            case "show-unread":
                showUnreadNews();
                break;
            case "show-all":
                showAllNews();
                break;
            case "back":
                isRunning = false;
                break;
            case "exit":
                System.exit(0);
                break;
            default:
                System.out.println("ERROR: Unknown command. Type 'help' for available commands.");
        }
    }

    private void showUnreadNews() {
        if (unreadNews.isEmpty()) {
            System.out.println("No unread news!");
            return;
        }
        System.out.println("\n========== UNREAD NEWS ==========");
        for (String news : unreadNews) {
            System.out.println("  • " + news);
        }
        System.out.println("==================================");

        // ========== CRITICAL: Clear unread news after showing ==========
        unreadNews.clear();  // ← این خط رو اضافه کن!
        System.out.println("All news marked as read.");
    }

    private void showAllNews() {
        if (allNews.isEmpty()) {
            System.out.println("No news yet!");
            return;
        }
        System.out.println("\n========== ALL NEWS ==========");
        for (String news : allNews) {
            System.out.println("  • " + news);
        }
        System.out.println("===============================");
    }

    public boolean isRunning() { return isRunning; }
}
