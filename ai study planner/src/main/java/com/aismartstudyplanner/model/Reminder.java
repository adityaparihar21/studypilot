package com.aismartstudyplanner.model;

import java.time.LocalDateTime;

public class Reminder {
    private int reminderId;
    private int taskId;
    private LocalDateTime reminderTime;

    public Reminder() {
    }

    public Reminder(int reminderId, int taskId, LocalDateTime reminderTime) {
        this.reminderId = reminderId;
        this.taskId = taskId;
        this.reminderTime = reminderTime;
    }

    public int getReminderId() {
        return reminderId;
    }

    public void setReminderId(int reminderId) {
        this.reminderId = reminderId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public LocalDateTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalDateTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    @Override
    public String toString() {
        return "Reminder at " + reminderTime;
    }
}
