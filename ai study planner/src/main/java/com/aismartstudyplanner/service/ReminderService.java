package com.aismartstudyplanner.service;

import com.aismartstudyplanner.database.DatabaseManager;
import com.aismartstudyplanner.model.Reminder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReminderService {
    public boolean addReminder(int taskId, LocalDateTime reminderTime) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("INSERT INTO reminders (task_id, reminder_time) VALUES (?, ?)");
            statement.setInt(1, taskId);
            statement.setObject(2, reminderTime);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public List<Reminder> getRemindersByUser(int userId) {
        List<Reminder> reminders = new ArrayList<>();
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT r.reminder_id, r.task_id, r.reminder_time FROM reminders r " +
                            "JOIN Tasks t ON r.task_id = t.task_id " +
                            "JOIN Subjects s ON t.subject_id = s.subject_id " +
                            "WHERE s.user_id = ? ORDER BY r.reminder_time");
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                reminders.add(new Reminder(
                        resultSet.getInt("reminder_id"),
                        resultSet.getInt("task_id"),
                        resultSet.getTimestamp("reminder_time").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
        return reminders;
    }
}
