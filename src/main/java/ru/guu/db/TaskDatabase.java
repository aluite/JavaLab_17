package ru.guu.db;

import ru.guu.model.Task;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Работа с SQLite. Все запросы — через PreparedStatement, ресурсы закрываются try-with-resources. */
public class TaskDatabase {

    private final String url;

    public TaskDatabase(String file) throws SQLException {
        this.url = "jdbc:sqlite:" + file;
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS tasks ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, "
                    + "done INTEGER NOT NULL DEFAULT 0)");
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /** Добавляет новую задачу (done = 0) и возвращает её с присвоенным id. */
    public Task add(String title) throws SQLException {
        String sql = "INSERT INTO tasks(title, done) VALUES (?, 0)";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Task(keys.getInt(1), title, false);
            }
        }
    }

    public List<Task> findAll() throws SQLException {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT id, title, done FROM tasks ORDER BY id";
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Task(rs.getInt("id"), rs.getString("title"), rs.getInt("done") == 1));
            }
        }
        return list;
    }

    public void updateDone(int id, boolean done) throws SQLException {
        String sql = "UPDATE tasks SET done = ? WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, done ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
