package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.model.Priority;
import com.aismartstudyplanner.model.Reminder;
import com.aismartstudyplanner.model.ScheduleEntry;
import com.aismartstudyplanner.model.Status;
import com.aismartstudyplanner.model.StudentUser;
import com.aismartstudyplanner.model.StudyTask;
import com.aismartstudyplanner.model.Subject;
import com.aismartstudyplanner.service.AIPlanner;
import com.aismartstudyplanner.service.ReminderService;
import com.aismartstudyplanner.service.ScheduleService;
import com.aismartstudyplanner.service.TaskService;
import com.aismartstudyplanner.service.UserService;
import com.aismartstudyplanner.utils.UserPreferences;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import java.util.Map;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import javafx.util.Duration;

public class DashboardController {
    @FXML
    private Label pointsLabel;
    @FXML
    private Label streakLabel;
    @FXML
    private Label completedLabel;
    @FXML
    private Label pendingLabel;
    @FXML
    private Label progressPercentLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label completedLabel2;
    @FXML
    private Label pendingLabel2;
    @FXML
    private Label progressPercentLabel2;
    @FXML
    private ProgressBar progressBar2;
    @FXML
    private ListView<Subject> subjectListView;
    @FXML
    private ListView<StudyTask> taskListView;
    @FXML
    private ListView<String> suggestionListView;
    @FXML
    private Label quoteLabel;
    @FXML
    private VBox remindersBox;
    @FXML
    private TextField subjectNameField;
    @FXML
    private TextField taskTitleField;
    @FXML
    private DatePicker taskDeadlinePicker;
    @FXML
    private ChoiceBox<Priority> priorityChoiceBox;
    @FXML
    private ChoiceBox<Status> statusChoiceBox;
    @FXML
    private TextField reminderTaskIdField;
    @FXML
    private DatePicker reminderDatePicker;
    @FXML
    private TextField reminderTimeField;
    @FXML
    private Label notificationLabel;
    @FXML
    private CheckBox darkModeToggle;
    @FXML
    private Label profileNameLabel;
    @FXML
    private Label profileEmailLabel;
    @FXML
    private Label profileTasksLabel;
    @FXML
    private Label digitalClockLabel;
    @FXML
    private AnchorPane remindersRoot;
    @FXML
    private Tab remindersTabPane;
    @FXML
    private Tab analyticsTabPane;

    private ReminderPageController remindersController;

    private final TaskService taskService = new TaskService();
    private final UserService userService = new UserService();
    private final ReminderService reminderService = new ReminderService();
    private final ScheduleService scheduleService = new ScheduleService(taskService);
    private final AIPlanner aiPlanner = new AIPlanner(taskService);
    private Timeline quoteTimeline;

    @FXML
    private void initialize() {
        try {
            Subject emptySubject = new Subject(0, 0, "All Subjects");
            subjectListView.setItems(FXCollections.observableArrayList(emptySubject));
            subjectListView.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> refreshTasks());
            priorityChoiceBox.setItems(FXCollections.observableArrayList(Priority.values()));
            statusChoiceBox.setItems(FXCollections.observableArrayList(Status.values()));
            priorityChoiceBox.getSelectionModel().select(Priority.MEDIUM);
            statusChoiceBox.getSelectionModel().select(Status.PENDING);
            
            // Set up listener for Reminders tab selection to refresh data
            if (remindersTabPane != null) {
                remindersTabPane.selectedProperty().addListener((obs, old, newVal) -> {
                    if (newVal) {
                        ReminderPageController.refreshRemindersStatic();
                    }
                });
            }

            // Set up listener for Analytics tab selection to refresh data
            if (analyticsTabPane != null) {
                analyticsTabPane.selectedProperty().addListener((obs, old, newVal) -> {
                    if (newVal) {
                        AnalyticsController.refreshAnalyticsStatic();
                    }
                });
            }
            
            // Initialize digital clock
            startDigitalClock();
            
            refreshDashboard();
        } catch (Exception e) {
            System.err.println("Error initializing Dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void startDigitalClock() {
        try {
            if (digitalClockLabel == null) return;
            
            Timeline clockTimeline = new Timeline(
                new KeyFrame(Duration.millis(1000), event -> {
                    LocalDateTime now = LocalDateTime.now();
                    String timeFormat = String.format("%02d:%02d:%02d",
                            now.getHour(), now.getMinute(), now.getSecond());
                    if (digitalClockLabel != null) {
                        digitalClockLabel.setText(timeFormat);
                    }
                })
            );
            clockTimeline.setCycleCount(Timeline.INDEFINITE);
            clockTimeline.play();
        } catch (Exception e) {
            System.err.println("Error starting digital clock: " + e.getMessage());
        }
    }

    @FXML
    private void refreshDashboard() {
        try {
            StudentUser user = SessionContext.getCurrentUser();
            if (user == null) {
                return;
            }
            
            // Add sample data if this is the user's first time
            List<Subject> existingSubjects = taskService.getSubjects(user.getId());
            if (existingSubjects.isEmpty()) {
                addSampleData(user);
            }
            
            if (pointsLabel != null) pointsLabel.setText(String.valueOf(user.getPoints()));
            if (streakLabel != null) streakLabel.setText(String.valueOf(user.getStreak()));

            // Load profile information
            loadProfile();
            loadSubjects();
            refreshTasks();
            refreshProgress();
            refreshSuggestions();
            refreshReminders();
            checkAndDisplayOverdueWarning();
        } catch (Exception e) {
            System.err.println("Error refreshing dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void checkAndDisplayOverdueWarning() {
        StudentUser user = SessionContext.getCurrentUser();
        if (user == null) return;
        int overdueCount = taskService.getOverdueTaskCount(user.getId());
        if (overdueCount > 0) {
            notificationLabel.setText("⚠️ YOU HAVE " + overdueCount + " OVERDUE TASK(S)! TAKE ACTION NOW.");
            notificationLabel.setStyle("-fx-text-fill: #ff0000; -fx-font-size: 14px; -fx-font-weight: bold;");
        }
    }

    private void loadProfile() {
        StudentUser user = SessionContext.getCurrentUser();
        if (user == null) return;
        
        profileNameLabel.setText(user.getName() != null ? user.getName() : "User");
        profileEmailLabel.setText(user.getEmail() != null ? user.getEmail() : "No email");
        
        List<StudyTask> allTasks = taskService.getTasksByUser(user.getId());
        profileTasksLabel.setText(String.valueOf(allTasks.size()));
    }

    private void loadSubjects() {
        StudentUser user = SessionContext.getCurrentUser();
        List<Subject> subjects = taskService.getSubjects(user.getId());
        Subject allSubjects = new Subject(0, user.getId(), "All Subjects");
        subjects.add(0, allSubjects);
        subjectListView.setItems(FXCollections.observableArrayList(subjects));
        if (subjectListView.getSelectionModel().getSelectedItem() == null) {
            subjectListView.getSelectionModel().selectFirst();
        }
    }

    private void refreshTasks() {
        StudentUser user = SessionContext.getCurrentUser();
        if (user == null) {
            return;
        }
        Subject selectedSubject = subjectListView.getSelectionModel().getSelectedItem();
        List<StudyTask> tasks = taskService.getTasksByUser(user.getId());
        if (selectedSubject != null && selectedSubject.getSubjectId() != 0) {
            tasks.removeIf(task -> selectedSubject.getSubjectId() != task.getSubjectId());
        }
        taskListView.setItems(FXCollections.observableArrayList(tasks));
    }

    private void refreshProgress() {
        StudentUser user = SessionContext.getCurrentUser();
        Map<String, Integer> stats = taskService.calculateProgress(user.getId());
        String completed = String.valueOf(stats.getOrDefault("completed", 0));
        String pending = String.valueOf(stats.getOrDefault("pending", 0));
        int percent = stats.getOrDefault("percent", 0);
        completedLabel.setText(completed);
        pendingLabel.setText(pending);
        progressPercentLabel.setText(percent + "%");
        progressBar.setProgress(percent / 100.0);
        if (completedLabel2 != null) {
            completedLabel2.setText(completed);
        }
        if (pendingLabel2 != null) {
            pendingLabel2.setText(pending);
        }
        if (progressPercentLabel2 != null) {
            progressPercentLabel2.setText(percent + "%");
        }
        if (progressBar2 != null) {
            progressBar2.setProgress(percent / 100.0);
        }
    }

    private void refreshSuggestions() {
        StudentUser user = SessionContext.getCurrentUser();
        List<String> suggestions = aiPlanner.buildSuggestions(user.getId());
        if (suggestionListView != null) {
            suggestionListView.setItems(FXCollections.observableArrayList(suggestions));
        }
        
        // Start quote rotation at the bottom
        startQuoteRotation(suggestions);
    }

    private void startQuoteRotation(List<String> quotes) {
        if (quotes.isEmpty() || quoteLabel == null) {
            return;
        }

        // Stop any existing timeline
        if (quoteTimeline != null) {
            quoteTimeline.stop();
        }

        quoteTimeline = new Timeline();
        quoteTimeline.setCycleCount(Timeline.INDEFINITE);

        int quoteIndex = 0;
        long delayMs = 0;

        for (String quote : quotes) {
            final int currentIndex = quoteIndex;
            final long currentDelay = delayMs;

            // Fade in (0.3 seconds)
            quoteTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(currentDelay), event -> {
                quoteLabel.setText(quote);
                quoteLabel.setStyle("-fx-opacity: 0;");
                PauseTransition fadeIn = new PauseTransition(Duration.millis(300));
                fadeIn.setOnFinished(e -> quoteLabel.setStyle("-fx-opacity: 1;"));
                fadeIn.play();
            }));

            // Display (5 seconds)
            delayMs += 300; // fade in time
            quoteTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(delayMs)));

            // Fade out (0.3 seconds)
            delayMs += 5000; // display time
            quoteTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(delayMs), event -> {
                PauseTransition fadeOut = new PauseTransition(Duration.millis(300));
                fadeOut.setOnFinished(e -> quoteLabel.setStyle("-fx-opacity: 0;"));
                fadeOut.play();
            }));

            // Gap (1 second)
            delayMs += 300; // fade out time
            delayMs += 1000; // gap between quotes

            quoteIndex++;
        }

        quoteTimeline.play();
    }

    private void refreshReminders() {
        StudentUser user = SessionContext.getCurrentUser();
        remindersBox.getChildren().clear();
        List<Reminder> reminders = reminderService.getRemindersByUser(user.getId());
        for (Reminder reminder : reminders) {
            Label reminderLabel = new Label("Task #" + reminder.getTaskId() + " at " + reminder.getReminderTime());
            reminderLabel.getStyleClass().add("card-label");
            remindersBox.getChildren().add(reminderLabel);
        }
        if (reminders.isEmpty()) {
            Label empty = new Label("No active reminders. Add one to stay on track.");
            empty.getStyleClass().add("small-secondary");
            remindersBox.getChildren().add(empty);
        }
    }

    @FXML
    private void addSubject() {
        StudentUser user = SessionContext.getCurrentUser();
        String name = subjectNameField.getText().trim();
        if (name.isEmpty()) {
            notificationLabel.setText("Subject name cannot be empty.");
            return;
        }
        boolean created = taskService.addSubject(new Subject(0, user.getId(), name));
        if (created) {
            subjectNameField.clear();
            loadSubjects();
            notificationLabel.setText("Subject added successfully.");
        } else {
            notificationLabel.setText("Failed to add subject.");
        }
    }

    @FXML
    private void addTask() {
        Subject selectedSubject = subjectListView.getSelectionModel().getSelectedItem();
        if (selectedSubject == null) {
            notificationLabel.setText("Select a subject before adding a task.");
            return;
        }
        String title = taskTitleField.getText().trim();
        if (title.isEmpty()) {
            notificationLabel.setText("Task title is required.");
            return;
        }
        StudyTask task = new StudyTask();
        task.setSubjectId(selectedSubject.getSubjectId());
        task.setTitle(title);
        task.setPriority(priorityChoiceBox.getValue());
        task.setDeadline(taskDeadlinePicker.getValue());
        task.setStatus(statusChoiceBox.getValue());

        boolean created = taskService.addTask(task);
        if (created) {
            taskTitleField.clear();
            taskDeadlinePicker.setValue(null);
            refreshTasks();
            refreshProgress();
            refreshSuggestions();
            ReminderPageController.refreshRemindersStatic();
            AnalyticsController.refreshAnalyticsStatic();
            notificationLabel.setText("Task added and ready to schedule.");
        } else {
            notificationLabel.setText("Failed to add task.");
        }
    }

    @FXML
    private void generateSchedule() {
        StudentUser user = SessionContext.getCurrentUser();
        boolean created = scheduleService.generateAndSave(user.getId());
        if (created) {
            notificationLabel.setText("Smart timetable created and saved.");
        } else {
            notificationLabel.setText("No tasks available to schedule.");
        }
    }

    @FXML
    private void markSelectedTaskDone() {
        StudyTask selectedTask = taskListView.getSelectionModel().getSelectedItem();
        if (selectedTask == null) {
            notificationLabel.setText("Select a task to mark as done.");
            return;
        }

        selectedTask.setStatus(Status.DONE);
        boolean updated = taskService.updateTask(selectedTask);
        if (updated) {
            // Increment user streak
            StudentUser currentUser = SessionContext.getCurrentUser();
            if (currentUser != null) {
                userService.incrementStreak(currentUser.getId());
                currentUser.setStreak(currentUser.getStreak() + 1);
                if (streakLabel != null) {
                    streakLabel.setText(String.valueOf(currentUser.getStreak()));
                }
            }

            refreshTasks();
            refreshProgress();
            refreshSuggestions();
            ReminderPageController.refreshRemindersStatic();
            AnalyticsController.refreshAnalyticsStatic();
            checkAndDisplayOverdueWarning();
            notificationLabel.setText("✓ Task marked as completed. Great job!");
            notificationLabel.setStyle("-fx-text-fill: #28a745; -fx-font-size: 14px; -fx-font-weight: bold;");
        } else {
            notificationLabel.setText("Unable to update task status.");
        }
    }

    @FXML
    private void addReminder() {
        try {
            int taskId = Integer.parseInt(reminderTaskIdField.getText().trim());
            LocalDate date = reminderDatePicker.getValue();
            LocalTime time = LocalTime.parse(reminderTimeField.getText().trim());
            if (date == null) {
                notificationLabel.setText("Select a reminder date.");
                return;
            }
            LocalDateTime reminderTime = LocalDateTime.of(date, time);
            boolean saved = reminderService.addReminder(taskId, reminderTime);
            if (saved) {
                reminderTaskIdField.clear();
                reminderDatePicker.setValue(null);
                reminderTimeField.clear();
                refreshReminders();
                ReminderPageController.refreshRemindersStatic();
                notificationLabel.setText("Reminder saved successfully.");
            } else {
                notificationLabel.setText("Unable to save reminder.");
            }
        } catch (Exception e) {
            notificationLabel.setText("Please enter valid reminder details.");
        }
    }

    private void addSampleData(StudentUser user) {
        // Add sample subjects
        String[] subjects = {"Mathematics", "Physics", "Chemistry", "Biology", "History"};
        java.util.Random rand = new java.util.Random();
        
        for (String subjectName : subjects) {
            Subject subject = new Subject(0, user.getId(), subjectName);
            taskService.addSubject(subject);
        }
        
        // Refresh subjects to get IDs
        List<Subject> allSubjects = taskService.getSubjects(user.getId());
        
        // Add sample tasks to each subject
        String[] taskTitles = {
            "Complete assignment",
            "Read chapter",
            "Solve exercises",
            "Practice problems",
            "Prepare for exam",
            "Review notes",
            "Research project"
        };
        
        for (Subject subject : allSubjects) {
            for (int i = 0; i < 2; i++) {
                StudyTask task = new StudyTask();
                task.setSubjectId(subject.getSubjectId());
                task.setTitle(taskTitles[rand.nextInt(taskTitles.length)]);
                task.setPriority(Priority.values()[rand.nextInt(Priority.values().length)]);
                task.setDeadline(LocalDate.now().plusDays(rand.nextInt(15) + 1));
                task.setStatus(Status.PENDING);
                taskService.addTask(task);
            }
        }
    }

    @FXML
    private void toggleDarkMode() {
        javafx.scene.Scene scene = darkModeToggle.getScene();
        if (scene != null) {
            javafx.scene.Parent root = scene.getRoot();
            javafx.animation.FadeTransition fade = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
            fade.setFromValue(1);
            fade.setToValue(0.95);
            
            if (darkModeToggle.isSelected()) {
                root.getStyleClass().add("dark-mode");
                fade.play();
                fade.setOnFinished(e -> {
                    javafx.animation.FadeTransition fadeBack = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
                    fadeBack.setFromValue(0.95);
                    fadeBack.setToValue(1);
                    fadeBack.play();
                });
            } else {
                fade.play();
                fade.setOnFinished(e -> {
                    root.getStyleClass().remove("dark-mode");
                    javafx.animation.FadeTransition fadeBack = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), root);
                    fadeBack.setFromValue(0.95);
                    fadeBack.setToValue(1);
                    fadeBack.play();
                });
            }
        }
    }
    
    @FXML
    private void logout() {
        SessionContext.setCurrentUser(null);
        UserPreferences.clearSavedUserId();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ui/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) darkModeToggle.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/ui/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("AI Smart Study Planner");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void deleteTask() {
        deleteSelectedTask();
    }

    @FXML
    private void deleteSubject() {
        Subject selectedSubject = subjectListView.getSelectionModel().getSelectedItem();
        if (selectedSubject == null) {
            notificationLabel.setText("Select a subject to delete.");
            return;
        }
        boolean deleted = taskService.deleteSubject(selectedSubject.getSubjectId());
        if (deleted) {
            loadSubjects();
            refreshTasks();
            refreshProgress();
            ReminderPageController.refreshRemindersStatic();
            AnalyticsController.refreshAnalyticsStatic();
            notificationLabel.setText("Subject deleted successfully.");
        } else {
            notificationLabel.setText("Failed to delete subject.");
        }
    }

    @FXML
    private void deleteSelectedTask() {
        StudyTask selectedTask = taskListView.getSelectionModel().getSelectedItem();
        if (selectedTask == null) {
            notificationLabel.setText("Select a task to delete.");
            return;
        }
        boolean deleted = taskService.deleteTask(selectedTask.getTaskId());
        if (deleted) {
            refreshTasks();
            refreshProgress();
            ReminderPageController.refreshRemindersStatic();
            AnalyticsController.refreshAnalyticsStatic();
            notificationLabel.setText("Task deleted successfully.");
        } else {
            notificationLabel.setText("Failed to delete task.");
        }
    }
}
