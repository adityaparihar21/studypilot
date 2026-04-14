package com.aismartstudyplanner.model;

import java.time.LocalDate;

public class StudyTask {
    private int taskId;
    private int subjectId;
    private String title;
    private Priority priority;
    private LocalDate deadline;
    private Status status;

    public StudyTask() {
    }

    public StudyTask(int taskId, int subjectId, String title, Priority priority, LocalDate deadline, Status status) {
        this.taskId = taskId;
        this.subjectId = subjectId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
        this.status = status;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return taskId + ". " + title + " [" + priority + "]";
    }
}
