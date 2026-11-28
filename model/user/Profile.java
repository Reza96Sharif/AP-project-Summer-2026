package Ap.Sut.model.user;

public class Profile {

    private String username;
    private String nickname;
    private int totalGamesPlayed;
    private int coins;
    private int diamonds;
    private int stagesCompleted;
    private int maxMewoPoint;

    public Profile(User user) {
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.totalGamesPlayed = user.getTotalGamesPlayed();
        this.coins = user.getCoins();
        this.diamonds = user.getDiamonds();
        this.stagesCompleted = user.getStagesCompleted();
        this.maxMewoPoint = user.getMaxMewoPoint();
    }

    public String getUsername() { return username; }
    public String getNickname() { return nickname; }
    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public int getCoins() { return coins; }
    public int getDiamonds() { return diamonds; }
    public int getStagesCompleted() { return stagesCompleted; }
    public int getMaxMewoPoint() { return maxMewoPoint; }

    @Override
    public String toString() {
        return "================================================\n" +
                "USER PROFILE\n" +
                "================================================\n" +
                "Username        : " + username + "\n" +
                "Nickname        : " + nickname + "\n" +
                "Games Played    : " + totalGamesPlayed + "\n" +
                "Coins           : " + coins + "\n" +
                "Diamonds        : " + diamonds + "\n" +
                "Stages Completed: " + stagesCompleted + "\n" +
                "Max Mewo Points : " + maxMewoPoint + "\n" +
                "================================================";
    }
}
