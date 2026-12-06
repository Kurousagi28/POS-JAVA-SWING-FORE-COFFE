package dao;

import config.DatabaseConnection;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts(boolean onlyAvailable) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_kategori FROM products p "
                + "JOIN categories c ON p.id_category = c.id_category "
                + (onlyAvailable ? "WHERE p.is_available = 1 AND c.is_active = 1 AND p.stok > 0 " : "")
                + "ORDER BY c.urutan ASC, p.nama_produk ASC";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Product> getProductsByCategory(int idCategory, boolean onlyAvailable) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.nama_kategori FROM products p "
                + "JOIN categories c ON p.id_category = c.id_category "
                + "WHERE p.id_category = ? "
                + (onlyAvailable ? "AND p.is_available = 1 AND p.stok > 0 " : "")
                + "ORDER BY p.nama_produk ASC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCategory);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insertProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (id_category, nama_produk, deskripsi, stok, is_available, gambar_path) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdCategory());
            ps.setString(2, p.getNamaProduk());
            ps.setString(3, p.getDeskripsi());
            ps.setInt(4, p.getStok());
            ps.setBoolean(5, p.isAvailable());
            ps.setString(6, p.getGambarPath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public boolean updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET id_category = ?, nama_produk = ?, deskripsi = ?, stok = ?, is_available = ?, gambar_path = ? WHERE id_product = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getIdCategory());
            ps.setString(2, p.getNamaProduk());
            ps.setString(3, p.getDeskripsi());
            ps.setInt(4, p.getStok());
            ps.setBoolean(5, p.isAvailable());
            ps.setString(6, p.getGambarPath());
            ps.setInt(7, p.getIdProduct());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStok(int idProduct, int stokBaru) throws SQLException {
        String sql = "UPDATE products SET stok = ? WHERE id_product = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stokBaru);
            ps.setInt(2, idProduct);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int idProduct) throws SQLException {
        String sql = "DELETE FROM products WHERE id_product = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduct);
            return ps.executeUpdate() > 0;
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setIdProduct(rs.getInt("id_product"));
        p.setIdCategory(rs.getInt("id_category"));
        p.setNamaKategori(rs.getString("nama_kategori"));
        p.setNamaProduk(rs.getString("nama_produk"));
        p.setDeskripsi(rs.getString("deskripsi"));
        p.setStok(rs.getInt("stok"));
        p.setAvailable(rs.getBoolean("is_available"));
        p.setGambarPath(rs.getString("gambar_path"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        return p;
    }
}
