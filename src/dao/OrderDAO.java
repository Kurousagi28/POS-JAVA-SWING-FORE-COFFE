package dao;

import config.DatabaseConnection;
import model.Order;
import model.OrderItem;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderDAO {

    private String generateKodeOrder() {
        return "ORD-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
    }

    // Dipakai Kiosk (Habi) saat pembeli checkout pesanan
    public String simpanPesananKiosk(Order order, List<OrderItem> items) throws SQLException {
        String kodeOrder = (order.getKodeOrder() == null || order.getKodeOrder().isEmpty())
                ? generateKodeOrder()
                : order.getKodeOrder();

        String sqlOrder = "INSERT INTO orders (kode_order, nama_pelanggan, sumber_order, id_kasir, total_harga, uang_bayar, uang_kembalian, metode_bayar, status) "
                + "VALUES (?, ?, ?, NULL, ?, 0, 0, ?, 'UNPAID')";
        String sqlItem = "INSERT INTO order_items (id_order, id_product, id_variant, nama_produk_snapshot, ukuran_snapshot, qty, harga_satuan, subtotal, catatan_kustom) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idOrderBaru;
                try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                    psOrder.setString(1, kodeOrder);
                    psOrder.setString(2, order.getNamaPelanggan());
                    psOrder.setString(3, order.getTipePesanan() != null ? order.getTipePesanan() : "KIOSK");
                    psOrder.setDouble(4, order.getTotalHarga());
                    psOrder.setString(5, order.getMetodeBayar() != null ? order.getMetodeBayar() : "TUNAI");
                    psOrder.executeUpdate();

                    try (ResultSet keys = psOrder.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID Order baru.");
                        }
                        idOrderBaru = keys.getInt(1);
                    }
                }

                try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                    for (OrderItem item : items) {
                        psItem.setInt(1, idOrderBaru);
                        psItem.setInt(2, item.getIdProduct());
                        psItem.setInt(3, item.getIdVariant());
                        psItem.setString(4, item.getNamaProduk() != null ? item.getNamaProduk() : "Produk");
                        psItem.setString(5, item.getUkuran() != null ? item.getUkuran() : "REGULAR");
                        psItem.setInt(6, item.getQty());
                        psItem.setDouble(7, item.getHargaSatuan());
                        psItem.setDouble(8, item.getSubtotal());
                        psItem.setString(9, item.getCatatan());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                conn.commit();
                return kodeOrder;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Dipakai Kasir (Haikal) saat menerima pembayaran & otomatis memotong stok produk
    public boolean prosesPembayaranKasir(int idOrder, int idKasir, double uangBayar, double uangKembalian, String metodeBayar) throws SQLException {
        String sqlUpdateOrder = "UPDATE orders SET id_kasir = ?, uang_bayar = ?, uang_kembalian = ?, metode_bayar = ?, status = 'PAID', paid_at = NOW() WHERE id_order = ?";
        String sqlGetItems = "SELECT id_product, qty FROM order_items WHERE id_order = ?";
        String sqlPotongStok = "UPDATE products SET stok = GREATEST(stok - ?, 0) WHERE id_product = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psOrder = conn.prepareStatement(sqlUpdateOrder)) {
                    psOrder.setInt(1, idKasir);
                    psOrder.setDouble(2, uangBayar);
                    psOrder.setDouble(3, uangKembalian);
                    psOrder.setString(4, metodeBayar);
                    psOrder.setInt(5, idOrder);
                    if (psOrder.executeUpdate() == 0) {
                        throw new SQLException("Order tidak ditemukan.");
                    }
                }

                try (PreparedStatement psGet = conn.prepareStatement(sqlGetItems);
                     PreparedStatement psStok = conn.prepareStatement(sqlPotongStok)) {
                    psGet.setInt(1, idOrder);
                    try (ResultSet rs = psGet.executeQuery()) {
                        while (rs.next()) {
                            psStok.setInt(1, rs.getInt("qty"));
                            psStok.setInt(2, rs.getInt("id_product"));
                            psStok.addBatch();
                        }
                    }
                    psStok.executeBatch();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean updateStatusPesanan(int idOrder, String statusBaru) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id_order = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru);
            ps.setInt(2, idOrder);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Order> getOrdersByStatus(String status) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.nama_lengkap AS nama_kasir FROM orders o "
                + "LEFT JOIN users u ON o.id_kasir = u.id_user "
                + (status != null ? "WHERE o.status = ? " : "")
                + "ORDER BY o.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (status != null) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setIdOrder(rs.getInt("id_order"));
                    o.setKodeOrder(rs.getString("kode_order"));
                    o.setNamaPelanggan(rs.getString("nama_pelanggan"));
                    o.setTipePesanan(rs.getString("sumber_order"));
                    int kasirId = rs.getInt("id_kasir");
                    o.setIdKasir(rs.wasNull() ? null : kasirId);
                    o.setNamaKasir(rs.getString("nama_kasir"));
                    o.setTotalHarga(rs.getDouble("total_harga"));
                    o.setUangBayar(rs.getDouble("uang_bayar"));
                    o.setUangKembalian(rs.getDouble("uang_kembalian"));
                    o.setMetodeBayar(rs.getString("metode_bayar"));
                    o.setStatusPesanan(rs.getString("status"));
                    o.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<OrderItem> getOrderItemsByOrderId(int idOrder) throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT oi.*, COALESCE(p.nama_produk, oi.nama_produk_snapshot) AS nama_produk, "
                + "COALESCE(pv.ukuran, oi.ukuran_snapshot) AS ukuran FROM order_items oi "
                + "LEFT JOIN products p ON oi.id_product = p.id_product "
                + "LEFT JOIN product_variants pv ON oi.id_variant = pv.id_variant "
                + "WHERE oi.id_order = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrder);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setIdOrderItem(rs.getInt("id_item"));
                    item.setIdOrder(rs.getInt("id_order"));
                    item.setIdProduct(rs.getInt("id_product"));
                    item.setIdVariant(rs.getInt("id_variant"));
                    item.setNamaProduk(rs.getString("nama_produk"));
                    item.setUkuran(rs.getString("ukuran"));
                    item.setQty(rs.getInt("qty"));
                    item.setHargaSatuan(rs.getDouble("harga_satuan"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    item.setCatatan(rs.getString("catatan_kustom"));
                    list.add(item);
                }
            }
        }
        return list;
    }
}
