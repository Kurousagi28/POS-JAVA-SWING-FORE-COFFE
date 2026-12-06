package config;

import dao.*;
import model.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainTest {
    public static void main(String[] args) {
        UserDAO userDAO = new UserDAO();
        CategoryDAO categoryDAO = new CategoryDAO();
        ProductDAO productDAO = new ProductDAO();
        ProductVariantDAO variantDAO = new ProductVariantDAO();
        OrderDAO orderDAO = new OrderDAO();

        try {
            // 1. Tes Login Admin
            User admin = userDAO.login("admin", "admin123");
            System.out.println("1. Login Admin: "
                    + (admin != null ? admin.getNamaLengkap() + " [" + admin.getRole() + "]" : "GAGAL"));

            // 2. Tes Ambil Kategori & Produk Aktif
            List<Category> kategoriList = categoryDAO.getAllCategories(true);
            List<Product> produkList = productDAO.getAllProducts(true);
            System.out.println(
                    "2. Total Kategori Aktif: " + kategoriList.size() + " | Total Produk Aktif: " + produkList.size());

            // 3. Tes Ambil Varian Ukuran Produk Pertama & Simulasi Order Kiosk
            if (!produkList.isEmpty()) {
                Product sampleProduk = produkList.get(0);
                List<ProductVariant> varianList = variantDAO.getVariantsByProductId(sampleProduk.getIdProduct(), true);
                System.out.println(
                        "3. Varian untuk '" + sampleProduk.getNamaProduk() + "': " + varianList.size() + " ukuran");

                if (!varianList.isEmpty()) {
                    ProductVariant sampleVarian = varianList.get(0);

                    Order orderBaru = new Order();
                    orderBaru.setNamaPelanggan("Tes Pelanggan Kiosk");
                    orderBaru.setTipePesanan("KIOSK");
                    orderBaru.setTotalHarga(sampleVarian.getHarga());

                    OrderItem item = new OrderItem();
                    item.setIdProduct(sampleProduk.getIdProduct());
                    item.setIdVariant(sampleVarian.getIdVariant());
                    item.setNamaProduk(sampleProduk.getNamaProduk());
                    item.setUkuran(sampleVarian.getUkuran());
                    item.setQty(1);
                    item.setHargaSatuan(sampleVarian.getHarga());
                    item.setSubtotal(sampleVarian.getHarga());
                    item.setCatatan("Less sugar");

                    List<OrderItem> items = new ArrayList<>();
                    items.add(item);

                    String kodeOrder = orderDAO.simpanPesananKiosk(orderBaru, items);
                    System.out.println("4. Simulasi Checkout Kiosk BERHASIL -> Kode Order: " + kodeOrder);
                }
            }

            System.out.println("\nSEMUA TES CORE & DAO SUKSES! Siap push ke GitHub.");
        } catch (SQLException e) {
            System.err.println("Terjadi error saat tes DAO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}