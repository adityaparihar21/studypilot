package com.aismartstudyplanner.model;

import java.time.LocalDate;

public class ScheduleEntry {
    private int scheduleId;
    private int taskId;
    private LocalDate date;
    private String timeSlot;

    public ScheduleEntry() {
    }

    public ScheduleEntry(int scheduleId, int taskId, LocalDate date, String timeSlot) {
        this.scheduleId = scheduleId;
        this.taskId = taskId;
        this.date = date;
        this.timeSlot = timeSlot;
    }

    public int getScheduleId() {
        return scheduleId;
    }

    public void setScheduleId(int scheduleId) {
        this.scheduleId = scheduleId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    @Override
    public String toString() {
        return date + " - " + timeSlot;
    }
}
