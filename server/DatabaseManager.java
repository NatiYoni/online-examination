package server;

import java.sql.*;
import java.util.Properties;
import java.nio.file.*;

public class DatabaseManager {
    private static final Properties CFG = loadConfig();
    private static final String DB_URL = getCfg("DB_URL", "jdbc:mysql://localhost:3306/online_exam_system?serverTimezone=UTC");
    private static final String DB_USER = getCfg("DB_USER", "root");
    private static final String DB_PASS = getCfg("DB_PASS", "");
    private Connection conn;

    public DatabaseManager() throws SQLException {
        conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        initializeDatabase();
    }

    public Connection getConnection() {
        return conn;
    }

    private void initializeDatabase() throws SQLException {
        Statement stmt = conn.createStatement();

        // 1. Users table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "user_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "username VARCHAR(50) UNIQUE NOT NULL," +
                        "password VARCHAR(255) NOT NULL," +
                        "role VARCHAR(20) NOT NULL," +
                        "full_name VARCHAR(100)" +
                        ")");

        // 2. Subjects table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS subjects (" +
                        "subject_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "name VARCHAR(100) UNIQUE NOT NULL" +
                        ")");

        // 3. Exams table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS exams (" +
                        "exam_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "subject_id INT NOT NULL," +
                        "exam_name TEXT NOT NULL," +
                        "start_time DATETIME NOT NULL," +
                        "end_time DATETIME NOT NULL," +
                        "user_id INT NOT NULL," +
                        "published BOOLEAN NOT NULL DEFAULT FALSE," +
                        "FOREIGN KEY (subject_id) REFERENCES subjects(subject_id)," +
                        "FOREIGN KEY (user_id) REFERENCES users(user_id)" +
                        ")");

        // 4. Questions table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS questions (" +
                        "question_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "exam_id INT NOT NULL," +
                        "question_text TEXT NOT NULL," +
                        "option_a TEXT NOT NULL," +
                        "option_b TEXT NOT NULL," +
                        "option_c TEXT NOT NULL," +
                        "option_d TEXT NOT NULL," +
                        "correct_option VARCHAR(1) NOT NULL," +
                        "FOREIGN KEY (exam_id) REFERENCES exams(exam_id)" +
                        ")");

        // 5. Results table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS results (" +
                        "result_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "exam_id INT NOT NULL," +
                        "student_id INT NOT NULL," +
                        "score INT NOT NULL," +
                        "total_questions INT NOT NULL," +
                        "FOREIGN KEY (exam_id) REFERENCES exams(exam_id)," +
                        "FOREIGN KEY (student_id) REFERENCES users(user_id)" +
                        ")");

        // 6. Answers table
        stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS answers (" +
                        "answer_id INT PRIMARY KEY AUTO_INCREMENT," +
                        "user_id INT NOT NULL," +
                        "question_id INT NOT NULL," +
                        "selected_option VARCHAR(1) NOT NULL," +
                        "FOREIGN KEY (user_id) REFERENCES users(user_id)," +
                        "FOREIGN KEY (question_id) REFERENCES questions(question_id)" +
                        ")");

        stmt.close();
    }

    public void close() throws SQLException {
        if (conn != null) {
            conn.close();
        }
    }

    private static Properties loadConfig() {
        Properties p = new Properties();
        try {
            Path path = Paths.get(System.getProperty("user.dir"), "OnlineExaminationSystem", "config", "application.properties");
            if (!Files.exists(path)) {
                path = Paths.get(System.getProperty("user.dir"), "config", "application.properties");
            }
            if (Files.exists(path)) {
                try (var in = Files.newInputStream(path)) {
                    p.load(in);
                }
            }
        } catch (Exception ignored) {}
        return p;
    }

    private static String getCfg(String key, String def) {
        String v = System.getenv(key);
        if (v != null && !v.isBlank()) return v;
        v = CFG.getProperty(key);
        return (v != null && !v.isBlank()) ? v : def;
    }
}