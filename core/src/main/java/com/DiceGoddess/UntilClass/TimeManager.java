
package com.DiceGoddess.UntilClass;

public class TimeManager {

    private float currentTime;
    private float timeMultiplier;

    private int startTime;
    private int deadline;

    public TimeManager(int startTime, int deadline, float timeMultiplier) {
        this.startTime = startTime;
        this.deadline = deadline;
        this.timeMultiplier = timeMultiplier;
        this.currentTime = startTime;
    }

    public void update(float delta) {
        currentTime += delta * timeMultiplier / 60f;
    }

    // jump the clock forward (e.g. a jeepney ride)
    public void addMinutes(float minutes) {
        currentTime += minutes;
    }

    // there are 1440 minutes in a day; day 1 starts at minute 0
    public int getDay() {
        return (int) currentTime / 1440 + 1;
    }

    // hour of the day, 0 to 23
    public int getHour() {
        return (int) currentTime / 60 % 24;
    }

    public int getMinute() {
        return (int) currentTime % 60;
    }

    public boolean isLate() {
        return currentTime >= deadline;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getDeadline() {
        return deadline;
    }

    public float getCurrentTime() {
        return currentTime;
    }
}
