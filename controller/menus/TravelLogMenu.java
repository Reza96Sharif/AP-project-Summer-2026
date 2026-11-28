package Ap.Sut.controller.menus;

import Ap.Sut.model.minigames.IZombie.IZombieGame;
import Ap.Sut.model.minigames.MiniGameManager;
import Ap.Sut.model.minigames.Vasebreaker.VasebreakerGame;
import Ap.Sut.model.minigames.WallnutBowling.BowlingGame;
import Ap.Sut.model.quests.QuestManager;

import java.util.Scanner;

public class TravelLogMenu {

    private QuestManager questManager;
    private MiniGameManager miniGameManager;
    private Scanner scanner;
    private boolean isRunning;
    private String currentPage;

    public TravelLogMenu(QuestManager questManager, MiniGameManager miniGameManager) {
        this.questManager = questManager;
        this.miniGameManager = miniGameManager;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.currentPage = "quests";
    }

    public TravelLogMenu() {
        this(new QuestManager(), new MiniGameManager());
    }

    public void show() {
        System.out.println("\n========== TRAVEL LOG ==========");
        System.out.println("Current page: " + currentPage.toUpperCase());
        System.out.println("Type 'help' to see available commands.");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        if (input == null || input.trim().isEmpty()) {
            return;
        }

        String[] parts = input.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "page":
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    switchPage(parts[2]);
                } else {
                    System.out.println("Usage: page -p <quests|minigames>");
                }
                break;
            case "show":
                showCurrentPage();
                break;
            case "claim":
                if (parts.length >= 2) {
                    claimReward(parts[1]);
                } else {
                    System.out.println("Usage: claim <quest_id>");
                }
                break;
            case "start":
                if (parts.length >= 2) {
                    startMiniGame(parts[1]);
                } else {
                    System.out.println("Usage: start <minigame_name>");
                }
                break;
            case "status":
                if (parts.length >= 2) {
                    showMiniGameStatus(parts[1]);
                } else {
                    System.out.println("Usage: status <minigame_name>");
                }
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
                System.out.println("Unknown command. Type 'help' for available commands.");
        }
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  page -p <quests|minigames> - Switch page");
        System.out.println("  show                    - Show current page content");
        System.out.println("  claim <quest_id>        - Claim quest reward");
        System.out.println("  start <minigame_name>   - Start a mini-game");
        System.out.println("  status <minigame_name>  - Show mini-game status");
        System.out.println("  back                    - Return to main menu");
        System.out.println("  exit                    - Exit game");
        System.out.println("  help                    - Show this help");
    }

    private void switchPage(String page) {
        if (page.equals("quests") || page.equals("minigames")) {
            currentPage = page;
            System.out.println("Switched to page: " + page);
            showCurrentPage();
        } else {
            System.out.println("Invalid page! Available: quests, minigames");
        }
    }

    private void showCurrentPage() {
        if (currentPage.equals("quests")) {
            System.out.println(questManager.getQuestsDisplay());
        } else if (currentPage.equals("minigames")) {
            showMiniGames();
        }
    }

    private void showMiniGames() {
        System.out.println("\n========== MINI-GAMES ==========");
        var games = miniGameManager.getMiniGames();
        for (var entry : games.entrySet()) {
            String name = entry.getKey();
            var game = entry.getValue();
            String status = game.isUnlocked() ?
                    (game.isCompleted() ? "[COMPLETED]" : "[AVAILABLE]") : "[LOCKED]";
            System.out.println("  " + status + " " + name +
                    " (Level " + game.getCurrentLevel() + "/" + game.getMaxLevel() + ")");
        }
        System.out.println("=================================");
        System.out.println("Use: start <name> to play a mini-game");
        System.out.println("Use: status <name> to see game details");
    }

    private void claimReward(String questId) {
        var claimable = questManager.getClaimableQuests();
        for (var quest : claimable) {
            if (quest.getId().equals(questId)) {
                quest.claimReward();
                System.out.println("Reward claimed for quest: " + quest.getName());
                return;
            }
        }
        System.out.println("Quest not found or not claimable: " + questId);
    }

    // ========== اصلاح‌شده: حلقه‌ی تعاملی برای مینی‌گیم ==========
    private void startMiniGame(String name) {
        var game = miniGameManager.getMiniGame(name);
        if (game == null) {
            System.out.println("Mini-game not found!");
            return;
        }
        if (!game.isUnlocked()) {
            System.out.println("Mini-game is locked!");
            return;
        }

        game.start();
        System.out.println("You are now playing " + name + ". Type 'back' to exit.");

        boolean inGame = true;
        while (inGame) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.equals("back")) {
                inGame = false;
                System.out.println("Exited mini-game.");
                continue;
            }

            // اگر مینی‌گیم متد handleCommand داشته باشد، آن را صدا می‌زنیم
            // برای IZombieGame، متد handleCommand اضافه شده است.
            // برای سایر مینی‌گیم‌ها نیز می‌توانید مشابه پیاده کنید.
            if (game instanceof  IZombieGame) {
                ((IZombieGame) game).handleCommand(input);
            } else if (game instanceof  VasebreakerGame) {
                ((VasebreakerGame) game).handleCommand(input);
            } else if (game instanceof BowlingGame) {
                (( BowlingGame) game).handleCommand(input);
            } else {
                System.out.println("This mini-game does not support commands yet.");
            }

            // اگر مینی‌گیم تمام شد (isGameOver)، خارج می‌شویم
            if (game.isGameOver()) {
                inGame = false;
                System.out.println("Mini-game finished.");
            }
        }
    }
    // ============================================================

    private void showMiniGameStatus(String name) {
        String status = miniGameManager.getMiniGameStatus(name);
        System.out.println(status);
    }

    public boolean isRunning() {
        return isRunning;
    }
}
