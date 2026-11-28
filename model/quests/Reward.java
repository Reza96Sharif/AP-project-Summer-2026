package Ap.Sut.model.quests;

public class Reward {

    private int coins;
    private int diamonds;
    private String unlockedPlant;
    private String unlockedStage;
    private int seedPackets;
    private String seedPacketPlant;

    public Reward() {
        this.coins = 0;
        this.diamonds = 0;
        this.unlockedPlant = null;
        this.unlockedStage = null;
        this.seedPackets = 0;
        this.seedPacketPlant = null;
    }

    public Reward coins(int amount) {
        this.coins = amount;
        return this;
    }

    public Reward diamonds(int amount) {
        this.diamonds = amount;
        return this;
    }

    public Reward unlockPlant(String plantName) {
        this.unlockedPlant = plantName;
        return this;
    }

    public Reward unlockStage(String stageName) {
        this.unlockedStage = stageName;
        return this;
    }

    public Reward seedPackets(String plantName, int amount) {
        this.seedPacketPlant = plantName;
        this.seedPackets = amount;
        return this;
    }

    public void apply() {
        System.out.println("Reward applied:");
        if (coins > 0) System.out.println("  +" + coins + " coins");
        if (diamonds > 0) System.out.println("  +" + diamonds + " diamonds");
        if (unlockedPlant != null) System.out.println("  + Plant unlocked: " + unlockedPlant);
        if (unlockedStage != null) System.out.println("  + Stage unlocked: " + unlockedStage);
        if (seedPackets > 0) System.out.println("  + " + seedPackets + " seed packets for " + seedPacketPlant);
    }

    public int getCoins() { return coins; }
    public int getDiamonds() { return diamonds; }
    public String getUnlockedPlant() { return unlockedPlant; }
    public String getUnlockedStage() { return unlockedStage; }
    public int getSeedPackets() { return seedPackets; }
    public String getSeedPacketPlant() { return seedPacketPlant; }
}
