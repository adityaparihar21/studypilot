package com.aismartstudyplanner.service;

import com.aismartstudyplanner.database.DatabaseManager;
import com.aismartstudyplanner.model.Priority;
import com.aismartstudyplanner.model.Status;
import com.aismartstudyplanner.model.StudyTask;
import com.aismartstudyplanner.model.Subject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TaskService {
    public List<Subject> getSubjects(int userId) {
        List<Subject> subjects = new ArrayList<>();
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("SELECT * FROM subjects WHERE user_id = ? ORDER BY subject_name");
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                subjects.add(new Subject(
                        resultSet.getInt("subject_id"),
                        resultSet.getInt("user_id"),
                        resultSet.getString("subject_name")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed, returning demo subjects");
            // Return some demo subjects for testing
            if (subjects.isEmpty()) {
                subjects.add(new Subject(1, userId, "Mathematics"));
                subjects.add(new Subject(2, userId, "Physics"));
                subjects.add(new Subject(3, userId, "Chemistry"));
            }
        } finally {
            if (connection != null) {
                DatabaseManager.releaseConnection(connection);
            }
        }
        return subjects;
    }

    public boolean addSubject(Subject subject) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("INSERT INTO subjects (user_id, subject_name) VALUES (?, ?)");
            statement.setInt(1, subject.getUserId());
            statement.setString(2, subject.getSubjectName());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public boolean updateSubject(Subject subject) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("UPDATE Subjects SET subject_name = ? WHERE subject_id = ?");
            statement.setString(1, subject.getSubjectName());
            statement.setInt(2, subject.getSubjectId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public boolean deleteSubject(int subjectId) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("DELETE FROM subjects WHERE subject_id = ?");
            statement.setInt(1, subjectId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public List<StudyTask> getTasksByUser(int userId) {
        List<StudyTask> tasks = new ArrayList<>();
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT t.* FROM tasks t JOIN subjects s ON t.subject_id = s.subject_id WHERE s.user_id = ? ORDER BY t.deadline IS NULL, t.deadline ASC, t.priority DESC");
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                tasks.add(buildTask(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed, returning demo tasks");
            // Return some demo tasks for testing
            if (tasks.isEmpty()) {
                tasks.add(new StudyTask(1, 1, "Complete Algebra Homework", Priority.HIGH, LocalDate.now().plusDays(1), Status.PENDING));
                tasks.add(new StudyTask(2, 2, "Study Physics Chapter 5", Priority.MEDIUM, LocalDate.now().plusDays(2), Status.PENDING));
                tasks.add(new StudyTask(3, 1, "Review Math Notes", Priority.LOW, LocalDate.now().plusDays(3), Status.DONE));
            }
        } finally {
            if (connection != null) {
                DatabaseManager.releaseConnection(connection);
            }
        }
        return tasks;
    }

    public List<StudyTask> getTasksByDate(int userId, LocalDate date) {
        List<StudyTask> tasks = new ArrayList<>();
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT t.* FROM tasks t JOIN schedule s ON t.task_id = s.task_id JOIN subjects sub ON t.subject_id = sub.subject_id WHERE sub.user_id = ? AND s.date = ?");
            statement.setInt(1, userId);
            statement.setDate(2, Date.valueOf(date));
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                tasks.add(buildTask(resultSet));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
        return tasks;
    }

    public boolean addTask(StudyTask task) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("INSERT INTO tasks (subject_id, title, priority, deadline, status) VALUES (?, ?, ?, ?, ?)");
            statement.setInt(1, task.getSubjectId());
            statement.setString(2, task.getTitle());
            statement.setString(3, task.getPriority().name());
            statement.setDate(4, task.getDeadline() == null ? null : Date.valueOf(task.getDeadline()));
            statement.setString(5, task.getStatus().name());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public boolean updateTask(StudyTask task) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("UPDATE Tasks SET title = ?, priority = ?, deadline = ?, status = ? WHERE task_id = ?");
            statement.setString(1, task.getTitle());
            statement.setString(2, task.getPriority().name());
            statement.setDate(3, task.getDeadline() == null ? null : Date.valueOf(task.getDeadline()));
            statement.setString(4, task.getStatus().name());
            statement.setInt(5, task.getTaskId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public boolean deleteTask(int taskId) {
        Connection connection = null;
        try {
            connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement("DELETE FROM tasks WHERE task_id = ?");
            statement.setInt(1, taskId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseManager.releaseConnection(connection);
        }
    }

    public Map<String, Integer> calculateProgress(int userId) {
        Map<String, Integer> stats = new HashMap<>();
        List<StudyTask> tasks = getTasksByUser(userId);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(task -> task.getStatus() == Status.DONE).count();
        int pending = total - completed;
        int progress = total == 0 ? 0 : (completed * 100 / total);
        stats.put("total", total);
        stats.put("completed", completed);
        stats.put("pending", pending);
        stats.put("percent", progress);
        return stats;
    }

    private StudyTask buildTask(ResultSet resultSet) throws SQLException {
        return new StudyTask(
                resultSet.getInt("task_id"),
                resultSet.getInt("subject_id"),
                resultSet.getString("title"),
                Priority.valueOf(resultSet.getString("priority")),
                resultSet.getDate("deadline") == null ? null : resultSet.getDate("deadline").toLocalDate(),
                Status.valueOf(resultSet.getString("status"))
        );
    }

    public int getOverdueTaskCount(int userId) {
        LocalDate today = LocalDate.now();
        List<StudyTask> tasks = getTasksByUser(userId);
        return (int) tasks.stream()
                .filter(task -> task.getStatus() == Status.PENDING && task.getDeadline() != null && task.getDeadline().isBefore(today))
                .count();
    }
}
