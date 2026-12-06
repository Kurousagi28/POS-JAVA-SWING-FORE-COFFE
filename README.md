# Aplikasi POS Java Swing (3 Role)

Aplikasi Point of Selling berbasis Java Swing dengan 3 aplikasi terpisah (**Kiosk**, **Kasir**, **Admin**) yang terhubung pada satu database MySQL (`db_pos_app`).

## Pembagian Tugas & Branch Git
| Anggota | Peran | Branch Kerja |
| :--- | :--- | :--- |
| **Elfandy** | Database & Core (`config`, `model`, `dao`) | `main` / `feat/core-dao` |
| **Habi** | App Pembeli / Kiosk | `feat/kiosk-habi` |
| **Haikal** | App Kasir / POS | `feat/kasir-haikal` |
| **Giffa** | App Admin / Back-Office | `feat/admin-giffa` |
| **Agung** | UI/UX FlatLaf, Struk, Export PDF/CSV & QA | `feat/ui-output-agung` |

## Setup Database (`db_pos_app`)
Pilih salah satu cara di bawah ini:

### Opsi 1: XAMPP / Laragon (phpMyAdmin atau DBeaver)
1. Nyalakan modul **MySQL** di XAMPP/Laragon.
2. Buka **phpMyAdmin** atau **DBeaver**, lalu impor/jalankan file `database/db_pos_app.sql`.
3. Pastikan terbentuk **6 tabel** (`users`, `categories`, `products`, `product_variants`, `orders`, `order_items`) dan **3 view** (`v_katalog_menu`, `v_menu_varian`, `v_laporan_penjualan`).

### Opsi 2: Docker
Jalankan perintah ini di folder root proyek:
```bash
docker compose up -d