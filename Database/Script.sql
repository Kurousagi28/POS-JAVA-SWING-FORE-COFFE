-- ==========================================================
-- SKRIP DATABASE APLIKASI POS 3-ROLE + VARIASI UKURAN (S/R/L)
-- Kompatibel: MySQL 8.x & MariaDB (XAMPP)
-- ==========================================================

DROP DATABASE IF EXISTS db_pos_app;
CREATE DATABASE db_pos_app
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_pos_app;

-- ----------------------------------------------------------
-- 1. TABEL USERS (Autentikasi Admin & Kasir)
-- ----------------------------------------------------------
CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'KASIR') NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 2. TABEL CATEGORIES (Kategori Menu)
-- ----------------------------------------------------------
CREATE TABLE categories (
    id_category INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL UNIQUE,
    urutan INT NOT NULL DEFAULT 0,
    is_active TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 3. TABEL PRODUCTS (Data Induk Menu, Stok & Gambar)
-- ----------------------------------------------------------
CREATE TABLE products (
    id_product INT AUTO_INCREMENT PRIMARY KEY,
    id_category INT NOT NULL,
    nama_produk VARCHAR(100) NOT NULL,
    deskripsi TEXT NULL,
    stok INT NOT NULL DEFAULT 0,
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    gambar_path VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category
        FOREIGN KEY (id_category) REFERENCES categories(id_category)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 4. TABEL PRODUCT_VARIANTS (Variasi Ukuran & Harga per Menu)
-- ----------------------------------------------------------
CREATE TABLE product_variants (
    id_variant INT AUTO_INCREMENT PRIMARY KEY,
    id_product INT NOT NULL,
    ukuran ENUM('SMALL', 'REGULAR', 'LARGE') NOT NULL DEFAULT 'REGULAR',
    harga INT NOT NULL,
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    UNIQUE KEY uq_product_ukuran (id_product, ukuran),
    CONSTRAINT fk_variants_product
        FOREIGN KEY (id_product) REFERENCES products(id_product)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 5. TABEL ORDERS (Header Transaksi Kiosk & Kasir)
-- ----------------------------------------------------------
CREATE TABLE orders (
    id_order INT AUTO_INCREMENT PRIMARY KEY,
    kode_order VARCHAR(20) NOT NULL UNIQUE,
    nama_pelanggan VARCHAR(100) NOT NULL DEFAULT 'Pelanggan',
    sumber_order ENUM('KIOSK', 'KASIR') NOT NULL DEFAULT 'KIOSK',
    id_kasir INT NULL,
    total_harga INT NOT NULL DEFAULT 0,
    metode_bayar ENUM('TUNAI', 'QRIS', 'DEBIT') NULL,
    uang_bayar INT NOT NULL DEFAULT 0,
    uang_kembalian INT NOT NULL DEFAULT 0,
    status ENUM('UNPAID', 'PAID', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'UNPAID',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_kasir
        FOREIGN KEY (id_kasir) REFERENCES users(id_user)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 6. TABEL ORDER_ITEMS (Rincian Item, Ukuran & Kustomisasi)
-- ----------------------------------------------------------
CREATE TABLE order_items (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    id_order INT NOT NULL,
    id_product INT NULL,
    id_variant INT NULL,
    nama_produk_snapshot VARCHAR(100) NOT NULL,
    ukuran_snapshot ENUM('SMALL', 'REGULAR', 'LARGE') NOT NULL DEFAULT 'REGULAR',
    harga_satuan INT NOT NULL,
    qty INT NOT NULL,
    catatan_kustom VARCHAR(255) NULL,
    subtotal INT NOT NULL,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (id_order) REFERENCES orders(id_order)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (id_product) REFERENCES products(id_product)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_order_items_variant
        FOREIGN KEY (id_variant) REFERENCES product_variants(id_variant)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- INDEXES
-- ----------------------------------------------------------
CREATE INDEX idx_products_category_avail ON products(id_category, is_available);
CREATE INDEX idx_variants_product_avail ON product_variants(id_product, is_available);
CREATE INDEX idx_orders_status_created ON orders(status, created_at);
CREATE INDEX idx_orders_paid_at ON orders(paid_at);

-- ----------------------------------------------------------
-- VIEWS PEMBANTU
-- ----------------------------------------------------------

CREATE OR REPLACE VIEW v_katalog_menu AS
SELECT
    p.id_product,
    p.id_category,
    c.nama_kategori,
    c.urutan AS urutan_kategori,
    p.nama_produk,
    p.deskripsi,
    COALESCE(MIN(CASE WHEN pv.is_available = 1 THEN pv.harga END), MIN(pv.harga), 0) AS harga_mulai,
    COALESCE(MAX(CASE WHEN pv.is_available = 1 THEN pv.harga END), MAX(pv.harga), 0) AS harga_maks,
    COUNT(CASE WHEN pv.is_available = 1 THEN 1 END) AS jumlah_varian_aktif,
    p.stok,
    p.is_available,
    CASE
        WHEN p.is_available = 1
             AND p.stok > 0
             AND COUNT(CASE WHEN pv.is_available = 1 THEN 1 END) > 0 THEN 1
        ELSE 0
    END AS bisa_dipesan,
    p.gambar_path
FROM products p
JOIN categories c ON p.id_category = c.id_category
LEFT JOIN product_variants pv ON p.id_product = pv.id_product
WHERE c.is_active = 1
GROUP BY
    p.id_product,
    p.id_category,
    c.nama_kategori,
    c.urutan,
    p.nama_produk,
    p.deskripsi,
    p.stok,
    p.is_available,
    p.gambar_path
ORDER BY c.urutan ASC, p.nama_produk ASC;

CREATE OR REPLACE VIEW v_menu_varian AS
SELECT
    pv.id_variant,
    p.id_product,
    p.id_category,
    c.nama_kategori,
    p.nama_produk,
    pv.ukuran,
    pv.harga,
    p.stok,
    p.is_available AS produk_tersedia,
    pv.is_available AS varian_tersedia,
    CASE
        WHEN c.is_active = 1
             AND p.is_available = 1
             AND pv.is_available = 1
             AND p.stok > 0 THEN 1
        ELSE 0
    END AS bisa_dipesan,
    p.gambar_path
FROM product_variants pv
JOIN products p ON pv.id_product = p.id_product
JOIN categories c ON p.id_category = c.id_category
WHERE c.is_active = 1
ORDER BY c.urutan ASC, p.nama_produk ASC, FIELD(pv.ukuran, 'SMALL', 'REGULAR', 'LARGE');

CREATE OR REPLACE VIEW v_laporan_penjualan AS
SELECT
    o.id_order,
    o.kode_order,
    o.nama_pelanggan,
    o.sumber_order,
    COALESCE(u.nama_lengkap, '-') AS nama_kasir,
    o.metode_bayar,
    o.total_harga,
    o.uang_bayar,
    o.uang_kembalian,
    o.status,
    o.created_at,
    o.paid_at,
    DATE(o.created_at) AS tanggal_order
FROM orders o
LEFT JOIN users u ON o.id_kasir = u.id_user
WHERE o.status IN ('PAID', 'PREPARING', 'READY', 'COMPLETED');

-- ----------------------------------------------------------
-- SEED DATA AWAL
-- ----------------------------------------------------------

INSERT INTO users (username, password_hash, nama_lengkap, role) VALUES
('admin', 'admin123', 'Giffa Administrator', 'ADMIN'),
('kasir1', 'kasir123', 'Haikal Kasir Shift Pagi', 'KASIR'),
('kasir2', 'kasir123', 'Budi Kasir Shift Sore', 'KASIR');

INSERT INTO categories (nama_kategori, urutan) VALUES
('Kopi', 1),
('Non-Kopi', 2),
('Makanan Ringan', 3);

INSERT INTO products (id_category, nama_produk, deskripsi, stok, is_available, gambar_path) VALUES
(1, 'Es Kopi Susu Gula Aren', 'Espresso, susu segar, dan gula aren pilihan', 50, 1, 'assets/images/kopi_susu.png'),
(1, 'Americano', 'Double shot espresso dengan air dingin atau panas', 40, 1, 'assets/images/americano.png'),
(1, 'Caramel Macchiato', 'Espresso dengan susu creamy dan saus karamel', 0, 0, 'assets/images/caramel_macchiato.png'),
(2, 'Matcha Latte', 'Bubuk matcha Jepang dengan susu segar', 30, 1, 'assets/images/matcha_latte.png'),
(2, 'Lemon Tea', 'Teh seduh dengan perasan lemon segar', 35, 1, 'assets/images/lemon_tea.png'),
(3, 'Kentang Goreng', 'Kentang goreng renyah dengan saus sambal & tomat', 25, 1, 'assets/images/kentang_goreng.png'),
(3, 'Croissant Butter', 'Pastry renyah panggang hangat', 15, 1, 'assets/images/croissant.png');

INSERT INTO product_variants (id_product, ukuran, harga, is_available) VALUES
(1, 'SMALL', 15000, 1),
(1, 'REGULAR', 18000, 1),
(1, 'LARGE', 22000, 1),
(2, 'SMALL', 12000, 1),
(2, 'REGULAR', 15000, 1),
(2, 'LARGE', 18000, 1),
(3, 'SMALL', 20000, 1),
(3, 'REGULAR', 24000, 1),
(3, 'LARGE', 28000, 1),
(4, 'SMALL', 18000, 1),
(4, 'REGULAR', 22000, 1),
(4, 'LARGE', 26000, 1),
(5, 'SMALL', 10000, 1),
(5, 'REGULAR', 12000, 1),
(5, 'LARGE', 15000, 1),
(6, 'SMALL', 12000, 1),
(6, 'REGULAR', 16000, 1),
(6, 'LARGE', 21000, 1),
(7, 'REGULAR', 20000, 1);

INSERT INTO orders (kode_order, nama_pelanggan, sumber_order, id_kasir, total_harga, status) VALUES
('ORD-20261203-001', 'Rina', 'KIOSK', NULL, 44000, 'UNPAID');

INSERT INTO order_items (id_order, id_product, id_variant, nama_produk_snapshot, ukuran_snapshot, harga_satuan, qty, catatan_kustom, subtotal) VALUES
(1, 1, 3, 'Es Kopi Susu Gula Aren', 'LARGE', 22000, 1, 'Less sugar, normal ice', 22000),
(1, 4, 11, 'Matcha Latte', 'REGULAR', 22000, 1, 'Extra ice', 22000);

INSERT INTO orders (kode_order, nama_pelanggan, sumber_order, id_kasir, total_harga, metode_bayar, uang_bayar, uang_kembalian, status, paid_at) VALUES
('ORD-20261203-002', 'Andi', 'KASIR', 2, 33000, 'TUNAI', 50000, 17000, 'COMPLETED', NOW());

INSERT INTO order_items (id_order, id_product, id_variant, nama_produk_snapshot, ukuran_snapshot, harga_satuan, qty, catatan_kustom, subtotal) VALUES
(2, 2, 4, 'Americano', 'SMALL', 12000, 1, 'Hot, no sugar', 12000),
(2, 6, 18, 'Kentang Goreng', 'LARGE', 21000, 1, 'Saus pisah', 21000);