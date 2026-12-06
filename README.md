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

---

## Setup Database (`db_pos_app`)

### Opsi 1: Otomatis via Docker Compose (Paling Praktis)
Cara ini otomatis membuat container sekaligus mengimpor seluruh tabel dan data awal dari `database/db_pos_app.sql` tanpa perlu import manual lagi.

1. Pastikan **Docker Desktop** sudah menyala (*Engine running*).
2. Buka PowerShell atau Terminal di dalam folder proyek (`pos-java-swing`).
3. Jalankan perintah:
   ```bash
   docker compose up -d
   ```
4. Tunggu sekitar 15–20 detik sampai proses inisialisasi MySQL selesai, lalu cek statusnya:
   ```bash
   docker ps
   ```
   Pastikan muncul container **`database-fore-coffe`** dengan status **`Up`**.

**Perintah Harian Docker:**
* Matikan setelah selesai ngoding: `docker stop database-fore-coffe`
* Nyalakan lagi besoknya: `docker start database-fore-coffe`

### Opsi 2: XAMPP / Laragon (phpMyAdmin atau DBeaver)
1. Nyalakan modul **MySQL** di XAMPP/Laragon (pastikan container Docker tidak sedang memakai port `3306`).
2. Buka **phpMyAdmin** atau **DBeaver**, lalu impor/jalankan file `database/db_pos_app.sql`.
3. Pastikan terbentuk **6 tabel** (`users`, `categories`, `products`, `product_variants`, `orders`, `order_items`) dan **3 view** (`v_katalog_menu`, `v_menu_varian`, `v_laporan_penjualan`).

### Konfigurasi Koneksi Database
| Parameter | Nilai |
| :--- | :--- |
| **Host** | `localhost` |
| **Port** | `3306` |
| **Database** | `db_pos_app` |
| **Username** | `root` |
| **Password** | `root` *(kosongkan jika pakai XAMPP bawaan)* |

---

## Akun Dummy untuk Testing
* **Admin:** `admin` / `admin123`
* **Kasir:** `kasir1` / `kasir123`

## Aturan Kerja Git
1. Clone repositori:
   ```bash
   git clone <URL_REPO_GITHUB>
   cd pos-java-swing
   ```
2. Buat dan pindah ke branch masing-masing (jangan langsung edit di `main`):
   ```bash
   git checkout -b feat/nama-fitur
   ```
3. Sebelum mulai coding tiap hari, tarik update terbaru dari `main`:
   ```bash
   git pull origin main
   ```

## Dokumentasi Database
Penjelasan lengkap seluruh tabel, field, dan aturan relasi tersedia di `docs/Brief_Database_ERD_POS_3Role.docx`.