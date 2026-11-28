package Ap.Sut.model.repository;

 import Ap.Sut.model.quests.*;

 import java.util.*;

public class QuestRepository {

    private List<Quest> quests;

    public QuestRepository() {
        this.quests = new ArrayList<>();
        loadAllQuests();
    }

    private void loadAllQuests() {
        // Critical Quests
        quests.add(new StoryQuest("q1", "First Steps", "Complete Ancient Egypt Stage 1",
                QuestPriority.CRITICAL, "Egypt Stage 1", new Reward().coins(500).unlockPlant("Sunflower")));

        quests.add(new StoryQuest("q2", "Grow Stronger", "Complete Ancient Egypt Stage 2",
                QuestPriority.CRITICAL, "Egypt Stage 2", new Reward().coins(1000).diamonds(5).unlockPlant("Peashooter")));

        // Epic Quests
        quests.add(new EpicQuest("q3", "Zombie Slayer", "Kill 100 Zombies",
                QuestPriority.HIGH, 100, new Reward().diamonds(10).seedPackets("Peashooter", 5)));

        quests.add(new EpicQuest("q4", "Defender", "Plant 50 Plants",
                QuestPriority.HIGH, 50, new Reward().diamonds(15).seedPackets("WallNut", 5)));

        // Daily Quests
        quests.add(new DailyQuest("q5", "Daily Harvest", "Collect 100 Sun",
                100, new Reward().coins(200)));

        quests.add(new DailyQuest("q6", "Daily Slayer", "Kill 20 Zombies",
                20, new Reward().coins(300).diamonds(2)));

        // Repeatable Quests
        quests.add(new RepeatableQuest("q7", "Garden Work", "Plant 10 Plants",
                QuestPriority.LOW, 10, 5, new Reward().coins(150).seedPackets("Random", 2)));
    }

    public Quest getQuest(String id) {
        for (Quest q : quests) {
            if (q.getId().equals(id)) {
                return q;
            }
        }
        return null;
    }

    public List<Quest> getAllQuests() {
        return new ArrayList<>(quests);
    }

    public List<Quest> getQuestsByPriority(QuestPriority priority) {
        List<Quest> result = new ArrayList<>();
        for (Quest q : quests) {
            if (q.getPriority() == priority) {
                result.add(q);
            }
        }
        return result;
    }

    public List<Quest> getQuestsByType(QuestType type) {
        List<Quest> result = new ArrayList<>();
        for (Quest q : quests) {
            if (q.getType() == type) {
                result.add(q);
            }
        }
        return result;
    }
}
