package com.aismartstudyplanner.service;

import com.aismartstudyplanner.database.DatabaseManager;
import com.aismartstudyplanner.model.ScheduleEntry;
import com.aismartstudyplanner.model.StudyTask;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScheduleService {
    private final TaskService taskService;

    public ScheduleService(TaskService taskService) {
        this.taskService = taskService;
    }

    public boolean saveScheduleEntries(List<ScheduleEntry> entries) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("INSERT INTO schedule (task_id, date, time_slot) VALUES (?, ?, ?)");
            for (ScheduleEntry entry : entries) {
                statement.setInt(1, entry.getTaskId());
                statement.setDate(2, Date.valueOf(entry.getDate()));
                statement.setString(3, entry.getTimeSlot());
                statement.addBatch();
            }
            statement.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public List<ScheduleEntry> getScheduleByUser(int userId) {
        List<ScheduleEntry> schedule = new ArrayList<>();
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT s.schedule_id, s.task_id, s.date, s.time_slot " +
                            "FROM schedule s JOIN tasks t ON s.task_id = t.task_id " +
                            "JOIN Subjects sub ON t.subject_id = sub.subject_id " +
                            "WHERE sub.user_id = ? ORDER BY s.date, s.time_slot");
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                schedule.add(new ScheduleEntry(
                        resultSet.getInt("schedule_id"),
                        resultSet.getInt("task_id"),
                        resultSet.getDate("date").toLocalDate(),
                        resultSet.getString("time_slot")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
        return schedule;
    }

    public boolean generateAndSave(int userId) {
        AIPlanner planner = new AIPlanner(taskService);
        List<StudyTask> pendingTasks = taskService.getTasksByUser(userId);
        List<ScheduleEntry> schedule = planner.generateSmartSchedule(userId, 5);
        if (schedule.isEmpty()) {
            return false;
        }
        return saveScheduleEntries(schedule);
    }
}
