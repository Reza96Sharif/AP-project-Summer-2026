package Ap.Sut.model.repository;


import Ap.Sut.model.news.News;
import Ap.Sut.model.user.Gender;
import Ap.Sut.model.user.SecurityQuestion;
import Ap.Sut.model.user.User;
import Ap.Sut.model.util.HashUtil;

import java.time.LocalDateTime;
import java.util.Map;

public class DataInitializer {

    public static void initializeSampleData(Map<String, User> users) {
        if (users.isEmpty()) {
            // Sample user 1
            User user1 = new User(
                    "player1",
                    HashUtil.sha256("pass123"),
                    "Player One",
                    "player1@example.com",
                    Gender.MALE,
                    SecurityQuestion.Q1,
                    "answer"
            );
            user1.addCoins(5000);
            user1.addDiamonds(50);
            user1.addUnlockedPlant("Sunflower");
            user1.addUnlockedPlant("Peashooter");
            user1.addUnlockedPlant("WallNut");
            user1.addUnlockedPlant("SnowPea");
            user1.addUnlockedPlant("Repeater");
            user1.addUnlockedPlant("CherryBomb");
            user1.addCompletedStage("AncientEgypt_0");
            user1.addCompletedStage("AncientEgypt_1");
            user1.addCompletedStage("AncientEgypt_2");
            users.put("player1", user1);
// بعد از ساخت user1
            user1.addNews(new News("n1", "Welcome!", "Welcome to Plants vs. Zombies 2! Start your adventure now.", LocalDateTime.now()));
            user1.addNews(new News("n2", "New Plant Unlocked", "You have unlocked Sunflower! Plant it to generate sun.", LocalDateTime.now().minusHours(2)));
            user1.addNews(new News("n3", "Stage Complete", "You completed Ancient Egypt Stage 1! Great job!", LocalDateTime.now().minusDays(1)));
            // Sample user 2
            User user2 = new User(
                    "player2",
                    HashUtil.sha256("pass123"),
                    "Player Two",
                    "player2@example.com",
                    Gender.FEMALE,
                    SecurityQuestion.Q2,
                    "answer"
            );
            user2.addCoins(3000);
            user2.addDiamonds(30);
            user2.addUnlockedPlant("Sunflower");
            user2.addUnlockedPlant("Peashooter");
            user2.addUnlockedPlant("WallNut");
            user2.addCompletedStage("AncientEgypt_0");
            users.put("player2", user2);

            // Sample user 3
            User user3 = new User(
                    "player3",
                    HashUtil.sha256("pass123"),
                    "Player Three",
                    "player3@example.com",
                    Gender.MALE,
                    SecurityQuestion.Q3,
                    "answer"
            );
            user3.addCoins(8000);
            user3.addDiamonds(80);
            user3.addUnlockedPlant("Sunflower");
            user3.addUnlockedPlant("Peashooter");
            user3.addUnlockedPlant("WallNut");
            user3.addUnlockedPlant("SnowPea");
            user3.addUnlockedPlant("Repeater");
            user3.addUnlockedPlant("Threepeater");
            user3.addUnlockedPlant("MelonPult");
            user3.addCompletedStage("AncientEgypt_0");
            user3.addCompletedStage("AncientEgypt_1");
            user3.addCompletedStage("AncientEgypt_2");
            user3.addCompletedStage("AncientEgypt_3");
            users.put("player3", user3);

            System.out.println("Sample data initialized with 3 users!");
            System.out.println("Usernames: player1, player2, player3");
            System.out.println("Password for all: pass123");
        }
    }
}
