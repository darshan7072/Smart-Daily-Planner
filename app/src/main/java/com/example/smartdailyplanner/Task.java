package com.example.smartdailyplanner;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "task_table")
public class Task {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String description;
    private int priority; // 1=High, 2=Med, 3=Low
    private boolean isCompleted;

    // Feature: Store the exact time the task was marked as finished
    private long completionTime;

    // NEW Feature: Reminders
    private long reminderTime; // Stores the timestamp for the notification
    private boolean isReminderSet; // Tracks if the user enabled an alarm

    public Task(String title, String description, int priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.isCompleted = false;
        this.completionTime = 0;
        this.reminderTime = 0; // Default: no reminder
        this.isReminderSet = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getCompletionTime() { return completionTime; }
    public void setCompletionTime(long completionTime) { this.completionTime = completionTime; }

    // NEW Getters and Setters for Reminders
    public long getReminderTime() { return reminderTime; }
    public void setReminderTime(long reminderTime) { this.reminderTime = reminderTime; }

    public boolean isReminderSet() { return isReminderSet; }
    public void setReminderSet(boolean reminderSet) { isReminderSet = reminderSet; }
}