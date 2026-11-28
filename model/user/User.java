package Ap.Sut.model.user;

import Ap.Sut.model.greenhouse.GreenhousePot;
import Ap.Sut.model.news.News;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class User implements Serializable {

    private static final long serialVersionUID = 3L;

    private String username;
    private String passwordHash;
    private String nickname;
    private String email;
    private Gender gender;
    // ===== پیشنهاد روزانه فروشگاه =====
    private String dailyOfferDate = ""; // ذخیره به صورت "yyyy-MM-dd"
    private SecurityQuestion securityQuestion;
    private String securityAnswer;

    private int coins;
    private int diamonds;
    private int plantFoods;
    private static final int MAX_PLANT_FOODS = 3;

    private boolean isLoggedIn;
    private boolean stayLoggedIn;
    private LocalDateTime lastLoginDate;

    private int totalGamesPlayed;
    private int stagesCompleted; // ✅ شمارنده واقعی (همگام با لیست)
    private int maxMewoPoint;

    private int difficultyLevel = 3;

    private List<String> unlockedPlants;
    private List<String> seenZombies;
    private List<String> completedStages;
    private List<String> completedMiniGames;
    private List<String> completedQuests;
    private List<String> unlockedChapters;

    private Map<String, Integer> seedPackets = new HashMap<>();
    private Map<String, Integer> plantLevels = new HashMap<>();
    private int gameSpeed = 1;          // 1 تا 3
    private boolean showGrid = false;
    private boolean debugMode = false;
    // ===== فیلدهای جدید برای فروشگاه =====
    private String dailyOfferStartTime = ""; // ذخیره زمان شروع پیشنهاد روزانه (برای محاسبه مدت اعتبار)
    public String getDailyOfferStartTime() {
        return dailyOfferStartTime;
    }

    public void setDailyOfferStartTime(String dailyOfferStartTime) {
        this.dailyOfferStartTime = dailyOfferStartTime;
    }
    // getter/setter
    public int getGameSpeed() { return gameSpeed; }
    public void setGameSpeed(int speed) { this.gameSpeed = Math.max(1, Math.min(3, speed)); }
    public boolean isShowGrid() { return showGrid; }
    public void setShowGrid(boolean showGrid) { this.showGrid = showGrid; }
    public boolean isDebugMode() { return debugMode; }
    public void setDebugMode(boolean debugMode) { this.debugMode = debugMode; }
    private static final String[] DEFAULT_PLANTS = {"Sunflower", "Peashooter", "WallNut", "SnowPea", "Repeater"};
    public String getDailyOfferDate() {
        return dailyOfferDate;
    }

    public void setDailyOfferDate(String dailyOfferDate) {
        this.dailyOfferDate = dailyOfferDate;
    }


    // ===== فیلدهای جدید =====
    private String dailyPlantName = "";

    // ===== Getter و Setter =====
    public String getDailyPlantName() {
        return dailyPlantName;
    }

    public void setDailyPlantName(String dailyPlantName) {
        this.dailyPlantName = dailyPlantName;
    }


    // ========== Constructors ==========

    public User(String username, String passwordHash, String nickname,
                String email, Gender gender) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.email = email;
        this.gender = gender;
        this.coins = 0;
        this.diamonds = 0;
        this.plantFoods = 0;
        this.isLoggedIn = false;
        this.stayLoggedIn = false;
        this.lastLoginDate = LocalDateTime.now();
        this.totalGamesPlayed = 0;
        this.stagesCompleted = 0;
        this.maxMewoPoint = 0;
        this.difficultyLevel = 3;
        this.unlockedPlants = new ArrayList<>();
        this.seenZombies = new ArrayList<>();
        this.completedStages = new ArrayList<>();
        this.completedMiniGames = new ArrayList<>();
        this.completedQuests = new ArrayList<>();
        this.seedPackets = new HashMap<>();
        this.plantLevels = new HashMap<>();

        this.unlockedChapters = new ArrayList<>();
        this.unlockedChapters.add("AncientEgypt");

        addDefaultPlants();
    }

    public User(String username, String passwordHash, String nickname,
                String email, Gender gender, SecurityQuestion securityQuestion,
                String securityAnswer) {
        this(username, passwordHash, nickname, email, gender);
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
    }

    private void addDefaultPlants() {
        for (String plant : DEFAULT_PLANTS) {
            if (!unlockedPlants.contains(plant)) {
                unlockedPlants.add(plant);
            }
            if (!plantLevels.containsKey(plant)) {
                plantLevels.put(plant, 1);
            }
        }
    }

    // ========== Resource methods ==========
    public void addCoins(int amount) { this.coins += amount; }

    public void addDiamonds(int amount) { this.diamonds += amount; }

    public void incrementGamesPlayed() { this.totalGamesPlayed++; }

    public void setMaxMewoPoint(int points) {
        if (points > this.maxMewoPoint) {
            this.maxMewoPoint = points;
        }
    }
    // در کلاس User
    private List<News> newsList = new ArrayList<>();
    private transient List<String> readNewsIds = new ArrayList<>(); // transient برای Serializable

    // متدها
    public List<News> getNewsList() { return newsList; }
    public void setNewsList(List<News> newsList) { this.newsList = newsList; }

    public void addNews(News news) {
        newsList.add(news);
    }

    public List<News> getUnreadNews() {
        return newsList.stream()
            .filter(n -> !n.isRead())
            .collect(Collectors.toList());
    }

    public int getUnreadNewsCount() {
        return (int) newsList.stream().filter(n -> !n.isRead()).count();
    }

    public void markNewsAsRead(String newsId) {
        for (News n : newsList) {
            if (n.getId().equals(newsId)) {
                n.setRead(true);
                break;
            }
        }
    }

    public void markAllNewsAsRead() {
        for (News n : newsList) {
            n.setRead(true);
        }
    }
    public int getMaxMewoPoint() { return maxMewoPoint; }

    // ========== readObject for backward compatibility ==========
    private void readObject(ObjectInputStream ois) throws IOException, ClassNotFoundException {
        ois.defaultReadObject();

        if (this.seedPackets == null) this.seedPackets = new HashMap<>();
        if (this.plantLevels == null) this.plantLevels = new HashMap<>();
        if (this.unlockedChapters == null) {
            this.unlockedChapters = new ArrayList<>();
            this.unlockedChapters.add("AncientEgypt");
        }
        if (this.newsList == null) this.newsList = new ArrayList<>();
        if (this.readNewsIds == null) this.readNewsIds = new ArrayList<>();

        // ===== مقداردهی فیلدهای گلخانه برای کاربران قدیمی =====
        if (this.greenhousePots == null) {
            this.greenhousePots = new ArrayList<>();
        }
        if (this.boostedPlants == null) {
            this.boostedPlants = new HashSet<>();
        }

        if (this.completedStages != null) {
            this.stagesCompleted = this.completedStages.size();
        }

        addDefaultPlants();
    }
    private List<GreenhousePot> greenhousePots = new ArrayList<>();
    private Set<String> boostedPlants = new HashSet<>();

    public List<GreenhousePot> getGreenhousePots() { return greenhousePots; }
    public void setGreenhousePots(List<GreenhousePot> pots) { this.greenhousePots = pots; }
    public boolean hasBoost(String plant) { return boostedPlants.contains(plant); }
    public void addBoost(String plant) { boostedPlants.add(plant); }
    public void consumeBoost(String plant) { boostedPlants.remove(plant); }
    // ========== Getters & Setters ==========
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public SecurityQuestion getSecurityQuestion() { return securityQuestion; }
    public void setSecurityQuestion(SecurityQuestion securityQuestion) { this.securityQuestion = securityQuestion; }
    public String getSecurityAnswer() { return securityAnswer; }
    public void setSecurityAnswer(String securityAnswer) { this.securityAnswer = securityAnswer; }
    public boolean checkSecurityAnswer(String answer) { return securityAnswer != null && securityAnswer.equals(answer); }

    // ========== Difficulty Level ==========
    public int getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(int difficultyLevel) {
        if (difficultyLevel < 1) this.difficultyLevel = 1;
        else if (difficultyLevel > 5) this.difficultyLevel = 5;
        else this.difficultyLevel = difficultyLevel;
    }

    // ========== Resources ==========
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }
    public boolean hasEnoughCoins(int amount) { return this.coins >= amount; }
    public void spendCoins(int amount) { if (hasEnoughCoins(amount)) this.coins -= amount; }

    public int getDiamonds() { return diamonds; }
    public void setDiamonds(int diamonds) { this.diamonds = diamonds; }
    public boolean hasEnoughDiamonds(int amount) { return this.diamonds >= amount; }
    public void spendDiamonds(int amount) { if (hasEnoughDiamonds(amount)) this.diamonds -= amount; }

    public int getPlantFoods() { return plantFoods; }
    public void setPlantFoods(int plantFoods) { this.plantFoods = Math.min(plantFoods, MAX_PLANT_FOODS); }
    public void addPlantFood() { if (plantFoods < MAX_PLANT_FOODS) plantFoods++; }
    public boolean canAddPlantFood() { return plantFoods < MAX_PLANT_FOODS; }
    public boolean hasPlantFood() { return plantFoods > 0; }
    public void usePlantFood() { if (hasPlantFood()) plantFoods--; }

    // ========== Login ==========
    public boolean isLoggedIn() { return isLoggedIn; }
    public void setLoggedIn(boolean loggedIn) { isLoggedIn = loggedIn; }
    public boolean isStayLoggedIn() { return stayLoggedIn; }
    public void setStayLoggedIn(boolean stayLoggedIn) { this.stayLoggedIn = stayLoggedIn; }
    public LocalDateTime getLastLoginDate() { return lastLoginDate; }
    public void setLastLoginDate(LocalDateTime lastLoginDate) { this.lastLoginDate = lastLoginDate; }

    // ========== Progress ==========
    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public void incrementTotalGamesPlayed() { this.totalGamesPlayed++; }

    // ✅ متد جدید برای رفع ارور
    public void incrementStagesCompleted() {
        this.stagesCompleted++;
    }

    public int getStagesCompleted() {
        return stagesCompleted;
    }

    public void updateMaxMewoPoint(int newScore) { this.maxMewoPoint = Math.max(this.maxMewoPoint, newScore); }

    // ========== Plants & Levels ==========
    public List<String> getUnlockedPlants() { return unlockedPlants; }
    public void setUnlockedPlants(List<String> unlockedPlants) { this.unlockedPlants = unlockedPlants; }

    public void addUnlockedPlant(String plantName) {
        if (!unlockedPlants.contains(plantName)) {
            unlockedPlants.add(plantName);
            plantLevels.putIfAbsent(plantName, 1);
        }
    }

    public boolean isPlantUnlocked(String plantName) {
        for (String def : DEFAULT_PLANTS) {
            if (def.equals(plantName)) return true;
        }
        return unlockedPlants.contains(plantName);
    }

    public Map<String, Integer> getPlantLevels() {
        if (plantLevels == null) plantLevels = new HashMap<>();
        return plantLevels;
    }

    public int getPlantLevel(String plantName) {
        if (plantLevels == null) plantLevels = new HashMap<>();
        return plantLevels.getOrDefault(plantName, 1);
    }

    public void levelUpPlant(String plantName) {
        int currentLvl = getPlantLevel(plantName);
        plantLevels.put(plantName, currentLvl + 1);
    }

    // ========== Zombies ==========
    public List<String> getSeenZombies() { return seenZombies; }
    public void setSeenZombies(List<String> seenZombies) { this.seenZombies = seenZombies; }
    public void addSeenZombie(String zombieName) { if (!seenZombies.contains(zombieName)) seenZombies.add(zombieName); }
    public boolean isZombieSeen(String zombieName) { return seenZombies.contains(zombieName); }

    // ========== Stages ==========
    public List<String> getCompletedStages() { return completedStages; }
    public void setCompletedStages(List<String> completedStages) { this.completedStages = completedStages; }

    public void addCompletedStage(String stageId) {
        if (!completedStages.contains(stageId)) {
            completedStages.add(stageId);
            stagesCompleted++; // ✅ همگامسازی
        }
    }

    public boolean isStageCompleted(String stageId) { return completedStages.contains(stageId); }

    // ========== Chapters ==========
    public List<String> getUnlockedChapters() { return unlockedChapters; }
    public void setUnlockedChapters(List<String> unlockedChapters) { this.unlockedChapters = unlockedChapters; }
    public void addUnlockedChapter(String chapterName) {
        if (!unlockedChapters.contains(chapterName)) {
            unlockedChapters.add(chapterName);
        }
    }
    public boolean isChapterUnlocked(String chapterName) {
        return unlockedChapters != null && unlockedChapters.contains(chapterName);
    }

    // ========== MiniGames ==========
    public List<String> getCompletedMiniGames() { return completedMiniGames; }
    public void setCompletedMiniGames(List<String> completedMiniGames) { this.completedMiniGames = completedMiniGames; }
    public void addCompletedMiniGame(String miniGameId) { if (!completedMiniGames.contains(miniGameId)) completedMiniGames.add(miniGameId); }
    public boolean isMiniGameCompleted(String miniGameId) { return completedMiniGames.contains(miniGameId); }

    // ========== Quests ==========
    public List<String> getCompletedQuests() { return completedQuests; }
    public void setCompletedQuests(List<String> completedQuests) { this.completedQuests = completedQuests; }
    public void addCompletedQuest(String questId) { if (!completedQuests.contains(questId)) completedQuests.add(questId); }
    public boolean isQuestCompleted(String questId) { return completedQuests.contains(questId); }

    // ========== Seed Packets ==========
    public void addSeedPackets(String plantName, int amount) {
        seedPackets.put(plantName, seedPackets.getOrDefault(plantName, 0) + amount);
    }
    public int getSeedPackets(String plantName) {
        if (seedPackets == null) seedPackets = new HashMap<>();
        return seedPackets.getOrDefault(plantName, 0);
    }
    public void useSeedPackets(String plantName, int amount) {
        int current = getSeedPackets(plantName);
        if (current >= amount) {
            seedPackets.put(plantName, current - amount);
        } else {
            throw new IllegalArgumentException("Not enough seed packets for " + plantName);
        }
    }

    public boolean upgradePlant(User user, String plantName) {
        int currentLevel = user.getPlantLevel(plantName);
        int requiredCoins = 100 * currentLevel;
        int requiredSeeds = 5 + (currentLevel - 1) * 2;

        if (!user.hasEnoughCoins(requiredCoins)) {
            System.out.println("❌ سکه کافی نیست! نیاز به: " + requiredCoins + " سکه.");
            return false;
        }
        if (user.getSeedPackets(plantName) < requiredSeeds) {
            System.out.println("❌ کارت دانه کافی نیست! نیاز به: " + requiredSeeds + " کارت.");
            return false;
        }

        user.spendCoins(requiredCoins);
        user.useSeedPackets(plantName, requiredSeeds);
        user.levelUpPlant(plantName);

        System.out.println("🎉 گیاه " + plantName + " با موفقیت به لول " + user.getPlantLevel(plantName) + " ارتقا یافت!");
        return true;
    }
}
