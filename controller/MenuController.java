package Ap.Sut.controller;

import Ap.Sut.controller.menus.*;
import Ap.Sut.model.repository.DataLoader;
import Ap.Sut.model.repository.DataSaver;
import Ap.Sut.model.user.User;
import Ap.Sut.model.util.HashUtil;
import Ap.Sut.model.util.ValidationUtil;
import Ap.Sut.view.MenuView;

import java.util.Map;
import java.util.Scanner;

public class MenuController {

    private final MenuView view;
    private final Scanner scanner;
    private boolean isRunning;
    private User currentUser;
    private String currentMenu;
    private Map<String, User> users;

    private RegisterMenu registerMenu;
    private LoginMenu loginMenu;
    private boolean waitingForSecurityQuestion;

    private NewsMenu newsMenu;
    private CollectionMenu collectionMenu;
    private GreenhouseMenu greenhouseMenu;
    private TravelLogMenu travelLogMenu;
    private LeaderboardMenu leaderboardMenu;
    private ShopMenu shopMenu;
    private SettingsMenu settingsMenu;
    private ProfileMenu profileMenu;
    private GameMenu gameMenu;
    private PlantSelectionMenu plantSelectionMenu;

    public MenuController(MenuView view) {
        this.view = view;
        this.scanner = new Scanner(System.in);
        this.isRunning = true;
        this.currentUser = null;
        this.currentMenu = "register";
        this.users = DataLoader.getUsers();
        this.registerMenu = new RegisterMenu(users);
        this.loginMenu = new LoginMenu(users);
        this.waitingForSecurityQuestion = false;

        this.newsMenu = null;
        this.collectionMenu = null;
        this.greenhouseMenu = null;
        this.travelLogMenu = null;
        this.leaderboardMenu = null;
        this.shopMenu = null;
        this.settingsMenu = null;
        this.profileMenu = null;
        this.gameMenu = null;
        this.plantSelectionMenu = null;
    }

    public void start() {
        view.showWelcome();

        User stayedUser = DataLoader.getStayLoggedInUser();
        if (stayedUser != null) {
            currentUser = stayedUser;
            currentMenu = "main";
            view.showMessage("Welcome back, " + currentUser.getNickname() + "!");
            createMenusForUser();
        } else {
            currentMenu = "register";
        }

        while (isRunning) {
            switch (currentMenu) {
                case "register" -> handleRegisterMenu();
                case "login" -> handleLoginMenu();
                case "main" -> handleMainMenu();
                case "game" -> handleGameMenu();
                case "profile" -> handleProfileMenu();
                case "settings" -> handleSettingsMenu();
                case "news" -> handleNewsMenu();
                case "collection" -> handleCollectionMenu();
                case "plantsel" -> handlePlantSelectionMenu();
                case "travel" -> handleTravelLogMenu();
                case "leaderboard" -> handleLeaderboardMenu();
                case "shop" -> handleShopMenu();
                case "greenhouse" -> handleGreenhouseMenu();
                case "play" -> handlePlayMenu();
                default -> {
                    view.showError("Unknown menu: " + currentMenu);
                    currentMenu = "main";
                }
            }
        }

        DataSaver.saveAll();
        view.showGoodbye();
    }

    // ==================== MENU HANDLERS ====================

    private void handleRegisterMenu() {
        view.showMenuWithHelp("register");
        String input = scanner.nextLine().trim();
        if (input.equals("help")) {
            view.showHelp("register");
            return;
        }
        registerMenu.handleCommand(input);

        if (!registerMenu.isRunning()) {
            if (registerMenu.isWaitingForSecurityQuestion()) {
                waitingForSecurityQuestion = true;
                currentMenu = "register";
            } else {
                loginMenu = new LoginMenu(users);
                currentMenu = "login";
                waitingForSecurityQuestion = false;
            }
        }
    }

    private void handleLoginMenu() {
        view.showMenuWithHelp("login");
        String input = scanner.nextLine().trim();
        if (input.equals("help")) {
            view.showHelp("login");
            return;
        }
        loginMenu.handleCommand(input);

        if (!loginMenu.isRunning()) {
            currentUser = loginMenu.getCurrentUser();
            if (currentUser != null) {
                DataSaver.saveUsers();
                createMenusForUser();
                currentMenu = "main";
                loginMenu = new LoginMenu(users);
            } else {
                currentMenu = "register";
                loginMenu = new LoginMenu(users);
            }
        }
    }

    private void handleMainMenu() {
        if (currentUser == null) {
            currentMenu = "login";
            loginMenu = new LoginMenu(users);
            return;
        }
        view.showMenuWithHelp("main");
        String input = scanner.nextLine().trim();
        if (input.equals("help")) {
            view.showHelp("main");
            return;
        }
        processMainCommand(input);
    }

    private void handleGameMenu() {
        if (gameMenu == null) {
            gameMenu = new GameMenu(currentUser);
            gameMenu.setOnStartGame(() -> {
                currentMenu = "play";
                System.out.println("🎮 Entering play mode...");
            });
        }
        while (isRunning && currentMenu.equals("game")) {
            view.showMenuWithHelp("game");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("game");
                continue;
            }
            gameMenu.handleCommand(input);
            if (!gameMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
            if (currentMenu.equals("collection") || currentMenu.equals("greenhouse") ||
                    currentMenu.equals("travel") || currentMenu.equals("leaderboard") ||
                    currentMenu.equals("plantsel") || currentMenu.equals("play") ||
                    currentMenu.equals("main")) {
                break;
            }
        }
    }

    private void handleProfileMenu() {
        if (profileMenu == null) {
            profileMenu = new ProfileMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("profile")) {
            view.showMenuWithHelp("profile");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("profile");
                continue;
            }
            profileMenu.handleCommand(input);
            if (!profileMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handleSettingsMenu() {
        if (settingsMenu == null) {
            settingsMenu = new SettingsMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("settings")) {
            view.showMenuWithHelp("settings");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("settings");
                continue;
            }
            settingsMenu.handleCommand(input);
            if (!settingsMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handleNewsMenu() {
        if (newsMenu == null) {
            newsMenu = new NewsMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("news")) {
            view.showMenuWithHelp("news");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("news");
                continue;
            }
            newsMenu.handleCommand(input);
            if (!newsMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handleCollectionMenu() {
        if (collectionMenu == null) {
            collectionMenu = new CollectionMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("collection")) {
            view.showMenuWithHelp("collection");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("collection");
                continue;
            }
            collectionMenu.handleCommand(input);
            if (!collectionMenu.isRunning()) {
                currentMenu = "game";
                break;
            }
        }
    }

    private void handlePlantSelectionMenu() {
        if (plantSelectionMenu == null) {
            plantSelectionMenu = new PlantSelectionMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("plantsel")) {
            view.showMenuWithHelp("plantsel");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("plantsel");
                continue;
            }
            plantSelectionMenu.handleCommand(input);
            if (!plantSelectionMenu.isRunning()) {
                currentMenu = "game";
                break;
            }
        }
    }

    private void handleTravelLogMenu() {
        if (travelLogMenu == null) {
            travelLogMenu = new TravelLogMenu();
        }
        while (isRunning && currentMenu.equals("travel")) {
            view.showMenuWithHelp("travel");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("travel");
                continue;
            }
            travelLogMenu.handleCommand(input);
            if (!travelLogMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handleLeaderboardMenu() {
        if (leaderboardMenu == null) {
            leaderboardMenu = new LeaderboardMenu();
        }
        while (isRunning && currentMenu.equals("leaderboard")) {
            view.showMenuWithHelp("leaderboard");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("leaderboard");
                continue;
            }
            leaderboardMenu.handleCommand(input);
            if (!leaderboardMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    // ==================== منوی شاپ (Shop) ====================
    private void handleShopMenu() {
        if (shopMenu == null) {
            shopMenu = new ShopMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("shop")) {
            view.showMenuWithHelp("shop");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("shop");
                continue;
            }
            shopMenu.handleCommand(input);
            if (!shopMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handleGreenhouseMenu() {
        if (greenhouseMenu == null) {
            greenhouseMenu = new GreenhouseMenu(currentUser);
        }
        while (isRunning && currentMenu.equals("greenhouse")) {
            view.showMenuWithHelp("greenhouse");
            String input = scanner.nextLine().trim();
            if (input.equals("help")) {
                view.showHelp("greenhouse");
                continue;
            }
            greenhouseMenu.handleCommand(input);
            if (!greenhouseMenu.isRunning()) {
                currentMenu = "main";
                break;
            }
        }
    }

    private void handlePlayMenu() {
        view.showMenuWithHelp("play");
        String input = scanner.nextLine().trim();
        if (input.equals("help")) {
            view.showHelp("play");
            return;
        }
        processPlayCommand(input);
        if (currentMenu.equals("game")) {
            // Stay in game menu after play
        }
    }

    // ==================== CREATE MENUS AFTER LOGIN ====================

    private void createMenusForUser() {
        this.newsMenu = new NewsMenu(currentUser);
        this.collectionMenu = new CollectionMenu(currentUser);
        this.greenhouseMenu = new GreenhouseMenu(currentUser);
        this.profileMenu = new ProfileMenu(currentUser);
        this.gameMenu = new GameMenu(currentUser);
        this.settingsMenu = new SettingsMenu(currentUser);
        this.shopMenu = new ShopMenu(currentUser);
        this.plantSelectionMenu = new PlantSelectionMenu(currentUser);
        this.travelLogMenu = new TravelLogMenu();
        this.leaderboardMenu = new LeaderboardMenu();
    }

    // ==================== MAIN MENU ====================

    private void processMainCommand(String input) {
        String command = input.trim().toLowerCase();

        switch (command) {
            case "play" -> currentMenu = "game";
            case "settings" -> currentMenu = "settings";
            case "news" -> currentMenu = "news";
            case "profile" -> currentMenu = "profile";
            case "shop" -> currentMenu = "shop";
            case "greenhouse" -> currentMenu = "greenhouse";
            case "network" -> System.out.println("🌐 Network menu will be available in future phases!");
            case "logout" -> handleLogout();
            case "exit" -> isRunning = false;
            case "login" -> System.out.println("❌ ERROR: You are already logged in! Use 'logout' first.");
            case "forget" -> System.out.println("❌ ERROR: Please logout first, then use 'forget password' from login menu.");
            case "pick" -> System.out.println("❌ ERROR: You are already logged in! Security questions are for registration only.");
            case "collection" -> System.out.println("❌ ERROR: Use 'play' first, then 'collection' from game menu.");
            case "travel" -> System.out.println("❌ ERROR: Use 'play' first, then 'travel' from game menu.");
            case "leaderboard" -> System.out.println("❌ ERROR: Use 'play' first, then 'leaderboard' from game menu.");
            case "wallet" -> System.out.println("❌ ERROR: Use 'play' first, then 'wallet' from game menu.");
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    private void handleLogout() {
        currentUser.setLoggedIn(false);
        currentUser.setStayLoggedIn(false);
        System.out.println("✅ Logged out successfully!");
        DataSaver.saveUsers();
        currentMenu = "register";
        loginMenu = new LoginMenu(users);
    }

    // ==================== GAME MENU ====================

    private void processGameCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "enter" -> {
                if (parts.length >= 3 && parts[1].equals("chapter") && parts[2].equals("-c")) {
                    if (parts.length >= 4) {
                        StringBuilder chapterName = new StringBuilder();
                        for (int i = 3; i < parts.length; i++) {
                            if (chapterName.length() > 0) chapterName.append(" ");
                            chapterName.append(parts[i]);
                        }
                        String chapter = chapterName.toString().trim();
                        if (chapter.startsWith("\"") && chapter.endsWith("\"")) {
                            chapter = chapter.substring(1, chapter.length() - 1);
                        }
                        handleEnterChapter(chapter);
                    } else {
                        System.out.println("Usage: enter chapter -c <chapter_name>");
                    }
                } else {
                    System.out.println("Usage: enter chapter -c <chapter_name>");
                }
            }
            case "collection" -> currentMenu = "collection";
            case "greenhouse" -> currentMenu = "greenhouse";
            case "travel" -> currentMenu = "travel";
            case "leaderboard" -> currentMenu = "leaderboard";
            case "wallet" -> view.showWallet(currentUser.getCoins(), currentUser.getDiamonds());
            case "cheat" -> {
                if (parts.length >= 4 && parts[1].equals("add")) {
                    handleCheat(parts);
                } else {
                    System.out.println("Usage: cheat add <n> <coin/diamond>");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    private void handleEnterChapter(String chapterName) {
        if (chapterName == null || chapterName.trim().isEmpty()) {
            view.showError("Missing chapter name.");
            return;
        }
        view.showMessage("Entering chapter: " + chapterName);
        currentMenu = "plantsel";
    }

    // ==================== CHEAT ====================

    private void handleCheat(String[] parts) {
        try {
            int amount = Integer.parseInt(parts[2]);
            String type = parts[3].toLowerCase();
            if (type.equals("coin")) {
                currentUser.addCoins(amount);
                System.out.println("Added " + amount + " coins (cheat)");
            } else if (type.equals("diamond")) {
                currentUser.addDiamonds(amount);
                System.out.println("Added " + amount + " diamonds (cheat)");
            } else {
                System.out.println("ERROR: Invalid type. Use coin or diamond.");
                return;
            }
            DataSaver.saveUsers();
        } catch (NumberFormatException e) {
            System.out.println("ERROR: Invalid number.");
        }
    }

    // ==================== PROFILE MENU ====================

    private void processProfileCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show-info" -> view.showUserProfile(currentUser);
            case "change-username" -> {
                if (parts.length >= 3 && parts[1].equals("-u")) {
                    handleChangeUsername(parts[2]);
                } else {
                    System.out.println("Usage: change-username -u <new_username>");
                }
            }
            case "change-nickname" -> {
                if (parts.length >= 3 && parts[1].equals("-u")) {
                    handleChangeNickname(parts[2]);
                } else {
                    System.out.println("Usage: change-nickname -u <new_nickname>");
                }
            }
            case "change-email" -> {
                if (parts.length >= 3 && parts[1].equals("-e")) {
                    handleChangeEmail(parts[2]);
                } else {
                    System.out.println("Usage: change-email -e <new_email>");
                }
            }
            case "change-password" -> {
                if (parts.length >= 5 && parts[1].equals("-p") && parts[3].equals("-o")) {
                    handleChangePassword(parts[2], parts[4]);
                } else {
                    System.out.println("Usage: change-password -p <new_password> -o <old_password>");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    private void handleChangeUsername(String newUsername) {
        try {
          ValidationUtil.validateUsername(newUsername);

            if (users.containsKey(newUsername) && !newUsername.equals(currentUser.getUsername())) {
                System.out.println("ERROR: Username '" + newUsername + "' already exists.");
                return;
            }
            if (newUsername.equals(currentUser.getUsername())) {
                System.out.println("Username is already '" + newUsername + "'.");
                return;
            }

            String oldUsername = currentUser.getUsername();
            users.remove(oldUsername);
            currentUser.setUsername(newUsername);
            users.put(newUsername, currentUser);

            System.out.println("✅ Username changed from '" + oldUsername + "' to '" + newUsername + "'");
            DataSaver.saveUsers();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void handleChangeNickname(String newNickname) {
        try {
            ValidationUtil.validateNickname(newNickname);

            if (newNickname.equals(currentUser.getNickname())) {
                System.out.println("Nickname is already '" + newNickname + "'.");
                return;
            }

            String oldNickname = currentUser.getNickname();
            currentUser.setNickname(newNickname);
            System.out.println("✅ Nickname changed from '" + oldNickname + "' to '" + newNickname + "'");
            DataSaver.saveUsers();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void handleChangeEmail(String newEmail) {
        try {
             ValidationUtil.validateEmail(newEmail);

            if (newEmail.equals(currentUser.getEmail())) {
                System.out.println("Email is already '" + newEmail + "'.");
                return;
            }

            String oldEmail = currentUser.getEmail();
            currentUser.setEmail(newEmail);
            System.out.println("✅ Email changed from '" + oldEmail + "' to '" + newEmail + "'");
            DataSaver.saveUsers();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private void handleChangePassword(String newPassword, String oldPassword) {
        try {
            String oldHash =  HashUtil.sha256(oldPassword);
            if (!currentUser.getPasswordHash().equals(oldHash)) {
                System.out.println("ERROR: Old password is incorrect!");
                return;
            }
            if (newPassword.equals(oldPassword)) {
                System.out.println("ERROR: New password cannot be same as old password.");
                return;
            }

             ValidationUtil.validatePassword(newPassword);
            currentUser.setPasswordHash( HashUtil.sha256(newPassword));
            System.out.println("✅ Password changed successfully!");
            DataSaver.saveUsers();

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // ==================== SETTINGS MENU ====================

    private void processSettingsCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "change-difficulty" -> {
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    try {
                        int level = Integer.parseInt(parts[2]);
                        if (level < 1 || level > 5) {
                            System.out.println("ERROR: Difficulty level must be 1-5.");
                            return;
                        }
                        currentUser.setDifficultyLevel(level);
                        DataSaver.saveUsers();
                        System.out.println("Difficulty changed to: " + level);
                        System.out.println("💾 Progress saved!");
                    } catch (NumberFormatException e) {
                        System.out.println("ERROR: Invalid difficulty level.");
                    }
                } else {
                    System.out.println("Usage: change-difficulty -l <1-5>");
                }
            }
            case "show" -> {
                System.out.println("\n========== CURRENT SETTINGS ==========");
                System.out.println("  Difficulty Level : " + currentUser.getDifficultyLevel() + " / 5");
                System.out.println("=======================================");
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== NEWS MENU ====================

    private void processNewsCommand(String input) {
        String command = input.trim().toLowerCase();

        switch (command) {
            case "show-unread" -> view.showNews("Unread news displayed.");
            case "show-all" -> view.showNews("All news displayed.");
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== COLLECTION MENU ====================

    private void processCollectionCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show-plants" -> view.showPlantList("User plants displayed.");
            case "show-all-plants" -> view.showPlantList("All plants displayed.");
            case "show-zombies" -> view.showZombieList("User zombies displayed.");
            case "show-all-zombies" -> view.showZombieList("All zombies displayed.");
            case "show-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    view.showPlantDetail(parts[2]);
                } else {
                    System.out.println("Usage: show-plant -p <plant_name>");
                }
            }
            case "show-zombie" -> {
                if (parts.length >= 3 && parts[1].equals("-z")) {
                    view.showZombieDetail(parts[2]);
                } else {
                    System.out.println("Usage: show-zombie -z <zombie_name>");
                }
            }
            case "upgrade-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    System.out.println("Plant upgraded: " + parts[2]);
                } else {
                    System.out.println("Usage: upgrade-plant -p <plant_name>");
                }
            }
            case "purchase-plant" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    System.out.println("Plant purchased: " + parts[2]);
                } else {
                    System.out.println("Usage: purchase-plant -p <plant_name>");
                }
            }
            case "back" -> currentMenu = "game";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== PLANT SELECTION MENU ====================

    private void processPlantSelectionCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show" -> {
                if (parts.length > 1 && parts[1].equals("available")) {
                    view.showPlantList("Available plants:");
                } else {
                    view.showPlantList("All plants:");
                }
            }
            case "add" -> {
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    System.out.println("Plant added: " + parts[2]);
                } else {
                    System.out.println("Usage: add -t <plant_type>");
                }
            }
            case "remove" -> {
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    System.out.println("Plant removed: " + parts[2]);
                } else {
                    System.out.println("Usage: remove -t <plant_type>");
                }
            }
            case "boost" -> {
                if (parts.length >= 3 && parts[1].equals("-t")) {
                    System.out.println("Plant boosted: " + parts[2]);
                } else {
                    System.out.println("Usage: boost -t <plant_type>");
                }
            }
            case "start" -> {
                System.out.println("Game starting...");
                currentMenu = "play";
            }
            case "back" -> currentMenu = "game";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== TRAVEL LOG MENU ====================

    private void processTravelLogCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "page" -> {
                if (parts.length >= 3 && parts[1].equals("-p")) {
                    System.out.println("Showing page: " + parts[2]);
                } else {
                    System.out.println("Usage: page -p <quests|minigames>");
                }
            }
            case "show" -> System.out.println("Travel log content displayed.");
            case "claim" -> {
                if (parts.length >= 2) {
                    System.out.println("Quest reward claimed: " + parts[1]);
                } else {
                    System.out.println("Usage: claim <quest_id>");
                }
            }
            case "start" -> {
                if (parts.length >= 2) {
                    System.out.println("Mini-game started: " + parts[1]);
                } else {
                    System.out.println("Usage: start <minigame_name>");
                }
            }
            case "status" -> {
                if (parts.length >= 2) {
                    System.out.println("Mini-game status: " + parts[1]);
                } else {
                    System.out.println("Usage: status <minigame_name>");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== LEADERBOARD MENU ====================

    private void processLeaderboardCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show" -> view.showLeaderboard("Leaderboard displayed.");
            case "sort" -> {
                if (parts.length >= 3) {
                    System.out.println("Sorted by: " + parts[1] + " (" + parts[2] + ")");
                } else {
                    System.out.println("Usage: sort <column> <asc|desc>");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== SHOP MENU ====================

    private void processShopCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "list" -> view.showShopItems("Shop items displayed.");
            case "daily" -> view.showShopItems("Daily offers displayed.");
            case "buy" -> {
                if (parts.length >= 3 && parts[1].equals("-i") && parts.length >= 5 && parts[3].equals("-n")) {
                    System.out.println("Bought item " + parts[2] + " x" + parts[4]);
                } else {
                    System.out.println("Usage: buy -i <item_id> -n <count> [-t <plant_type>]");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== GREENHOUSE MENU ====================

    private void processGreenhouseCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "show" -> view.showGreenhouse("Greenhouse status displayed.");
            case "plant" -> {
                if (parts.length >= 3 && parts[1].equals("at")) {
                    System.out.println("Planting in greenhouse at: " + parts[2]);
                } else {
                    System.out.println("Usage: plant at (<x>, <y>)");
                }
            }
            case "collect" -> {
                if (parts.length >= 2) {
                    System.out.println("Collecting from greenhouse at: " + parts[1]);
                } else {
                    System.out.println("Usage: collect (<x>, <y>)");
                }
            }
            case "grow" -> {
                if (parts.length >= 2) {
                    System.out.println("Speeding up growth at: " + parts[1]);
                } else {
                    System.out.println("Usage: grow (<x>, <y>)");
                }
            }
            case "back" -> currentMenu = "main";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }

    // ==================== PLAY MENU (GAME) ====================

    private void processPlayCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "plant" -> {
                if (parts.length >= 3 && parts[1].equals("-t") && parts.length >= 5 && parts[3].equals("-l")) {
                    System.out.println("Planting " + parts[2] + " at " + parts[4]);
                } else {
                    System.out.println("Usage: plant -t <type> -l (<x>, <y>)");
                }
            }
            case "pluck" -> {
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    System.out.println("Plucking plant at " + parts[2]);
                } else {
                    System.out.println("Usage: pluck -l (<x>, <y>)");
                }
            }
            case "collect" -> {
                if (parts.length >= 4 && parts[1].equals("sun") && parts[2].equals("-l")) {
                    System.out.println("Collecting sun at " + parts[3]);
                } else {
                    System.out.println("Usage: collect sun -l (<x>, <y>)");
                }
            }
            case "feed" -> {
                if (parts.length >= 3 && parts[1].equals("-l")) {
                    System.out.println("Feeding plant at " + parts[2]);
                } else {
                    System.out.println("Usage: feed -l (<x>, <y>)");
                }
            }
            case "show" -> {
                if (parts.length > 1 && parts[1].equals("map")) {
                    view.showGameMap();
                } else if (parts.length > 1 && parts[1].equals("sun")) {
                    System.out.println("☀️ NOTE: To check actual sun amount, please go inside the Game Menu and type 'show sun'.");
                    view.showSunAmount(0);
                } else if (parts.length > 1 && parts[1].equals("plants")) {
                    view.showPlantList("Plant status:");
                } else if (parts.length > 1 && parts[1].equals("tile") && parts.length >= 4 && parts[2].equals("-l")) {
                    view.showTileStatus(parts[3]);
                } else {
                    System.out.println("Usage: show map | sun | plants | tile -l (<x>, <y>)");
                }
            }
            case "advance" -> {
                if (parts.length >= 4 && parts[1].equals("time") && parts[2].equals("-t")) {
                    try {
                        int ticks = Integer.parseInt(parts[3]);
                        System.out.println("Advanced " + ticks + " ticks.");
                    } catch (NumberFormatException e) {
                        System.out.println("ERROR: Invalid tick count.");
                    }
                } else {
                    System.out.println("Usage: advance time -t <count> ticks");
                }
            }
            case "zombies" -> {
                if (parts.length > 1 && parts[1].equals("info")) {
                    view.showZombieList("Zombies on field:");
                } else {
                    System.out.println("Usage: zombies info");
                }
            }
            case "cheat" -> {
                if (parts.length > 1 && parts[1].equals("spawn-zombie")) {
                    if (parts.length >= 5 && parts[2].equals("-t") && parts[4].equals("-l")) {
                        System.out.println("Spawned zombie " + parts[3] + " at " + parts[5]);
                    } else {
                        System.out.println("Usage: cheat spawn-zombie -t <type> -l (<x>, <y>)");
                    }
                } else if (parts.length > 1 && parts[1].equals("add-plant-food")) {
                    System.out.println("Added plant food (cheat)");
                } else if (parts.length > 1 && parts[1].equals("remove-cooldown")) {
                    System.out.println("Cooldowns removed (cheat)");
                } else if (parts.length > 1 && parts[1].equals("nuke")) {
                    System.out.println("NUKE RELEASED! All zombies killed.");
                } else if (parts.length > 1 && parts[1].equals("add-sun")) {
                    try {
                        int amount = Integer.parseInt(parts[2]);
                        System.out.println("ℹ️ Please use 'cheat add sun <amount>' inside the actual game menu to add suns.");
                    } catch (NumberFormatException e) {
                        System.out.println("ERROR: Invalid amount.");
                    }
                } else {
                    System.out.println("Usage: cheat spawn-zombie | add-plant-food | remove-cooldown | nuke | add-sun");
                }
            }
            case "back" -> currentMenu = "game";
            case "exit" -> isRunning = false;
            default -> view.showError("Unknown command. Type 'help' for available commands.");
        }
    }
}
