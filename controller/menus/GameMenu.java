package Ap.Sut.controller.menus;

import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.chapters.ChapterManager;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.user.User;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.stages.special.ConveyorBeltStage;
import Ap.Sut.model.stages.special.DeadLineStage;
import Ap.Sut.model.stages.special.NightOpsStage;
import Ap.Sut.model.stages.special.LockedPlantsStage;
import Ap.Sut.model.repository.DataSaver;

import java.util.List;
import java.util.Scanner;

public class GameMenu {

    private User currentUser;
    private ChapterManager chapterManager;
    private Scanner scanner;
    private boolean isRunning;
    private Runnable onStartGame;
    private Stage currentStage;

    public GameMenu(User user) {
        this.currentUser = user;
        this.chapterManager = new ChapterManager(currentUser);

        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.onStartGame = null;
        this.currentStage = null;
    }

    public void setOnStartGame(Runnable onStartGame) {
        this.onStartGame = onStartGame;
    }

    public void show() {
        System.out.println("\n========== GAME MENU ==========");
        System.out.println("Coins: " + currentUser.getCoins() + " | Diamonds: " + currentUser.getDiamonds());
        System.out.println("\nChapters:");
        for (int i = 0; i < chapterManager.getChapters().size(); i++) {
            Chapter ch = chapterManager.getChapter(i);
            String status = ch.isUnlocked() ? "[UNLOCKED]" : "[LOCKED]";
            String completed = ch.isComplete() ? " ✓" : "";
            System.out.println("  " + (i+1) + ". " + ch.getName() + " " + status + completed);
        }
        System.out.println("\nType 'help' to see available commands.");
        System.out.print("> ");
    }

    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "enter":
                if (parts.length >= 3 && parts[1].equals("chapter") && parts[2].equals("-c")) {
                    if (parts.length >= 4) {
                        StringBuilder chapterName = new StringBuilder();
                        for (int i = 3; i < parts.length; i++) {
                            if (chapterName.length() > 0) chapterName.append(" ");
                            chapterName.append(parts[i]);
                        }
                        enterChapter(chapterName.toString());
                    } else {
                        System.out.println("Usage: enter chapter -c <chapter_name>");
                    }
                } else {
                    System.out.println("Usage: enter chapter -c <chapter_name>");
                }
                break;

            case "collection":
                CollectionMenu collectionMenu = new CollectionMenu(currentUser);
                while (collectionMenu.isRunning()) {
                    collectionMenu.show();
                    String userInput = scanner.nextLine().trim();
                    collectionMenu.handleCommand(userInput);
                }
                break;

            case "greenhouse":
                GreenhouseMenu greenhouseMenu = new GreenhouseMenu(currentUser);
                while (greenhouseMenu.isRunning()) {
                    greenhouseMenu.show();
                    String userInput = scanner.nextLine().trim();
                    greenhouseMenu.handleCommand(userInput);
                }
                break;

            case "travel":
                TravelLogMenu travelLogMenu = new TravelLogMenu();
                while (travelLogMenu.isRunning()) {
                    travelLogMenu.show();
                    String userInput = scanner.nextLine().trim();
                    travelLogMenu.handleCommand(userInput);
                }
                break;

            case "leaderboard":
                LeaderboardMenu leaderboardMenu = new LeaderboardMenu();
                while (leaderboardMenu.isRunning()) {
                    leaderboardMenu.show();
                    String userInput = scanner.nextLine().trim();
                    leaderboardMenu.handleCommand(userInput);
                }
                break;

            case "wallet":
                showWallet();
                break;

            case "cheat":
                if (parts.length >= 4 && parts[1].equals("add")) {
                    try {
                        int amount = Integer.parseInt(parts[2]);
                        String type = parts[3].toLowerCase();
                        if (type.equals("coin")) {
                            currentUser.addCoins(amount);
                            DataSaver.saveUsers();
                            System.out.println("✅ Added " + amount + " coins (cheat)");
                        } else if (type.equals("diamond")) {
                            currentUser.addDiamonds(amount);
                            DataSaver.saveUsers();
                            System.out.println("✅ Added " + amount + " diamonds (cheat)");
                        } else {
                            System.out.println("❌ Invalid type. Use 'coin' or 'diamond'.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid number. Usage: cheat add <n> <coin/diamond>");
                    }
                } else {
                    System.out.println("Usage: cheat add <n> <coin/diamond>");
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
                System.out.println("ERROR: Unknown command. Type 'help' for available commands.");
        }
    }

    private void showHelp() {
        System.out.println("\nCommands:");
        System.out.println("  enter chapter -c <name>  - Enter a chapter");
        System.out.println("  collection               - Open collection");
        System.out.println("  greenhouse               - Open greenhouse");
        System.out.println("  travel                   - Open travel log");
        System.out.println("  leaderboard              - Open leaderboard");
        System.out.println("  wallet                   - Show wallet");
        System.out.println("  cheat add <n> <coin/diamond> - Add coins or diamonds");
        System.out.println("  back                     - Return to main menu");
        System.out.println("  exit                     - Exit game");
        System.out.println("  help                     - Show this help");
    }

    // ==================== ENTER CHAPTER ====================

    private void enterChapter(String chapterName) {
        String cleanName = chapterName.trim();
        if (cleanName.startsWith("\"")) cleanName = cleanName.substring(1);
        if (cleanName.endsWith("\"")) cleanName = cleanName.substring(0, cleanName.length() - 1);
        cleanName = cleanName.trim();

        Chapter chapter = chapterManager.getChapterByName(cleanName);
        if (chapter == null) {
            System.out.println("ERROR: Chapter not found: " + cleanName);
            return;
        }
        if (!chapter.isUnlocked()) {
            System.out.println("ERROR: Chapter is locked: " + cleanName);
            return;
        }

        System.out.println("Entering chapter: " + cleanName);
        System.out.println("  " + chapter.getDescription());

        System.out.println("\nStages:");
        for (int i = 0; i < chapter.getTotalStages(); i++) {
            Stage stage = chapter.getStage(i);
            String stageName = stage.getName();

            boolean isCompleted = currentUser.isStageCompleted(stageName);

            boolean isUnlocked;
            if (i == 0) {
                isUnlocked = true;
            } else {
                Stage prevStage = chapter.getStage(i - 1);
                isUnlocked = currentUser.isStageCompleted(prevStage.getName());
            }

            String status;
            if (isCompleted) {
                status = "[✓ COMPLETED]";
            } else if (isUnlocked) {
                status = "[UNLOCKED]";
            } else {
                status = "[LOCKED]";
            }
            System.out.println("  " + (i+1) + ". " + stageName + " " + status);
        }

        System.out.println("\nSelect a stage or type 'back' to return:");
        System.out.print("> ");
        String input = scanner.nextLine().trim();
        if (input.equals("back")) return;

        try {
            int stageNum = Integer.parseInt(input) - 1;
            if (stageNum < 0 || stageNum >= chapter.getTotalStages()) {
                System.out.println("ERROR: Invalid stage number.");
                return;
            }

            Stage stage = chapter.getStage(stageNum);
            String stageName = stage.getName();

            boolean isUnlocked;
            if (stageNum == 0) {
                isUnlocked = true;
            } else {
                Stage prevStage = chapter.getStage(stageNum - 1);
                isUnlocked = currentUser.isStageCompleted(prevStage.getName());
            }

            if (!isUnlocked) {
                System.out.println("ERROR: Stage is locked!");
                return;
            }

            if (currentUser.isStageCompleted(stageName)) {
                System.out.println("ℹ️ You have already completed this stage. Playing again for fun!");
            }

            currentStage = stage;

            System.out.println("Starting stage: " + stage.getName());
            System.out.println("  Type: " + stage.getStageType());
            System.out.println("  Difficulty: " + stage.getDifficulty());
            System.out.println("  Waves: " + stage.getWaveCount());

            PlantSelectionMenu selectionMenu = new PlantSelectionMenu(currentUser);

            boolean isConveyorBelt = (stage instanceof ConveyorBeltStage);
            if (stage instanceof LockedPlantsStage) {
                LockedPlantsStage lockedStage = (LockedPlantsStage) stage;
                selectionMenu.setLockedPlants(lockedStage.getLockedPlants());
                System.out.println("🔒 Some plants are locked for this stage!");
            }

            if (!isConveyorBelt) {
                while (selectionMenu.isRunning()) {
                    selectionMenu.show();
                    String userInput = scanner.nextLine().trim();
                    selectionMenu.handleCommand(userInput);
                }
            } else {
                System.out.println("🔧 Conveyor Belt Stage: Plants will be delivered automatically!");
                selectionMenu.getSelectedPlants().clear();
                selectionMenu.getSelectedPlants().add("Peashooter");
                selectionMenu.getSelectedPlants().add("Sunflower");
                selectionMenu.getSelectedPlants().add("WallNut");
            }

            List<String> selectedPlants = selectionMenu.getSelectedPlants();
            if (selectedPlants.isEmpty()) {
                System.out.println("⚠️ No plants selected! Returning to game menu.");
                return;
            }

            System.out.println("✅ Selected plants: " + selectedPlants);

            // ========== ساخت Game ==========
            Game game = new Game(currentUser.getDifficultyLevel());
            game.setUser(currentUser);
            game.setAvailablePlants(selectedPlants);

            // ========== اصلاح: تنظیم فصل برای همه‌ی مراحل ==========
            // این خط را قبل از همه‌ی شرط‌ها اضافه کنید
            game.setChapter(chapter.getName());

            // ========== تنظیم مرحله ==========
            if (stage instanceof ConveyorBeltStage) {
                ConveyorBeltStage conveyor = (ConveyorBeltStage) stage;
                conveyor.setupGame(game);
                game.setAvailablePlants(conveyor.getAvailablePlants());
                game.setConveyorBelt(true);
                game.setConveyorBeltStage(conveyor);
                System.out.println("🔧 Conveyor Belt plants: " + game.getAvailablePlants());
            } else if (stage instanceof DeadLineStage) {
                DeadLineStage deadLine = (DeadLineStage) stage;
                deadLine.setupGame(game);
                game.setDeadLine(deadLine.getDeadLineX());
                System.out.println("🚫 Dead Line set at column " + deadLine.getDeadLineX());
            } else if (stage instanceof NightOpsStage) {
                NightOpsStage night = (NightOpsStage) stage;
                night.setupGame(game);
                System.out.println("🌙 Night mode activated!");
            } else {
                stage.setupGame(game);
            }

            game.startGame();

            Scanner gameScanner = new Scanner(System.in);
            while (!game.isGameOver()) {
                System.out.println("\n" + game.getMapString());

                // ========== نمایش نوار نقاله در صورت وجود ==========
                if (stage instanceof ConveyorBeltStage) {
                    System.out.println("🔄 Belt: " + ((ConveyorBeltStage) stage).getBeltStatus());
                }

                System.out.print("> ");
                String gameInput = gameScanner.nextLine().trim();

                if (gameInput.equals("back") || gameInput.equals("exit")) {
                    break;
                }

                processGameCommand(gameInput, game);
            }

            if (game.isWin()) {
                System.out.println("✅ Stage completed! (Entered win block)");

                // ===== گرفتن uniqueId از Chapter =====
                String stageUniqueId = null;
                int stageIndex = chapter.getStages().indexOf(stage);
                if (stageIndex >= 0) {
                    stageUniqueId = chapter.getName() + "_" + stageIndex; // "AncientEgypt_0"
                }
                if (stageUniqueId == null) {
                    stageUniqueId = stage.getName(); // fallback
                }

                currentUser.addCompletedStage(stageUniqueId);
                System.out.println("🔍 Stage unique ID for reward: '" + stageUniqueId + "'");

                String unlockedPlant = getPlantForStage(stageUniqueId);
                System.out.println("🔍 Unlocked plant from method: " + unlockedPlant);

                if (unlockedPlant != null && !currentUser.isPlantUnlocked(unlockedPlant)) {
                    System.out.println("🌱 Plant is NEW and will be unlocked: " + unlockedPlant);
                    currentUser.addUnlockedPlant(unlockedPlant);
                    System.out.println("🌱 New plant unlocked: " + unlockedPlant + "!");

                    // ===== اضافه کردن خبر با مدل جدید =====
                    Ap.Sut.model.news.News news = new Ap.Sut.model.news.News(
                        "plant_" + unlockedPlant,
                        "🌱 New Plant Unlocked!",
                        "You have unlocked " + unlockedPlant + "! Use it in your next battle.",
                        java.time.LocalDateTime.now()
                    );
                    currentUser.addNews(news);
                    System.out.println("📰 News added. Total news: " + currentUser.getNewsList().size());
                } else {
                    System.out.println("⚠️ Plant NOT unlocked! Reason: unlockedPlant=" + unlockedPlant +
                        ", isAlreadyUnlocked=" + (unlockedPlant != null ? currentUser.isPlantUnlocked(unlockedPlant) : "N/A"));
                }

                DataSaver.saveUsers();
                System.out.println("💾 Progress saved!");

                boolean allCompleted = true;
                for (int i = 0; i < chapter.getTotalStages(); i++) {
                    if (!currentUser.isStageCompleted(chapter.getStage(i).getName())) {
                        allCompleted = false;
                        break;
                    }
                }
                if (allCompleted) {
                    System.out.println("🎉 Chapter '" + chapter.getName() + "' COMPLETED!");
                    int currentIndex = chapterManager.getChapters().indexOf(chapter);
                    if (currentIndex + 1 < chapterManager.getChapters().size()) {
                        Chapter nextChapter = chapterManager.getChapters().get(currentIndex + 1);
                        nextChapter.unlock();
                        System.out.println("🎉 " + nextChapter.getName() + " UNLOCKED!");
                        DataSaver.saveUsers();
                    }
                }
            } else if (game.isGameOver() && !game.isWin()) {
                System.out.println("💀 You lost the stage! Try again.");
            }

            System.out.println("Returning to game menu...");
            currentStage = null;

        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid stage number.");
        }
    }

    // ==================== GET PLANT FOR STAGE ====================

    private String getPlantForStage(String stageId) {
        return switch (stageId) {
            // ===== مصر باستان =====
            case "AncientEgypt_0" -> "CabbagePult";   // جدید، غیرپیش‌فرض
            case "AncientEgypt_1" -> "SnowPea";
            case "AncientEgypt_2" -> "Repeater";
            case "AncientEgypt_3" -> "CherryBomb";

            // ===== غارهای یخی =====
            case "FrostbiteCaves_0" -> "BonkChoy";
            case "FrostbiteCaves_1" -> "Chomper";
            case "FrostbiteCaves_2" -> "TallNut";
            case "FrostbiteCaves_3" -> "Jalapeno";

            // ===== ساحل موج بزرگ =====
            case "BigWaveBeach_0" -> "LilyPad";
            case "BigWaveBeach_1" -> "Torchwood";
            case "BigWaveBeach_2" -> "Threepeater";
            case "BigWaveBeach_3" -> "MelonPult";

            // ===== قرون وسطی =====
            case "DarkAges_0" -> "SunShroom";
            case "DarkAges_1" -> "MagnetShroom";
            case "DarkAges_2" -> "PotatoMine";
            case "DarkAges_3" -> "WinterMelon";

            default -> {
                System.out.println("⚠️ Unknown stage ID in getPlantForStage: '" + stageId + "'");
                yield null;
            }
        };
    }

    // ==================== GAME COMMANDS ====================

    private void processGameCommand(String input, Game game) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "plant":
                if (parts.length >= 3 && parts[1].equals("-t") && parts.length >= 5 && parts[3].equals("-l")) {
                    String type = parts[2];
                    String location = parts[4].replaceAll("[()]", "");
                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        try {
                            int x = Integer.parseInt(coords[0].trim());
                            int y = Integer.parseInt(coords[1].trim());
                            game.plantPlant(type, x, y);
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Invalid coordinates!");
                        }
                    } else {
                        System.out.println("❌ Invalid location format! Use: (x, y)");
                    }
                } else {
                    System.out.println("Usage: plant -t <type> -l (<x>, <y>)");
                }
                break;

            case "show":
                if (parts.length > 1 && parts[1].equals("map")) {
                    System.out.println(game.getMapString());
                } else if (parts.length > 1 && parts[1].equals("sun")) {
                    System.out.println("Sun: " + game.getSunManager().getCurrentSun());
                } else if (parts.length > 1 && parts[1].equals("belt")) {
                    if (currentStage instanceof ConveyorBeltStage) {
                        System.out.println(((ConveyorBeltStage) currentStage).getBeltStatus());
                    } else {
                        System.out.println("❌ This is not a Conveyor Belt stage!");
                    }
                } else {
                    System.out.println("Usage: show map | sun | belt");
                }
                break;

            case "advance":
                if (parts.length >= 4 && parts[1].equals("time") && parts[2].equals("-t")) {
                    try {
                        int ticks = Integer.parseInt(parts[3]);
                        game.advanceTime(ticks);
                        if (currentStage instanceof ConveyorBeltStage) {
                            System.out.println("🔄 Belt: " + ((ConveyorBeltStage) currentStage).getBeltStatus());
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid number!");
                    }
                } else {
                    System.out.println("Usage: advance time -t <ticks>");
                }
                break;

            case "collect":
                if (parts.length >= 4 && parts[1].equals("sun") && parts[2].equals("-l")) {
                    String location = parts[3].replaceAll("[()]", "");
                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        try {
                            int x = Integer.parseInt(coords[0].trim());
                            int y = Integer.parseInt(coords[1].trim());
                            game.collectSunAt(x, y);
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Invalid coordinates!");
                        }
                    }
                } else {
                    System.out.println("Usage: collect sun -l (<x>, <y>)");
                }
                break;

            case "zombies":
                if (parts.length > 1 && parts[1].equals("info")) {
                    System.out.println("\n========== ZOMBIES ON FIELD ==========");
                    for (Zombie zombie : game.getActiveZombies()) {
                        System.out.println(zombie.getStatus());
                    }
                    System.out.println("=========================================");
                } else {
                    System.out.println("Usage: zombies info");
                }
                break;

            case "cheat":
                if (parts.length >= 3 && parts[1].equals("add") && parts[2].equals("sun")) {
                    try {
                        int amount = Integer.parseInt(parts[3]);
                        game.getSunManager().addSun(amount);
                        System.out.println("☀️ Added " + amount + " sun (cheat)");
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid amount!");
                    }
                } else if (parts.length >= 2 && parts[1].equals("nuke")) {
                    for (Zombie zombie : game.getActiveZombies()) {
                        zombie.takeDamage(9999);
                    }
                    System.out.println("💥 NUKE! All zombies killed!");
                } else if (parts.length >= 2 && parts[1].equals("add-plant-food")) {
                    game.addPlantFood();
                } else if (parts.length >= 2 && parts[1].equals("spawn-zombie")) {
                    if (parts.length >= 4 && parts[2].equals("-t") && parts.length >= 6 && parts[4].equals("-l")) {
                        String type = parts[3];
                        String location = parts[5].replaceAll("[()]", "");
                        String[] coords = location.split(",");
                        if (coords.length == 2) {
                            try {
                                int x = Integer.parseInt(coords[0].trim());
                                int y = Integer.parseInt(coords[1].trim());
                                game.spawnZombie(type, x, y);
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid coordinates!");
                            }
                        }
                    } else {
                        System.out.println("Usage: cheat spawn-zombie -t <type> -l (<x>,<y>)");
                    }
                } else {
                    System.out.println("Usage: cheat add sun <amount> | cheat nuke | cheat add-plant-food | cheat spawn-zombie -t <type> -l (<x>,<y>)");
                }
                break;

            case "feed":
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    String location = parts[2].replaceAll("[()]", "");
                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        try {
                            int x = Integer.parseInt(coords[0].trim());
                            int y = Integer.parseInt(coords[1].trim());
                            game.feedPlant(x, y);
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Invalid coordinates!");
                        }
                    }
                } else {
                    System.out.println("Usage: feed -l (<x>, <y>)");
                }
                break;

            case "pluck":
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    String location = parts[2].replaceAll("[()]", "");
                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        try {
                            int x = Integer.parseInt(coords[0].trim());
                            int y = Integer.parseInt(coords[1].trim());
                            game.pluckPlant(x, y);
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Invalid coordinates!");
                        }
                    }
                } else {
                    System.out.println("Usage: pluck -l (<x>, <y>)");
                }
                break;

            case "back":
                break;

            default:
                System.out.println("Unknown command. Available: plant, show, advance, collect, zombies, cheat, feed, pluck, back");
        }
    }

    private void showWallet() {
        System.out.println("\n========== WALLET ==========");
        System.out.println("  Coins    : " + currentUser.getCoins());
        System.out.println("  Diamonds : " + currentUser.getDiamonds());
        System.out.println("============================");
    }

    public boolean isRunning() {
        return isRunning;
    }
}
