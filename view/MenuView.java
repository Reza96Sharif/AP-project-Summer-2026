package Ap.Sut.view;


import Ap.Sut.model.user.User;

public class MenuView {

    public void showWelcome() {
        System.out.println("\n========================================");
        System.out.println("  PLANTS VS ZOMBIES");
        System.out.println("  Advanced Programming - Sharif UT");
        System.out.println("========================================\n");
    }

    public void showGoodbye() {
        System.out.println("\n========================================");
        System.out.println("  Goodbye! See you next time!");
        System.out.println("========================================\n");
    }

    public void showMenuWithHelp(String menuName) {
        System.out.println("\n========== " + menuName.toUpperCase() + " MENU ==========");
        System.out.println("Type 'help' to see available commands.");
        System.out.print("> ");
    }

    public void showHelp(String menuName) {
        switch (menuName) {
            case "register":
                showRegisterHelp();
                break;
            case "login":
                showLoginHelp();
                break;
            case "main":
                showMainHelp();
                break;
            case "profile":
                showProfileHelp();
                break;
            case "game":
                showGameHelp();
                break;
            case "settings":
                showSettingsHelp();
                break;
            case "news":
                showNewsHelp();
                break;
            case "collection":
                showCollectionHelp();
                break;
            case "plantsel":
                showPlantSelectionHelp();
                break;
            case "travel":
                showTravelLogHelp();
                break;
            case "leaderboard":
                showLeaderboardHelp();
                break;
            case "shop":
                showShopHelp();
                break;
            case "greenhouse":
                showGreenhouseHelp();
                break;
            case "play":
                showGamePlayHelp();
                break;
            default:
                System.out.println("No help available for: " + menuName);
        }
    }

    // ==================== HELP METHODS ====================

    public void showMainHelp() {
        System.out.println("\nCommands:");
        System.out.println("  play          - Enter game menu");
        System.out.println("  settings      - Change game settings");
        System.out.println("  news          - View news");
        System.out.println("  profile       - View/Edit profile");
        System.out.println("  shop          - Enter shop");
        System.out.println("  greenhouse    - Enter greenhouse");
        System.out.println("  network       - Network menu (Coming soon!)");
        System.out.println("  logout        - Logout");
        System.out.println("  exit          - Exit game");
        System.out.println("  help          - Show this help");
    }

    public void showRegisterHelp() {
        System.out.println("\nCommands:");
        System.out.println("  register -u <username> -p <password> <confirm> -n <nickname> -e <email> -g <gender>");
        System.out.println("  pick question -q <number> -a <answer> -c <confirm>");
        System.out.println("  login");
        System.out.println("  exit");
        System.out.println("  help");
    }

    public void showLoginHelp() {
        System.out.println("\nCommands:");
        System.out.println("  login -u <username> -p <password> [-stay-logged-in]");
        System.out.println("  forget password -u <username> -e <email>");
        System.out.println("  answer -a <answer>");
        System.out.println("  register");
        System.out.println("  exit");
        System.out.println("  help");
    }

    public void showProfileHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show-info                    - Show user info");
        System.out.println("  change-username -u <name>    - Change username");
        System.out.println("  change-nickname -u <name>    - Change nickname");
        System.out.println("  change-email -e <email>      - Change email");
        System.out.println("  change-password -p <new> -o <old> - Change password");
        System.out.println("  back                         - Return to main menu");
        System.out.println("  exit                         - Exit game");
        System.out.println("  help                         - Show this help");
    }

    public void showGameHelp() {
        System.out.println("\nCommands:");
        System.out.println("  enter chapter -c <name>  - Enter a chapter");
        System.out.println("  collection               - Open collection");
        System.out.println("  greenhouse               - Open greenhouse");
        System.out.println("  travel                   - Open travel log");
        System.out.println("  leaderboard              - Open leaderboard");
        System.out.println("  wallet                   - Show wallet");
        System.out.println("  cheat add <n> <coin/diamond> - Cheat");
        System.out.println("  back                     - Return to main menu");
        System.out.println("  exit                     - Exit game");
        System.out.println("  help                     - Show this help");
    }

    public void showSettingsHelp() {
        System.out.println("\nCommands:");
        System.out.println("  change-difficulty -l <1-5>  - Change difficulty");
        System.out.println("  show                        - Show current settings");
        System.out.println("  back                        - Return to main menu");
        System.out.println("  exit                        - Exit game");
        System.out.println("  help                        - Show this help");
    }

    public void showNewsHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show-unread  - Show unread news");
        System.out.println("  show-all     - Show all news");
        System.out.println("  back         - Return to main menu");
        System.out.println("  exit         - Exit game");
        System.out.println("  help         - Show this help");
    }

    public void showCollectionHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show-plants          - Show your unlocked plants");
        System.out.println("  show-all-plants      - Show all plants in game");
        System.out.println("  show-zombies         - Show zombies you've seen");
        System.out.println("  show-all-zombies     - Show all zombies in game");
        System.out.println("  show-plant -p <name> - Show plant details");
        System.out.println("  show-zombie -z <name> - Show zombie details");
        System.out.println("  upgrade-plant -p <name> - Upgrade a plant");
        System.out.println("  purchase-plant -p <name> - Purchase a plant");
        System.out.println("  back                 - Return to game menu");
        System.out.println("  exit                 - Exit game");
        System.out.println("  help                 - Show this help");
    }

    public void showPlantSelectionHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show [available]");
        System.out.println("  add -t <type>");
        System.out.println("  remove -t <type>");
        System.out.println("  boost -t <type>");
        System.out.println("  start");
        System.out.println("  back");
        System.out.println("  exit");
        System.out.println("  help");
    }

    public void showTravelLogHelp() {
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

    public void showLeaderboardHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show                    - Show leaderboard");
        System.out.println("  sort <column> <asc|desc> - Sort by column");
        System.out.println("  back                    - Return to main menu");
        System.out.println("  exit                    - Exit game");
        System.out.println("  help                    - Show this help");
    }

    public void showShopHelp() {
        System.out.println("\nCommands:");
        System.out.println("  list                 - Show items");
        System.out.println("  daily                - Show daily offer");
        System.out.println("  buy -i <id> -n <count> [-t <type>] - Buy item");
        System.out.println("  back                 - Return to main menu");
        System.out.println("  exit                 - Exit game");
        System.out.println("  help                 - Show this help");
    }

    public void showGreenhouseHelp() {
        System.out.println("\nCommands:");
        System.out.println("  show                     - Show greenhouse status");
        System.out.println("  plant at (<x>, <y>)      - Plant in pot");
        System.out.println("  collect (<x>, <y>)       - Collect grown plant");
        System.out.println("  grow (<x>, <y>)          - Speed up growth (with diamonds)");
        System.out.println("  back                     - Return to main menu");
        System.out.println("  exit                     - Exit game");
        System.out.println("  help                     - Show this help");
    }

    public void showGamePlayHelp() {
        System.out.println("\nCommands:");
        System.out.println("  plant -t <type> -l (<x>, <y>)");
        System.out.println("  pluck -l (<x>, <y>)");
        System.out.println("  collect sun -l (<x>, <y>)");
        System.out.println("  feed -l (<x>, <y>)");
        System.out.println("  show map");
        System.out.println("  show sun");
        System.out.println("  show plants");
        System.out.println("  show tile -l (<x>, <y>)");
        System.out.println("  advance time -t <count> ticks");
        System.out.println("  zombies info");
        System.out.println("  cheat spawn-zombie -t <type> -l (<x>, <y>)");
        System.out.println("  cheat add-plant-food");
        System.out.println("  cheat remove-cooldown");
        System.out.println("  cheat nuke");
        System.out.println("  back");
        System.out.println("  exit");
        System.out.println("  help");
    }

    // ==================== DISPLAY METHODS ====================

    public void showError(String message) {
        System.out.println("ERROR: " + message);
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showUserProfile(User user) {
        if (user == null) {
            System.out.println("No user logged in.");
            return;
        }
        System.out.println("\n========================================");
        System.out.println("  USER PROFILE");
        System.out.println("========================================");
        System.out.println("  Username        : " + user.getUsername());
        System.out.println("  Nickname        : " + user.getNickname());
        System.out.println("  Email           : " + user.getEmail());
        System.out.println("  Gender          : " + user.getGender());
        System.out.println("  Coins           : " + user.getCoins());
        System.out.println("  Diamonds        : " + user.getDiamonds());
        System.out.println("  Plant Foods     : " + user.getPlantFoods() + "/3");
        System.out.println("  Games Played    : " + user.getTotalGamesPlayed());
        System.out.println("  Stages Completed: " + user.getStagesCompleted());
        System.out.println("  Max Mewo Points : " + user.getMaxMewoPoint());
        System.out.println("  Plants Unlocked : " + user.getUnlockedPlants().size());
        System.out.println("  Zombies Seen    : " + user.getSeenZombies().size());
        System.out.println("========================================");
    }

    public void showWallet(int coins, int diamonds) {
        System.out.println("\n========== WALLET ==========");
        System.out.println("  Coins    : " + coins);
        System.out.println("  Diamonds : " + diamonds);
        System.out.println("============================");
    }

    public void showPlantList(String message) {
        System.out.println("\n" + message);
        System.out.println("  - Sunflower");
        System.out.println("  - Peashooter");
        System.out.println("  - Wall-nut");
        System.out.println("  - Snow Pea");
        System.out.println("  - Repeater");
        System.out.println("  - ... (more plants)");
    }

    public void showZombieList(String message) {
        System.out.println("\n" + message);
        System.out.println("  - Basic Zombie");
        System.out.println("  - Cone Head");
        System.out.println("  - Bucket Head");
        System.out.println("  - Gargantuar");
        System.out.println("  - ... (more zombies)");
    }

    public void showPlantDetail(String plantName) {
        System.out.println("\n========================================");
        System.out.println("  PLANT: " + plantName);
        System.out.println("========================================");
        System.out.println("  Cost      : 50 sun");
        System.out.println("  Health    : 100");
        System.out.println("  Damage    : 20");
        System.out.println("  Cooldown  : 5 seconds");
        System.out.println("  Tags      : [Pea, Day]");
        System.out.println("========================================");
    }

    public void showZombieDetail(String zombieName) {
        System.out.println("\n========================================");
        System.out.println("  ZOMBIE: " + zombieName);
        System.out.println("========================================");
        System.out.println("  Health    : 100");
        System.out.println("  Speed     : 0.5");
        System.out.println("  Damage    : 10");
        System.out.println("  Armor     : None");
        System.out.println("========================================");
    }

    public void showNews(String message) {
        System.out.println("\n========== NEWS ==========");
        System.out.println("  " + message);
        System.out.println("  - New plant unlocked: Sunflower");
        System.out.println("  - New zombie seen: Cone Head");
        System.out.println("  - Stage completed: Ancient Egypt - Stage 1");
        System.out.println("============================");
    }

    public void showLeaderboard(String message) {
        System.out.println("\n========== LEADERBOARD ==========");
        System.out.println("  " + message);
        System.out.println("  Rank  Username    Stage  Mewo");
        System.out.println("  ----  --------    -----  ----");
        System.out.println("  1     player1     Stage3  1500");
        System.out.println("  2     player2     Stage2  1200");
        System.out.println("  3     player3     Stage1   800");
        System.out.println("=================================");
    }

    public void showShopItems(String message) {
        System.out.println("\n========== SHOP ==========");
        System.out.println("  " + message);
        System.out.println("  1. Gold (Pot)    - 2000 coins");
        System.out.println("  2. Plant Food    - 3 diamonds");
        System.out.println("  3. Random Seed   - 1000 coins (5 packets)");
        System.out.println("  4. Selected Seed - 5 diamonds (10 packets)");
        System.out.println("============================");
    }

    public void showGreenhouse(String message) {
        System.out.println("\n========== GREENHOUSE ==========");
        System.out.println("  " + message);
        System.out.println("  Row 1: [LOCKED] [LOCKED] [EMPTY] [EMPTY]");
        System.out.println("  Row 2: [EMPTY] [EMPTY] [EMPTY] [EMPTY]");
        System.out.println("  Row 3: [READY]  [EMPTY] [EMPTY] [EMPTY]");
        System.out.println("  Row 4: [EMPTY] [EMPTY] [EMPTY] [EMPTY]");
        System.out.println("==================================");
    }

    public void showGameMap() {
        System.out.println("\n========== GAME MAP ==========");
        System.out.println("  Wave: 3 | Sun: 150 | Plant Foods: 2");
        System.out.println("  Row 0: [  ] [  ] [P ] [Z ] [  ] [  ] [  ] [  ] [  ]");
        System.out.println("  Row 1: [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ]");
        System.out.println("  Row 2: [  ] [P ] [  ] [  ] [  ] [Z ] [  ] [  ] [  ]");
        System.out.println("  Row 3: [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ]");
        System.out.println("  Row 4: [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ] [  ]");
        System.out.println("  Lawn Mowers: [x] [x] [ ] [ ] [ ]");
        System.out.println("=================================");
    }

    public void showSunAmount(int amount) {
        System.out.println("Sun amount: " + amount);
    }

    public void showTileStatus(String location) {
        System.out.println("Tile " + location + " status:");
        System.out.println("  Plant: None");
        System.out.println("  Zombies: 0");
        System.out.println("  Type: Normal");
    }
}
