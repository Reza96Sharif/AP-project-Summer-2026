package Ap.Sut.model.quests;

import java.time.LocalDate;

public class DailyQuest extends Quest {

    private LocalDate date;

    public DailyQuest(String id, String name, String description,
                      int target, Reward reward) {
        super(id, name, description, QuestType.DAILY, QuestPriority.MEDIUM, target, reward);
        this.date = LocalDate.now();
    }

    public DailyQuest(String id, String name, String description,
                      int target, QuestPriority priority, Reward reward) {
        super(id, name, description, QuestType.DAILY, priority, target, reward);
        this.date = LocalDate.now();
    }

    public DailyQuest(String id, String name, String description,
                      int target, QuestPriority priority, Reward reward, String variable) {
        super(id, name, description, QuestType.DAILY, priority, target, reward, variable);
        this.date = LocalDate.now();
    }

    @Override
    public void updateProgress() {
        // Daily quests progress based on daily activities
    }

    @Override
    public String getProgressText() {
        return progress + "/" + target + " " + description + " (Daily)";
    }

    public LocalDate getDate() { return date; }
    public boolean isToday() { return date.equals(LocalDate.now()); }
}
