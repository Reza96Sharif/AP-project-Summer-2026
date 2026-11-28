package Ap.Sut.model.repository;

 import Ap.Sut.model.user.User;

 import java.util.*;

public class LeaderboardRepository {

    private List<User> leaderboard;

    public LeaderboardRepository() {
        this.leaderboard = new ArrayList<>();
    }

    public void updateLeaderboard(Map<String, User> users) {
        leaderboard.clear();
        leaderboard.addAll(users.values());
        sortByStages();
    }

    public void sortByStages() {
        leaderboard.sort((a, b) -> Integer.compare(b.getStagesCompleted(), a.getStagesCompleted()));
    }

    public void sortByCoins() {
        leaderboard.sort((a, b) -> Integer.compare(b.getCoins(), a.getCoins()));
    }

    public void sortByDiamonds() {
        leaderboard.sort((a, b) -> Integer.compare(b.getDiamonds(), a.getDiamonds()));
    }

    public void sortByMewo() {
        leaderboard.sort((a, b) -> Integer.compare(b.getMaxMewoPoint(), a.getMaxMewoPoint()));
    }

    public void sortByUsername() {
        leaderboard.sort(Comparator.comparing(User::getUsername));
    }

    public List<User> getTopPlayers(int n) {
        if (n > leaderboard.size()) {
            n = leaderboard.size();
        }
        return new ArrayList<>(leaderboard.subList(0, n));
    }

    public List<User> getLeaderboard() {
        return new ArrayList<>(leaderboard);
    }
}
