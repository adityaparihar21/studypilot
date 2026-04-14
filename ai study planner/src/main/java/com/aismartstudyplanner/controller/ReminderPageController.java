package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.model.Status;
import com.aismartstudyplanner.model.StudentUser;
import com.aismartstudyplanner.model.StudyTask;
import com.aismartstudyplanner.model.Subject;
import com.aismartstudyplanner.service.TaskService;
import com.aismartstudyplanner.utils.SessionContext;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReminderPageController {
    @FXML
    private VBox remindersContainer;

    private final TaskService taskService = new TaskService();
    private static ReminderPageController instance;

    @FXML
    private void initialize() {
        instance = this;
        loadReminders();
    }

    public static void refreshRemindersStatic() {
        if (instance != null) {
            instance.refreshReminders();
        }
    }

    public void refreshReminders() {
        loadReminders();
    }

    private void loadReminders() {
        StudentUser currentUser = SessionContext.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        // Get all subjects and tasks for this user
        List<Subject> subjects = taskService.getSubjects(currentUser.getId());
        List<StudyTask> allTasks = taskService.getTasksByUser(currentUser.getId());

        // Clear existing content
        remindersContainer.getChildren().clear();

        if (subjects.isEmpty()) {
            remindersContainer.getChildren().add(createEmptyState());
            return;
        }

        // Group tasks by subject and filter pending ones
        for (Subject subject : subjects) {
            List<StudyTask> pendingTasks = allTasks.stream()
                    .filter(task -> task.getSubjectId() == subject.getSubjectId())
                    .filter(task -> task.getStatus() != Status.DONE)
                    .collect(Collectors.toList());

            if (!pendingTasks.isEmpty()) {
                remindersContainer.getChildren().add(createSubjectSection(subject, pendingTasks));
            }
        }

        // Add empty state if no pending tasks
        if (remindersContainer.getChildren().isEmpty()) {
            remindersContainer.getChildren().add(createEmptyState());
        }
    }

    private VBox createSubjectSection(Subject subject, List<StudyTask> tasks) {
        VBox sectionBox = new VBox();
        sectionBox.setSpacing(12);
        sectionBox.setStyle("-fx-padding: 0 0 24 0");

        // Subject Header
        Label subjectLabel = new Label("📚 " + subject.getSubjectName());
        subjectLabel.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: 700;" +
                "-fx-text-fill: #0d9488;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro Display', 'BlinkMacSystemFont', sans-serif;" +
                "-fx-letter-spacing: 0.3"
        );

        // Count badge
        Label countLabel = new Label(tasks.size() + " task" + (tasks.size() > 1 ? "s" : ""));
        countLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-font-weight: 600;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );

        HBox headerBox = new HBox(12);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.getChildren().addAll(subjectLabel, countLabel);

        sectionBox.getChildren().add(headerBox);

        // Task cards
        VBox tasksBox = new VBox();
        tasksBox.setSpacing(10);
        for (StudyTask task : tasks) {
            tasksBox.getChildren().add(createTaskCard(task));
        }
        sectionBox.getChildren().add(tasksBox);

        return sectionBox;
    }

    private VBox createTaskCard(StudyTask task) {
        VBox cardBox = new VBox();
        cardBox.setStyle(
                "-fx-background-color: #ffffff;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 16;" +
                "-fx-padding: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.06), 8, 0, 0, 4);" +
                "-fx-spacing: 10"
        );

        // Title
        Label titleLabel = new Label(task.getTitle());
        titleLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: 700;" +
                "-fx-text-fill: #1f2937;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', 'Segoe UI', sans-serif;" +
                "-fx-wrap-text: true"
        );

        // Info row (Priority, Status, Deadline)
        HBox infoBox = new HBox();
        infoBox.setSpacing(12);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        // Priority badge
        infoBox.getChildren().add(createPriorityBadge(task.getPriority().toString()));

        // Status badge
        infoBox.getChildren().add(createStatusBadge(task.getStatus().toString()));

        // Deadline
        if (task.getDeadline() != null) {
            HBox deadlineBox = createDeadlineBox(task.getDeadline());
            infoBox.getChildren().add(deadlineBox);
        }

        cardBox.getChildren().addAll(titleLabel, infoBox);

        return cardBox;
    }

    private Label createPriorityBadge(String priority) {
        Label badge = new Label("🎯 " + priority);
        String bgColor = switch (priority) {
            case "HIGH" -> "#fee2e2";
            case "MEDIUM" -> "#fef3c7";
            default -> "#dbeafe";
        };
        String textColor = switch (priority) {
            case "HIGH" -> "#91000e";
            case "MEDIUM" -> "#78350f";
            default -> "#1e40af";
        };
        badge.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 6 12;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: 600;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );
        return badge;
    }

    private Label createStatusBadge(String status) {
        Label badge = new Label("✓ " + status);
        String bgColor = switch (status) {
            case "DONE" -> "#dcfce7";
            case "PENDING" -> "#f3e8ff";
            default -> "#f0f4f8";
        };
        String textColor = switch (status) {
            case "DONE" -> "#166534";
            case "PENDING" -> "#5b21b6";
            default -> "#334155";
        };
        badge.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 6 12;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: 600;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );
        return badge;
    }

    private HBox createDeadlineBox(LocalDate deadline) {
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER_LEFT);
        box.setSpacing(6);

        String daysText = getDaysUntilDeadline(deadline);
        String daysColor = getDaysColor(deadline);
        String textColor = getDeadlineTextColor(deadline);

        Label deadlineLabel = new Label("📅 " + deadline + " (" + daysText + ")");
        deadlineLabel.setStyle(
                "-fx-background-color: " + daysColor + ";" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 8 14;" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: 700;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );

        box.getChildren().add(deadlineLabel);
        return box;
    }

    private String getDeadlineTextColor(LocalDate deadline) {
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (daysUntil < 0) {
            return "#7f1d1d";
        } else if (daysUntil <= 2) {
            return "#92400e";
        } else {
            return "#065f46";
        }
    }

    private String getDaysUntilDeadline(LocalDate deadline) {
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (daysUntil < 0) {
            return "OVERDUE";
        } else if (daysUntil == 0) {
            return "Today";
        } else if (daysUntil == 1) {
            return "Tomorrow";
        } else {
            return daysUntil + " days";
        }
    }

    private String getDaysColor(LocalDate deadline) {
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
        if (daysUntil < 0) {
            return "#fee2e2";
        } else if (daysUntil <= 2) {
            return "#fef3c7";
        } else {
            return "#d1fae5";
        }
    }

    private VBox createEmptyState() {
        VBox emptyBox = new VBox();
        emptyBox.setAlignment(Pos.CENTER);
        emptyBox.setSpacing(16);
        emptyBox.setStyle("-fx-padding: 60");

        Label emoticonLabel = new Label("🎉");
        emoticonLabel.setStyle("-fx-font-size: 48px");

        Label titleLabel = new Label("All Caught Up!");
        titleLabel.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: 700;" +
                "-fx-text-fill: #0d9488;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro Display', sans-serif"
        );

        Label messageLabel = new Label("No pending assignments. Great job staying on top of your studies!");
        messageLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748b;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif;" +
                "-fx-text-alignment: center"
        );
        messageLabel.setWrapText(true);

        emptyBox.getChildren().addAll(emoticonLabel, titleLabel, messageLabel);
        return emptyBox;
    }
}
