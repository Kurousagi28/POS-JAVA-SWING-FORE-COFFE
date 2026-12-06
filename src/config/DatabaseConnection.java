package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Ubah HOST ke IP Wi-Fi laptop server jika tes integrasi bareng dari laptop
    // lain
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "db_pos_app";
    private static final String USER = "root";
    // Docker memakai "root", ubah menjadi "" (kosong) jika memakai XAMPP bawaan
    private static final String PASSWORD = "root";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Makassar";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan di Referenced Libraries.", e);
        }
    }

    // Klik ikon Run (▷) di kanan atas editor untuk tes koneksi ke database
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Koneksi ke database '" + DB_NAME + "' BERHASIL!");
            }
        } catch (SQLException e) {
            System.err.println("Koneksi GAGAL: " + e.getMessage());
        }
    }
}