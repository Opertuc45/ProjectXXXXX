package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    // URL для H2: база данных в файле ./db/app.mv.db
    private static final String URL = "jdbc:h2:./db/app;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    // Получение соединения с БД
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Инициализация таблиц и тестового администратора
    public static void initTables() {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (\n" +
                "    id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                "    username VARCHAR(50) UNIQUE NOT NULL,\n" +
                "    password VARCHAR(100) NOT NULL,\n" +
                "    role VARCHAR(20) NOT NULL\n" +
                ")";
        String createProducts = "CREATE TABLE IF NOT EXISTS products (\n" +
                "    id INT AUTO_INCREMENT PRIMARY KEY,\n" +
                "    name VARCHAR(100) NOT NULL,\n" +
                "    price DOUBLE NOT NULL\n" +
                ")";
        String insertAdmin = "INSERT INTO users (username, password, role) " +
                "SELECT 'admin', 'admin', 'ADMIN' " +
                "WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createProducts);
            stmt.execute(insertAdmin);
            System.out.println("Database initialized: tables and admin user ready.");
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to init database", e);
        }
    }
}