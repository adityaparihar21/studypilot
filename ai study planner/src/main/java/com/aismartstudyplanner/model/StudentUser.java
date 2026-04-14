package com.aismartstudyplanner.model;

public class StudentUser extends User {
    private int points;
    private int streak;

    public StudentUser() {
    }

    public StudentUser(int id, String name, String email, String passwordHash, int points, int streak) {
        super(id, name, email, passwordHash);
        this.points = points;
        this.streak = streak;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getStreak() {
        return streak;
    }

    public void setStreak(int streak) {
        this.streak = streak;
    }

    public void awardPoints(int amount) {
        this.points += amount;
    }

    public void updateStreak(int currentStreak) {
        this.streak = currentStreak;
    }
}
