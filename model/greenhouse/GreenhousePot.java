package Ap.Sut.model.greenhouse;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class GreenhousePot implements Serializable {
    private static final long serialVersionUID = 1L;

    private int row;
    private int col;
    private boolean unlocked;
    private String plantName;
    private LocalDateTime plantTime;
    private int growDurationHours;
    private boolean readyToHarvest;

    public GreenhousePot() {}

    public GreenhousePot(int row, int col) {
        this.row = row;
        this.col = col;
        this.unlocked = (row == 0); // ردیف اول از ابتدا باز است
        this.plantName = null;
        this.plantTime = null;
        this.growDurationHours = 0;
        this.readyToHarvest = false;
    }

    public boolean isEmpty() {
        return unlocked && plantName == null && !readyToHarvest;
    }

    public boolean isGrowing() {
        return unlocked && plantName != null && !readyToHarvest;
    }

    public boolean isReady() {
        return unlocked && readyToHarvest;
    }

    public void checkGrowthStatus() {
        if (isGrowing() && plantTime != null) {
            long minutesPassed = ChronoUnit.MINUTES.between(plantTime, LocalDateTime.now());
            if (minutesPassed >= (growDurationHours * 60L)) {
                this.readyToHarvest = true;
                this.plantTime = null;
            }
        }
    }

    public long getRemainingMinutes() {
        if (plantTime == null || readyToHarvest) return 0;
        long minutesPassed = ChronoUnit.MINUTES.between(plantTime, LocalDateTime.now());
        long remaining = (growDurationHours * 60L) - minutesPassed;
        return Math.max(0, remaining);
    }

    public int getSpeedUpDiamondCost() {
        if (!isGrowing()) return 0;
        long remMinutes = getRemainingMinutes();
        if (remMinutes <= 0) return 0;
        return (int) Math.ceil(remMinutes / 60.0);
    }
    public long getRemainingSeconds() {
        if (plantTime == null || readyToHarvest) return 0;
        long secondsPassed = ChronoUnit.SECONDS.between(plantTime, LocalDateTime.now());
        long totalSeconds = growDurationHours * 3600L;
        long remaining = totalSeconds - secondsPassed;
        return Math.max(0, remaining);
    }
    public String getTimeRemainingText() {
        long totalSecs = getRemainingSeconds();
        if (totalSecs <= 0) return "Ready!";

        long hours = totalSecs / 3600;
        long minutes = (totalSecs % 3600) / 60;
        long seconds = totalSecs % 60;

        return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }

    // Getters & Setters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean isUnlocked() { return unlocked; }
    public void setUnlocked(boolean unlocked) { this.unlocked = unlocked; }
    public String getPlantName() { return plantName; }
    public void setPlantName(String plantName) { this.plantName = plantName; }
    public LocalDateTime getPlantTime() { return plantTime; }
    public void setPlantTime(LocalDateTime plantTime) { this.plantTime = plantTime; }
    public int getGrowDurationHours() { return growDurationHours; }
    public void setGrowDurationHours(int growDurationHours) { this.growDurationHours = growDurationHours; }
    public boolean isReadyToHarvest() { return readyToHarvest; }
    public void setReadyToHarvest(boolean readyToHarvest) { this.readyToHarvest = readyToHarvest; }
}
