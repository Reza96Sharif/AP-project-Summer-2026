package Ap.Sut.model.quests;

public class RepeatableQuest extends Quest {

    private int repeatCount;
    private int maxRepeats;

    public RepeatableQuest(String id, String name, String description,
                           QuestPriority priority, int target, int maxRepeats, Reward reward) {
        super(id, name, description, QuestType.REPEATABLE, priority, target, reward);
        this.repeatCount = 0;
        this.maxRepeats = maxRepeats;
    }

    public RepeatableQuest(String id, String name, String description,
                           QuestPriority priority, int target, int maxRepeats,
                           Reward reward, String variable) {
        super(id, name, description, QuestType.REPEATABLE, priority, target, reward, variable);
        this.repeatCount = 0;
        this.maxRepeats = maxRepeats;
    }

    @Override
    public void updateProgress() {
        // Repeatable quests can be completed multiple times
    }

    @Override
    public String getProgressText() {
        return progress + "/" + target + " " + description + " (Repeat " + repeatCount + "/" + maxRepeats + ")";
    }

    public void reset() {
        if (repeatCount < maxRepeats) {
            this.progress = 0;
            this.isCompleted = false;
            this.isClaimed = false;
            repeatCount++;
        }
    }

    public int getRepeatCount() { return repeatCount; }
    public int getMaxRepeats() { return maxRepeats; }
}
