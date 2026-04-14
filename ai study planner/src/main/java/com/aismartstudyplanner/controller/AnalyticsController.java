package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.model.StudentUser;
import com.aismartstudyplanner.model.StudyTask;
import com.aismartstudyplanner.service.TaskService;
import com.aismartstudyplanner.utils.SessionContext;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class AnalyticsController {
    @FXML
    private Canvas progressChart;
    @FXML
    private Label completionRateLabel;
    @FXML
    private Label averageTimeLabel;
    @FXML
    private Label studyStreakLabel;
    @FXML
    private Label mentalWellnessLabel;
    @FXML
    private VBox suggestionsBox;
    @FXML
    private HBox toolsContainer;

    private final TaskService taskService = new TaskService();
    private static AnalyticsController instance;

    @FXML
    private void initialize() {
        instance = this;
        try {
            if (completionRateLabel != null) loadAnalytics();
            if (mentalWellnessLabel != null) displayMentalWellness();
            if (suggestionsBox != null) displayAISuggestions();
            if (toolsContainer != null) displayProductiveTools();
        } catch (Exception e) {
            System.err.println("Error initializing Analytics: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void refreshAnalyticsStatic() {
        if (instance != null) {
            instance.refreshAnalytics();
        }
    }

    public void refreshAnalytics() {
        try {
            if (completionRateLabel != null) loadAnalytics();
            if (mentalWellnessLabel != null) displayMentalWellness();
            if (suggestionsBox != null) displayAISuggestions();
            if (toolsContainer != null) displayProductiveTools();
        } catch (Exception e) {
            System.err.println("Error refreshing analytics: " + e.getMessage());
        }
    }

    private void loadAnalytics() {
        try {
            StudentUser currentUser = SessionContext.getCurrentUser();
            if (currentUser == null) {
                if (completionRateLabel != null) completionRateLabel.setText("0 / 0 (0%)");
                if (studyStreakLabel != null) studyStreakLabel.setText("0 days");
                if (averageTimeLabel != null) averageTimeLabel.setText("~0 hrs/day");
                return;
            }

            List<StudyTask> tasks = taskService.getTasksByUser(currentUser.getId());
            Map<String, Integer> stats = taskService.calculateProgress(currentUser.getId());

            int completed = stats.getOrDefault("completed", 0);
            int total = tasks.size();
            int percent = stats.getOrDefault("percent", 0);

            if (completionRateLabel != null) completionRateLabel.setText(completed + " / " + total + " (" + percent + "%)");
            if (studyStreakLabel != null) studyStreakLabel.setText(currentUser.getStreak() + " days");
            if (averageTimeLabel != null) averageTimeLabel.setText("~2.5 hrs/day");

            drawProgressChart(percent);
        } catch (Exception e) {
            System.err.println("Error loading analytics: " + e.getMessage());
            if (completionRateLabel != null) completionRateLabel.setText("0 / 0 (0%)");
            if (studyStreakLabel != null) studyStreakLabel.setText("0 days");
        }
    }

    private void drawProgressChart(int percentage) {
        try {
            if (progressChart == null) return;
            
            GraphicsContext gc = progressChart.getGraphicsContext2D();
            if (gc == null) return;
            
            double width = progressChart.getWidth();
            double height = progressChart.getHeight();
            
            // Validate canvas dimensions
            if (width <= 0 || height <= 0) {
                System.err.println("Canvas dimensions invalid: width=" + width + ", height=" + height);
                return;
            }

            // Clear canvas
            gc.setFill(Color.color(0.95, 0.97, 0.98));
            gc.fillRect(0, 0, width, height);

            // Draw background bar
            gc.setFill(Color.color(0.85, 0.9, 0.92));
            gc.fillRoundRect(40, 80, width - 80, 40, 10, 10);

            // Draw progress bar
            double progressWidth = (width - 80) * (percentage / 100.0);
            gc.setFill(Color.color(0.05, 0.6, 0.53));
            gc.fillRoundRect(40, 80, progressWidth, 40, 10, 10);

            // Draw text
            gc.setFill(Color.color(0.12, 0.18, 0.3));
            gc.setFont(new javafx.scene.text.Font("San Francisco Pro", 14));
            gc.fillText("Weekly Progress: " + percentage + "%", 50, 30);
            gc.fillText(percentage + "%", width / 2 - 15, 115);
        } catch (Exception e) {
            System.err.println("Error drawing progress chart: " + e.getMessage());
        }
    }

    private void displayMentalWellness() {
        try {
            if (mentalWellnessLabel == null) return;
            
            StudentUser user = SessionContext.getCurrentUser();
            int streak = user != null ? user.getStreak() : 0;

            String wellness;
            if (streak >= 10) {
                wellness = "🌟 Excellent - Keep it up! You're crushing your goals.";
            } else if (streak >= 5) {
                wellness = "😊 Good - You're doing great! Take breaks when needed.";
            } else if (streak >= 1) {
                wellness = "💪 Fair - You're making progress. Don't give up!";
            } else {
                wellness = "🤗 Starting Fresh - Every journey begins with a single step.";
            }

            mentalWellnessLabel.setText(wellness);
            mentalWellnessLabel.setStyle(
                    "-fx-font-size: 14px;" +
                    "-fx-text-fill: #0d9488;" +
                    "-fx-font-weight: 600;" +
                    "-fx-wrap-text: true;" +
                    "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
            );
        } catch (Exception e) {
            System.err.println("Error displaying mental wellness: " + e.getMessage());
            if (mentalWellnessLabel != null) mentalWellnessLabel.setText("🤗 Welcome to StudyPilot!");
        }
    }

    private void displayAISuggestions() {
        try {
            if (suggestionsBox == null) return;
            
            StudentUser currentUser = SessionContext.getCurrentUser();
            suggestionsBox.getChildren().clear();
            
            if (currentUser == null) {
                Label label = createSuggestionLabel("Start by creating tasks and setting goals!");
                suggestionsBox.getChildren().add(label);
                return;
            }

            List<StudyTask> tasks = taskService.getTasksByUser(currentUser.getId());
            String[] suggestions = generateAISuggestions(tasks, currentUser.getStreak());

            for (String suggestion : suggestions) {
                Label suggestionLabel = createSuggestionLabel(suggestion);
                suggestionsBox.getChildren().add(suggestionLabel);
            }
        } catch (Exception e) {
            System.err.println("Error displaying suggestions: " + e.getMessage());
            if (suggestionsBox != null) {
                suggestionsBox.getChildren().clear();
                Label label = createSuggestionLabel("Start your study journey today!");
                suggestionsBox.getChildren().add(label);
            }
        }
    }

    private Label createSuggestionLabel(String text) {
        Label suggestionLabel = new Label("💡 " + text);
        suggestionLabel.setStyle(
                "-fx-background-color: #f0f8f7;" +
                "-fx-background-radius: 12;" +
                "-fx-padding: 12 16;" +
                "-fx-text-fill: #1f2937;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: 500;" +
                "-fx-wrap-text: true;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );
        return suggestionLabel;
    }

    private String[] generateAISuggestions(List<StudyTask> tasks, int streak) {
        if (tasks.isEmpty()) {
            return new String[]{
                    "Start by creating your first task!",
                    "Set realistic deadlines for better time management."
            };
        }

        if (streak >= 7) {
            return new String[]{
                    "Amazing consistency! Consider tackling harder subjects next.",
                    "Your focus is improving. Try 90-minute study sessions.",
                    "Maintain this streak! You're building strong habits."
            };
        }

        if (tasks.size() > 5) {
            return new String[]{
                    "You have many tasks. Prioritize high-impact ones first.",
                    "Break larger tasks into smaller, manageable chunks.",
                    "Focus on 3 key tasks daily, not all of them."
            };
        }

        return new String[]{
                "Good balance! Continue at this pace.",
                "Try the Pomodoro technique for better focus.",
                "Schedule review sessions before deadlines."
        };
    }

    private void displayProductiveTools() {
        try {
            if (toolsContainer == null) return;
            
            toolsContainer.getChildren().clear();

            // Pomodoro Timer
            VBox pomodoroBox = createToolCard(
                    "⏱️ Pomodoro Timer",
                    "25 min focused study\n5 min break",
                    "#fee2e2"
            );
            toolsContainer.getChildren().add(pomodoroBox);

            // Study Streak
            StudentUser user = SessionContext.getCurrentUser();
            int streakDays = user != null ? user.getStreak() : 0;
            VBox streakBox = createToolCard(
                    "🔥 Study Streak",
                    streakDays + " days\nKeep it going!",
                    "#fef3c7"
            );
            toolsContainer.getChildren().add(streakBox);

            // Assignment Report
            VBox reportBox = createToolCard(
                    "📊 Assignment Report",
                    "View submitted tasks\nTrack completion",
                    "#d1fae5"
            );
            toolsContainer.getChildren().add(reportBox);
        } catch (Exception e) {
            System.err.println("Error displaying tools: " + e.getMessage());
        }
    }

    private VBox createToolCard(String title, String description, String bgColor) {
        VBox card = new VBox();
        card.setSpacing(8);
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                "-fx-background-radius: 16;" +
                "-fx-padding: 16;" +
                "-fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.06), 8, 0, 0, 4);" +
                "-fx-border-color: #e2e8f0;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 16"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: 700;" +
                "-fx-text-fill: #1f2937;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );

        Label descLabel = new Label(description);
        descLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #64748b;" +
                "-fx-font-weight: 500;" +
                "-fx-wrap-text: true;" +
                "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif"
        );

        card.getChildren().addAll(titleLabel, descLabel);
        return card;
    }
}
