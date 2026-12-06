package dao;

import config.DatabaseConnection;
import model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> getAllCategories(boolean onlyActive) throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM categories "
                + (onlyActive ? "WHERE is_active = 1 " : "")
                + "ORDER BY urutan ASC, id_category ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Category c = new Category();
                c.setIdCategory(rs.getInt("id_category"));
                c.setNamaKategori(rs.getString("nama_kategori"));
                c.setUrutan(rs.getInt("urutan"));
                c.setActive(rs.getBoolean("is_active"));
                list.add(c);
            }
        }
        return list;
    }

    public boolean insertCategory(Category cat) throws SQLException {
        String sql = "INSERT INTO categories (nama_kategori, urutan, is_active) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cat.getNamaKategori());
            ps.setInt(2, cat.getUrutan());
            ps.setBoolean(3, cat.isActive());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCategory(Category cat) throws SQLException {
        String sql = "UPDATE categories SET nama_kategori = ?, urutan = ?, is_active = ? WHERE id_category = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cat.getNamaKategori());
            ps.setInt(2, cat.getUrutan());
            ps.setBoolean(3, cat.isActive());
            ps.setInt(4, cat.getIdCategory());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteCategory(int idCategory) throws SQLException {
        String sql = "DELETE FROM categories WHERE id_category = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCategory);
            return ps.executeUpdate() > 0;
        }
    }
}
