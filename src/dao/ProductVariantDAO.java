package dao;

import config.DatabaseConnection;
import model.ProductVariant;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductVariantDAO {

    public List<ProductVariant> getVariantsByProductId(int idProduct, boolean onlyAvailable) throws SQLException {
        List<ProductVariant> list = new ArrayList<>();
        String sql = "SELECT * FROM product_variants WHERE id_product = ? "
                + (onlyAvailable ? "AND is_available = 1 " : "")
                + "ORDER BY FIELD(ukuran, 'SMALL', 'REGULAR', 'LARGE')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduct);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductVariant v = new ProductVariant();
                    v.setIdVariant(rs.getInt("id_variant"));
                    v.setIdProduct(rs.getInt("id_product"));
                    v.setUkuran(rs.getString("ukuran"));
                    v.setHarga(rs.getDouble("harga"));
                    v.setAvailable(rs.getBoolean("is_available"));
                    list.add(v);
                }
            }
        }
        return list;
    }

    public boolean insertVariant(ProductVariant v) throws SQLException {
        String sql = "INSERT INTO product_variants (id_product, ukuran, harga, is_available) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, v.getIdProduct());
            ps.setString(2, v.getUkuran());
            ps.setDouble(3, v.getHarga());
            ps.setBoolean(4, v.isAvailable());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateVariant(ProductVariant v) throws SQLException {
        String sql = "UPDATE product_variants SET ukuran = ?, harga = ?, is_available = ? WHERE id_variant = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getUkuran());
            ps.setDouble(2, v.getHarga());
            ps.setBoolean(3, v.isAvailable());
            ps.setInt(4, v.getIdVariant());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteVariant(int idVariant) throws SQLException {
        String sql = "DELETE FROM product_variants WHERE id_variant = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVariant);
            return ps.executeUpdate() > 0;
        }
    }
}
