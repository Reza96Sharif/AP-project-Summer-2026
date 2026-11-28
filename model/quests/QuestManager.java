package Ap.Sut.model.quests;

import Ap.Sut.model.user.User;
import Ap.Sut.model.game.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class QuestManager {

    private List<Quest> quests;

    public QuestManager() {
        this.quests = new ArrayList<>();
        initializeQuests();
    }

    private void initializeQuests() {
        // ========== 1. Daily Sun Collector ==========
        DailyQuest q1 = new DailyQuest(
                "q1", "Daily Sun Collector",
                "Collect 3000 sun in one day",
                3000, QuestPriority.MEDIUM,
                new Reward().coins(30), "sun_amount"
        );
        q1.unlock();
        quests.add(q1);

        // ========== 2. Chapter Hunter ==========
        MainQuest q2 = new MainQuest(
                        "q2", "Chapter Hunter",
                        "Defeat 50 zombies from Ancient Egypt chapter",
                QuestPriority.HIGH, 50,
                        new Reward().seedPackets("Random", 10), "Ancient Egypt"
                );
        q2.setUnlockCondition("stage:Egypt Stage 1");
        quests.add(q2);

        // ========== 3. Professional Plant Killer ==========
        DailyQuest q3 = new DailyQuest(
                "q3", "Professional Plant Killer",
                "Kill 10 zombies using only Peashooter",
                10, QuestPriority.HIGH,
                new Reward().unlockPlant("SnowPea"), "Peashooter"
        );
        q3.setUnlockCondition("plant:Peashooter");
        quests.add(q3);

        // ========== 4. Only Cactus ==========
        DailyQuest q4 = new DailyQuest(
                "q4", "Only Cactus",
                "Kill 10 zombies using only Cactus",
                10, QuestPriority.HIGH,
                new Reward().diamonds(20), "Cactus"
        );
        q4.setUnlockCondition("plant:Cactus");
        quests.add(q4);

        // ========== 5. Economic Plant Eater ==========
        MainQuest q5 = new MainQuest(
                        "q5", "Economic Plant Eater",
                        "Win a stage without losing more than 3 plants",
                QuestPriority.HIGH, 3,
                        new Reward().seedPackets("Random", 17), "n=3"
                );
        q5.setUnlockCondition("stage:Egypt Stage 2");
        quests.add(q5);

        // ========== 6. Defense Master ==========
        EpicQuest q6 = new EpicQuest(
                        "q6", "Defense Master",
                        "Complete a stage with exactly 0 sun remaining",
                QuestPriority.CRITICAL, 1,
                        new Reward().diamonds(200)
                );
        q6.setUnlockCondition("stage:Egypt Stage 3");
        quests.add(q6);

        // ========== 7. Speed Demon ==========
        MainQuest q7 = new MainQuest(
                        "q7", "Speed Demon",
                        "Kill 10 zombies within 30 seconds of first wave",
                QuestPriority.MEDIUM, 10,
                        new Reward().coins(500)
                );
        q7.setUnlockCondition("stage:Egypt Stage 1");
        quests.add(q7);

        // ========== 8. Professional Destroyer ==========
        DailyQuest q8 = new DailyQuest(
                "q8", "Professional Destroyer",
                "Use 3 explosive plants in one stage",
                3, QuestPriority.LOW,
                new Reward().coins(100)
        );
        q8.setUnlockCondition("plant:CherryBomb");
        quests.add(q8);

        // ========== 9. Symmetry ==========
        DailyQuest q9 = new DailyQuest(
                "q9", "Symmetry",
                "Finish the stage with a symmetrical garden",
                1, QuestPriority.HIGH,
                new Reward().coins(500)
        );
        q9.setUnlockCondition("stage:Caves Stage 1");
        quests.add(q9);

        // ========== 10. Family Massacre ==========
        DailyQuest q10 = new DailyQuest(
                "q10", "Family Massacre",
                "Only use Pea family plants to kill zombies",
                1, QuestPriority.MEDIUM,
                new Reward().coins(1000), "Pea"
        );
        q10.setUnlockCondition("stage:Egypt Stage 2");
        quests.add(q10);

        // ========== 11. Bloom in Constraints ==========
        DailyQuest q11 = new DailyQuest(
                "q11", "Bloom in Constraints",
                "Do not use any Explosive family plants",
                1, QuestPriority.HIGH,
                new Reward().diamonds(100), "Explosive"
        );
        q11.setUnlockCondition("stage:Beach Stage 1");
        quests.add(q11);

        // ========== 12. Night or Morning ==========
        EpicQuest q12 = new EpicQuest(
                        "q12", "Night or Morning",
                        "Complete a day stage using only night plants (Mushrooms)",
                QuestPriority.HIGH, 1,
                        new Reward().diamonds(20), "Shroom"
                );
        q12.setUnlockCondition("plant:SunShroom");
        quests.add(q12);

        // ========== 13. Win Streak ==========
        DailyQuest q13 = new DailyQuest(
                "q13", "Win Streak",
                "Win 5 stages in a row on hardest difficulty",
                5, QuestPriority.MEDIUM,
                new Reward().coins(5000)
        );
        q13.setUnlockCondition("stage:Egypt Stage 4");
        quests.add(q13);

        // ========== 14. Almost Victorious ==========
        DailyQuest q14 = new DailyQuest(
                "q14", "Almost Victorious",
                "Kill 10 zombies in first column of a row with no lawn mower",
                10, QuestPriority.MEDIUM,
                new Reward().coins(300)
        );
        q14.setUnlockCondition("stage:Caves Stage 2");
        quests.add(q14);

        // ========== 15. OCD Nemesis ==========
        DailyQuest q15 = new DailyQuest(
                "q15", "OCD Nemesis",
                "Win a stage with no symmetry in the garden (except middle row)",
                1, QuestPriority.MEDIUM,
                new Reward().coins(800)
        );
        q15.setUnlockCondition("stage:Beach Stage 2");
        quests.add(q15);

        // ========== 16. Cloudy Day ==========
        DailyQuest q16 = new DailyQuest(
                "q16", "Cloudy Day",
                "Complete a stage using only 3 sun-producing plants",
                3, QuestPriority.HIGH,
                new Reward().diamonds(10)
        );
        q16.setUnlockCondition("stage:Dark Ages Stage 1");
        quests.add(q16);

        // ========== 17. One Less Column ==========
        DailyQuest q17 = new DailyQuest(
                "q17", "One Less Column",
                "Win a stage without planting in column 3",
                1, QuestPriority.HIGH,
                new Reward().diamonds(10), "column=3"
        );
        q17.setUnlockCondition("stage:Caves Stage 3");
        quests.add(q17);

        // ========== 18. Undefended Row ==========
        DailyQuest q18 = new DailyQuest(
                "q18", "Undefended Row",
                "Win a stage without planting in row 2",
                1, QuestPriority.HIGH,
                new Reward().diamonds(20), "row=2"
        );
        q18.setUnlockCondition("stage:Beach Stage 3");
        quests.add(q18);

        // ========== 19. Undefended Cross ==========
        DailyQuest q19 = new DailyQuest(
                "q19", "Undefended Cross",
                "Win a stage with column 3 and row 3 empty",
                1, QuestPriority.HIGH,
                new Reward().diamonds(25), "min=3"
        );
        q19.setUnlockCondition("stage:Dark Ages Stage 2");
        quests.add(q19);

        // ========== 20. Lawn Mower Time ==========
        EpicQuest q20 = new EpicQuest(
                        "q20", "Lawn Mower Time",
                        "Kill at least 20 zombies with lawn mowers",
                QuestPriority.MEDIUM, 20,
                        new Reward().diamonds(20), "n=20"
                );
        q20.setUnlockCondition("stage:Dark Ages Stage 3");
        quests.add(q20);
    }

    public void updateAllQuests() {
        for (Quest quest : quests) {
            if (!quest.isCompleted() && quest.isUnlocked()) {
                quest.updateProgress();
            }
        }
    }

    public void updateQuest(String questId, int progress) {
        for (Quest quest : quests) {
            if (quest.getId().equals(questId) && !quest.isCompleted() && quest.isUnlocked()) {
                quest.addProgress(progress);
            }
        }
    }

    public void checkUnlockConditions(User user, Game game) {
        for (Quest quest : quests) {
            if (quest.isUnlocked()) continue;

            String condition = quest.getUnlockCondition();
            if (condition == null) {
                quest.unlock();
                System.out.println("🔓 Quest unlocked: " + quest.getName());
                continue;
            }

            if (condition.startsWith("stage:")) {
                String stageName = condition.substring(6);
                if (user.isStageCompleted(stageName)) {
                    quest.unlock();
                    System.out.println("🔓 Quest unlocked: " + quest.getName());
                }
            }

            if (condition.startsWith("plant:")) {
                String plantName = condition.substring(6);
                if (user.isPlantUnlocked(plantName)) {
                    quest.unlock();
                    System.out.println("🔓 Quest unlocked: " + quest.getName());
                }
            }
        }
    }

    public Quest getQuest(String id) {
        for (Quest quest : quests) {
            if (quest.getId().equals(id)) {
                return quest;
            }
        }
        return null;
    }

    public List<Quest> getQuestsByPriority(QuestPriority priority) {
        return quests.stream()
                .filter(q -> q.getPriority() == priority)
                .collect(Collectors.toList());
    }

    public List<Quest> getQuestsByType(QuestType type) {
        return quests.stream()
                .filter(q -> q.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Quest> getActiveQuests() {
        return quests.stream()
                .filter(q -> q.isUnlocked() && !q.isCompleted() && !q.isClaimed())
                .collect(Collectors.toList());
    }

    public List<Quest> getCompletedQuests() {
        return quests.stream()
                .filter(Quest::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Quest> getClaimableQuests() {
        return quests.stream()
                .filter(q -> q.isUnlocked() && q.isCompleted() && !q.isClaimed())
                .collect(Collectors.toList());
    }

    public List<Quest> getLockedQuests() {
        return quests.stream()
                .filter(q -> !q.isUnlocked())
                .collect(Collectors.toList());
    }

    public String getQuestsDisplay() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== QUESTS ==========\n");

        // Critical
        sb.append("\n[CRITICAL]\n");
        boolean hasCritical = false;
        for (Quest q : getQuestsByPriority(QuestPriority.CRITICAL)) {
            if (q.isUnlocked()) {
                sb.append("  ").append(q.getStatusString()).append("\n");
                hasCritical = true;
            }
        }
        if (!hasCritical) {
            sb.append("  No critical quests available.\n");
        }

        // High
        sb.append("\n[HIGH]\n");
        boolean hasHigh = false;
        for (Quest q : getQuestsByPriority(QuestPriority.HIGH)) {
            if (q.isUnlocked()) {
                sb.append("  ").append(q.getStatusString()).append("\n");
                hasHigh = true;
            }
        }
        if (!hasHigh) {
            sb.append("  No high priority quests available.\n");
        }

        // Medium
        sb.append("\n[MEDIUM]\n");
        boolean hasMedium = false;
        for (Quest q : getQuestsByPriority(QuestPriority.MEDIUM)) {
            if (q.isUnlocked()) {
                sb.append("  ").append(q.getStatusString()).append("\n");
                hasMedium = true;
            }
        }
        if (!hasMedium) {
            sb.append("  No medium priority quests available.\n");
        }

        // Low
        sb.append("\n[LOW]\n");
        boolean hasLow = false;
        for (Quest q : getQuestsByPriority(QuestPriority.LOW)) {
            if (q.isUnlocked()) {
                sb.append("  ").append(q.getStatusString()).append("\n");
                hasLow = true;
            }
        }
        if (!hasLow) {
            sb.append("  No low priority quests available.\n");
        }

        // Locked quests
        List<Quest> locked = getLockedQuests();
        if (!locked.isEmpty()) {
            sb.append("\n[LOCKED]\n");
            for (Quest q : locked) {
                sb.append("  ").append(q.getStatusString()).append("\n");
            }
        }

        sb.append("\n=============================\n");
        return sb.toString();
    }

    public List<Quest> getAllQuests() { return quests; }
    public int getQuestCount() { return quests.size(); }
}
