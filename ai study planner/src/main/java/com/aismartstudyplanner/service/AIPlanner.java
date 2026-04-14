package com.aismartstudyplanner.service;

import com.aismartstudyplanner.model.Priority;
import com.aismartstudyplanner.model.ScheduleEntry;
import com.aismartstudyplanner.model.Status;
import com.aismartstudyplanner.model.StudyTask;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AIPlanner {
    private final TaskService taskService;

    public AIPlanner(TaskService taskService) {
        this.taskService = taskService;
    }

    public List<ScheduleEntry> generateSmartSchedule(int userId, int daysAhead) {
        List<StudyTask> tasks = taskService.getTasksByUser(userId).stream()
                .filter(task -> task.getStatus() == Status.PENDING)
                .sorted(Comparator.comparing(StudyTask::getDeadline, Comparator.nullsLast(LocalDate::compareTo))
                        .thenComparing(task -> task.getPriority(), Comparator.comparingInt(AIPlanner::priorityValue)))
                .collect(Collectors.toList());

        List<String> timeSlots = List.of("08:00 - 09:30", "10:00 - 11:30", "14:00 - 15:30", "16:00 - 17:30");
        List<ScheduleEntry> schedule = new ArrayList<>();
        LocalDate date = LocalDate.now();

        int slotIndex = 0;
        for (StudyTask task : tasks) {
            LocalDate targetDate = task.getDeadline() != null && task.getDeadline().isBefore(date) ? date : date;
            String timeSlot = timeSlots.get(slotIndex % timeSlots.size());
            schedule.add(new ScheduleEntry(0, task.getTaskId(), targetDate.plusDays(slotIndex / timeSlots.size()), timeSlot));
            slotIndex++;
        }
        return schedule;
    }

    public List<String> buildSuggestions(int userId) {
        List<StudyTask> tasks = taskService.getTasksByUser(userId);
        List<String> suggestions = new ArrayList<>();

        long overdueCount = tasks.stream()
                .filter(task -> task.getStatus() == Status.PENDING && task.getDeadline() != null && task.getDeadline().isBefore(LocalDate.now()))
                .count();
        long highPriorityPending = tasks.stream()
                .filter(task -> task.getStatus() == Status.PENDING && task.getPriority() == Priority.HIGH)
                .count();
        long completedCount = tasks.stream()
                .filter(task -> task.getStatus() == Status.DONE)
                .count();

        // Anime/Show motivational quotes
        String[] motivationalQuotes = {
                "🎌 \"All we have to decide is what to do with the time that is given us.\" - Gandalf, LOTR",
                "💪 \"If I'm up, I owe it to the effort of climbing that up pile of shit.\" - Deku, My Hero Academia",
                "⚡ \"Don't give up, Hajime!\" - Hinata, Haikyuu!!",
                "🔥 \"Shoot for the moon. Even if you miss, you'll land among the stars.\" - Norman, The Promised Neverland",
                "✨ \"Your only limit is your soul.\" - Soul, Soul Eater",
                "🌟 \"Dreams don't die easily in my hands.\" - Ichigo, Bleach",
                "🎯 \"One piece is real!\" - Luffy, One Piece",
                "💎 \"Hard work is worthless for those that don't believe in themselves.\" - Might Guy, Naruto",
                "🚀 \"I'll be king of the pirates!\" - Monkey D Luffy, One Piece",
                "💥 \"I'm gonna be the strongest!\" - Tanjiro, Demon Slayer",
                "🌊 \"The will of D shall never die!\" - Gol D. Roger, One Piece",
                "🎪 \"Even if society says you're not good enough, your effort is never wasted.\" - Tanjiro Kamado",
                "⭐ \"Everyone has times when they feel like they're worthless.\" - Mob, Mob Psycho 100",
                "🎭 \"Your hard work will be rewarded.\" - Might Guy, Naruto",
                "🏆 \"I'm the one who's gonna be King of the Pirates!\" - Luffy, One Piece",
                "🦇 \"Why do we fall? So we can learn to pick ourselves up.\" - Batman Begins",
                "🥊 \"It's not about how hard you hit. It's about how hard you can get hit and keep moving forward.\" - Rocky Balboa",
                "💪 \"Hard work is worthless for those that don't believe in themselves.\" - Naruto",
                "⛵ \"If you don't take risks, you can't create a future.\" - One Piece",
                "🗡️ \"Whatever you lose, you'll find it again. But what you throw away, you'll never get back.\" - Kenshin Himura",
                "⚗️ \"A lesson without pain is meaningless.\" - Fullmetal Alchemist: Brotherhood",
                "🌅 \"The moment you think of giving up, think of the reason why you held on so long.\" - Naruto"
        };

        if (overdueCount > 0) {
            suggestions.add("⚠️ You have " + overdueCount + " overdue task(s)! \"Never give up!\" - Naruto. Let's catch up now!");
        }
        if (highPriorityPending > 0) {
            String[] priorityQuotes = {
                    "🔥 High-priority tasks waiting! \"Plus Ultra!\" - All Might, BNHA",
                    "⚡ Focus on what matters most! \"The only limit is yourself\" - Saitama, One Punch Man",
                    "💫 Tackle the hard stuff first! \"Greater good requires greater sacrifice\" - Edward Elric, FMA"
            };
            suggestions.add(priorityQuotes[(int)(System.currentTimeMillis() % priorityQuotes.length)]);
        }
        long pendingCount = tasks.stream()
                .filter(task -> task.getStatus() == Status.PENDING)
                .count();

        if (pendingCount > 0 && pendingCount <= 3) {
            suggestions.add("✅ Almost there! " + pendingCount + " task(s) left. \"Keep moving forward!\" - Attack on Titan");
        } else if (pendingCount > 3) {
            suggestions.add("📚 You've got " + pendingCount + " tasks. Break them down step by step. \"One step at a time.\" - All Might");
        }

        if (tasks.stream().noneMatch(task -> task.getStatus() == Status.PENDING)) {
            String[] completionQuotes = {
                    "🎉 All tasks complete! \"You did great!\" - Iroh, Avatar",
                    "🌟 Perfect! \"The success of your life is determined by how you spend your time.\" - Sensei",
                    "✨ Excellent work! \"Your effort will never betray you.\" - Rock Lee, Naruto"
            };
            suggestions.add(completionQuotes[(int)(System.currentTimeMillis() % completionQuotes.length)]);
        }

        if (completedCount > 0 && completedCount % 5 == 0) {
            suggestions.add("🏅 " + completedCount + " tasks completed! You're a champion! \"I'm fired up!\" - Tanjiro");
        }

        if (suggestions.isEmpty()) {
            suggestions.add(motivationalQuotes[(int)(System.currentTimeMillis() % motivationalQuotes.length)]);
        }

        return suggestions;
    }

    private static int priorityValue(Priority priority) {
        return switch (priority) {
            case HIGH -> 0;
            case MEDIUM -> 1;
            case LOW -> 2;
        };
    }

    public List<StudyTask> getOverdueTasks(int userId) {
        return taskService.getTasksByUser(userId).stream()
                .filter(task -> task.getStatus() == Status.PENDING && task.getDeadline() != null && task.getDeadline().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(StudyTask::getDeadline)
                        .thenComparing(task -> task.getPriority(), Comparator.comparingInt(AIPlanner::priorityValue)))
                .collect(Collectors.toList());
    }

    public String calculateUrgencyLabel(StudyTask task) {
        if (task.getDeadline() == null) return "No deadline";
        LocalDate now = LocalDate.now();
        if (task.getDeadline().isBefore(now)) {
            long daysPassed = java.time.temporal.ChronoUnit.DAYS.between(task.getDeadline(), now);
            return daysPassed + " day(s) overdue!";
        }
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, task.getDeadline());
        if (daysLeft == 0) return "Due today";
        if (daysLeft <= 3) return "Due in " + daysLeft + " day(s) - URGENT";
        return "Due in " + daysLeft + " day(s)";
    }
}
