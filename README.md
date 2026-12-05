<div align="center">

# 🍽️ KantinKu — Sistem Pemesanan Kantin Kampus

**Aplikasi Pemesanan Makanan & Minuman Kantin Kampus Terintegrasi (Pembeli, Penjual, & Monitor Antrian)**

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)
![MySQL](https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![BCrypt](https://img.shields.io/badge/Security-BCrypt-2E7D32?style=for-the-badge)

*Proyek Mata Kuliah Pemrograman Berorientasi Objek (PBO)*

</div>

---

## 📑 Daftar Isi

1. [Tentang Aplikasi](#-tentang-aplikasi)
2. [Fitur Utama](#-fitur-utama)
3. [Alur Kerja Sistem](#-alur-kerja-sistem)
4. [Teknologi & Pustaka yang Digunakan](#-teknologi--pustaka-yang-digunakan)
5. [Arsitektur & Penerapan Konsep PBO](#-arsitektur--penerapan-konsep-pbo)
6. [Struktur Proyek](#-struktur-proyek)
7. [Struktur Database](#-struktur-database)
8. [Panduan Instalasi hingga Aplikasi Berjalan](#-panduan-instalasi-hingga-aplikasi-berjalan)
9. [Pengujian Sistem (Testing)](#-pengujian-sistem-testing)
10. [Pemecahan Masalah (Troubleshooting)](#-pemecahan-masalah-troubleshooting)
11. [Tim Pengembang](#-tim-pengembang)

---

## 💡 Tentang Aplikasi

**KantinKu** adalah aplikasi sistem pemesanan makanan dan minuman untuk kantin kampus yang dirancang agar proses transaksi antara **mahasiswa/pembeli** dan **pengelola kantin/penjual** menjadi lebih cepat, tertata, dan transparan.

Di kantin kampus konvensional, antrean sering menumpuk saat jam istirahat karena pembeli harus menunggu giliran memesan secara manual, mencatat pesanan di kertas, hingga menanyakan apakah makanannya sudah jadi. **KantinKu** menyelesaikan masalah tersebut dengan menghadirkan **tiga jendela aplikasi yang saling terhubung secara *real-time*** melalui satu database MySQL:

1. **Aplikasi Pembeli (`KantinKuPembeliView`)** — Tempat pembeli melihat daftar menu beserta foto dan stok, memilih pesanan ke keranjang, melakukan pembayaran, mencetak/menyimpan struk, serta memantau status pesanannya tanpa perlu repot membuat akun.
2. **Dashboard Penjual (`SellerDashboardFrame`)** — Tempat pengelola kantin mengelola akun toko, menerima dan memperbarui status pesanan masuk, memverifikasi pembayaran, melihat riwayat transaksi, serta menambah/mengubah/menghapus menu dan stok.
3. **Monitor Antrian (`AntrianFrame`)** — Layar tampilan antrean publik (cocok dipasang di layar TV/monitor kantin) yang menampilkan daftar pesanan aktif beserta *progress bar* tahap pembuatannya secara otomatis.

> **ℹ️ Catatan Mengenai Nama Repositori:**
> Repositori ini awalnya dikembangkan dari konsep sistem pemesanan kantin berbasis web, kemudian dibangun ulang dan dikembangkan menjadi **aplikasi desktop Java Swing terintegrasi MySQL (`KantinKuApp`)** sebagai proyek mata kuliah **Pemrograman Berorientasi Objek (PBO)**.

---

## ✨ Fitur Utama

### 1. 🛒 Modul Pembeli (`app.Main`)
Dirancang agar siapa saja dapat langsung memesan dengan mudah tanpa perlu login:
- **Halaman Beranda:** Tampilan sambutan yang ramah dengan tombol akses cepat ke katalog menu dan status pesanan.
- **Katalog Menu Interaktif:**
  - Menampilkan foto menu, nama, deskripsi, harga, kategori (**Makanan** & **Minuman**), serta sisa **stok** secara *real-time*.
  - Dilengkapi fitur **pencarian menu** dan **filter kategori**.
  - Validasi stok otomatis (menu dengan stok habis tidak dapat dipesan melebihi ketersediaan).
- **Keranjang Belanja:**
  - Menambah, mengurangi, atau menghapus item pesanan.
  - Menambahkan **catatan khusus per item** (misalnya: *"tidak pedas"*, *"es sedikit"*).
  - Indikator jumlah item (*badge*) di tab keranjang yang diperbarui otomatis.
- **Checkout & Pilihan Pembayaran:**
  - Pembeli cukup mengisi **Nama** dan **Nomor HP** tanpa perlu registrasi akun.
  - Mendukung 3 metode pembayaran:
    - **QRIS** (menampilkan gambar kode QR untuk dipindai).
    - **Transfer Bank / Virtual Account**.
    - **Tunai / COD** (bayar di tempat saat mengambil pesanan).
- **Struk Pembelian Digital:**
  - Struk otomatis dibuat setelah checkout berhasil.
  - Dapat disimpan sebagai file teks (`.txt`) ke komputer sebagai bukti pengambilan pesanan.
- **Pelacakan "Pesanan Saya" & Sinkronisasi Otomatis:**
  - Pembeli dapat melihat status pesanannya (`Menunggu konfirmasi` → `Diproses` → `Siap Diambil` → `Selesai`).
  - Data menu, stok, dan status pesanan otomatis disinkronkan dengan database setiap **1,5 detik**.

---

### 2. 🏪 Modul Penjual (`app.MainPenjual`)
Khusus untuk pengelola/kasir kantin dengan akses yang dilindungi autentikasi:
- **Autentikasi Akun Penjual (BCrypt):**
  - **Login** menggunakan *username* atau *email*.
  - **Registrasi Akun Toko Baru** dengan validasi keamanan (username 4–12 karakter alfanumerik, format email valid, password minimal 8 karakter kombinasi huruf & angka).
  - **Reset Password** menggunakan email terdaftar.
  - Seluruh password dienkripsi menggunakan algoritma **BCrypt** (mendukung format hash `$2y$` maupun `$2a$`).
- **Ringkasan Statistik Dashboard:** Menampilkan jumlah pesanan masuk, status aktif, dan informasi toko secara ringkas.
- **Manajemen Pesanan Masuk:**
  - Pencarian pesanan berdasarkan **ID Pesanan** atau **Nama Pembeli**, serta filter berdasarkan status.
  - Pembaruan status pesanan satu klik:
    `Menunggu konfirmasi` ➔ `Diproses` ➔ `Siap Diambil` ➔ `Selesai` (atau `Dibatalkan`).
  - Saat status diubah menjadi **`Diproses`**, sistem secara otomatis memverifikasi pembayaran QRIS/Transfer yang menunggu atau menandai pembayaran COD berhasil dalam satu transaksi database yang aman (*ACID transaction*).
  - Setiap perubahan status pesanan dan status pembayaran tercatat otomatis ke tabel riwayat.
- **Riwayat Pesanan:** Daftar seluruh pesanan yang telah selesai diambil beserta metode pembayaran, rincian item, catatan pembeli, dan total harga.
- **Manajemen Katalog Menu (CRUD):**
  - **Tambah Menu Baru**, **Edit Menu**, **Ubah Stok**, dan **Hapus Menu**.
  - **Aktifkan / Nonaktifkan Menu** (menu nonaktif otomatis disembunyikan dari layar pembeli tanpa menghapus datanya).
  - Mendukung pemilihan gambar menu dari komputer.

---

### 3. 📺 Modul Monitor Antrian (`app.MainAntri`)
- Menampilkan seluruh pesanan yang masih aktif (`Menunggu konfirmasi`, `Diproses`, dan `Siap Diambil`).
- Dilengkapi **Progress Bar visual** untuk memudahkan pembeli melihat sejauh mana pesanannya sedang disiapkan.
- Melakukan **auto-refresh setiap 1,5 detik** sehingga perubahan dari Dashboard Penjual langsung tampil tanpa perlu menekan tombol *refresh*.

---

## 🔄 Alur Kerja Sistem

```mermaid
flowchart LR
    A["👤 Pembeli<br/>(app.Main)"] -->|"1. Pilih Menu & Checkout<br/>(Kurangi Stok + Buat Pesanan)"| DB[("🗄️ Database MySQL<br/>db_kantinkudesktop")]
    DB -->|"2. Sinkronisasi Real-Time"| B["🏪 Penjual<br/>(app.MainPenjual)"]
    B -->|"3. Proses & Update Status<br/>(Diproses → Siap Diambil → Selesai)"| DB
    DB -->|"4. Tampil Otomatis"| C["📺 Monitor Antrian<br/>(app.MainAntri)"]
    DB -->|"5. Update Status & Struk"| A
```

**Ringkasan Alur Transaksi:**
1. Pembeli memilih menu, mengisi nama & nomor HP, lalu melakukan checkout. Dalam **satu transaksi JDBC**, sistem mengecek stok, mengurangi stok menu, menyimpan pesanan, detail item, data pembayaran, serta riwayat status awal.
2. Pesanan langsung muncul di **Dashboard Penjual** dan **Monitor Antrian**.
3. Penjual memproses pesanan (status menjadi `Diproses` → `Siap Diambil`), lalu pembeli melihat notifikasi status di tab **Pesanan Saya** maupun di **Monitor Antrian**.
4. Pembeli mengambil pesanan di kantin dengan menunjukkan struk, kemudian penjual menandai pesanan sebagai `Selesai`.

---

## 🛠️ Teknologi & Pustaka yang Digunakan

| Komponen | Teknologi / Pustaka | Fungsi |
| :--- | :--- | :--- |
| **Bahasa Pemrograman** | Java SE (JDK 17 atau lebih baru) | Bahasa utama pengembangan aplikasi |
| **Antarmuka Grafis (GUI)** | Java Swing (`javax.swing`) & AWT | Membangun jendela Pembeli, Penjual, dan Antrian |
| **Database** | MySQL / MariaDB (XAMPP / Laragon) | Penyimpanan terpusat seluruh data aplikasi |
| **Driver Database** | `mysql-connector-j-9.5.0.jar` | Menghubungkan Java ke MySQL melalui JDBC |
| **Keamanan Password** | `bcrypt-0.10.2.jar` & `bytes-1.5.0.jar` | Enkripsi (*hashing*) dan verifikasi password penjual |
| **Skrip Peluncur (Windows)** | Batch Script (`.bat`) | Memudahkan kompilasi dan menjalankan aplikasi 1 klik |

> Seluruh pustaka eksternal (`.jar`) sudah tersedia di dalam folder `KantinKuApp/lib/`, sehingga Anda **tidak perlu mengunduh dependensi tambahan secara manual**.

---

## 🏛️ Arsitektur & Penerapan Konsep PBO

Aplikasi ini dibangun menggunakan pola arsitektur berlapis (**MVC + Service + DAO**) untuk menjaga kode tetap rapi, terstruktur, dan mudah dipelihara:

- **`models`** — Representasi entitas objek dunia nyata (*Encapsulation*), seperti `Menu`, `MenuItem`, `Pesanan`, `DetailPesanan`, `ItemKeranjang`, `Pembayaran`, `Pembeli`, `Account`, `RiwayatStatusPesanan`, dan `RiwayatStatusPembayaran`.
- **`dao.impl`** — *Data Access Object* yang memisahkan seluruh query SQL/JDBC dari logika tampilan (`MenuDAOImpl`, `PesananDAOImpl`, `PembayaranDAOImpl`, `UserDAOImpl`, `StrukRepository`, dll.).
- **`services`** — Menangani aturan bisnis (*Business Logic*), seperti validasi registrasi & autentikasi (`SellerAuthService`), pengelolaan keranjang (`Keranjang`), pembuatan format struk (`Struk`), serta sinkronisasi katalog & pesanan bersama (`KatalogBersama`, `PesananBersama`, `SellerDataStore`).
- **`controllers`** — Jembatan antara tampilan (*Views*) dan layanan (*Services*): `PembeliController`, `PenjualController`, dan `AntrianController`.
- **`views`** — Lapisan antarmuka pengguna berbasis Swing yang dipisahkan per modul (`views.pembeli`, `views.penjual`, `views.antri`).
- **`config`** — Pengelolaan koneksi database terpusat (`DatabaseConnection`, `DatabaseConfig`, `DatabaseStartup`, `AppConfig`) sehingga tidak ada duplikasi konfigurasi koneksi di tiap tabel.
- **`util`** — Utilitas bersama seperti `BcryptPasswordHasher`, `JendelaUtil`, dan `SearchFieldUtil`.

---

## 📁 Struktur Proyek

```text
KantinKu---Sistem-Pemesanan-Kantin-Kampus-Berbasis-Web/
│
├── db_kantinkudesktop.sql         # File dump SQL lengkap (struktur 7 tabel + data awal + trigger)
├── run-pembeli.bat                # Skrip 1-klik untuk kompilasi & jalankan Aplikasi Pembeli
├── run-penjual.bat                # Skrip 1-klik untuk kompilasi & jalankan Dashboard Penjual
├── run-antri.bat                  # Skrip 1-klik untuk kompilasi & jalankan Monitor Antrian
├── README.md                      # Dokumentasi utama proyek (file ini)
│
└── KantinKuApp/                   # Direktori utama aplikasi Java
    ├── images/                    # Kumpulan gambar menu & QRIS
    ├── lib/                       # Pustaka JAR (MySQL Connector/J, BCrypt, Bytes)
    ├── sql/                       # Skrip migrasi tambahan untuk database versi lama
    ├── tests/                     # Kelas pengujian sistem (TestRunner, dll.)
    ├── README-INTEGRASI.md        # Catatan teknis integrasi MySQL
    └── src/                       # Kode sumber Java
        ├── app/                   # Entry point (Main, MainPenjual, MainAntri, KantinKuDesktopApp)
        ├── config/                # Konfigurasi & inisialisasi koneksi MySQL
        ├── controllers/           # Controller Pembeli, Penjual, dan Antrian
        ├── dao/impl/              # Implementasi akses database (DAO / Repository)
        ├── images/                # Aset gambar yang dimuat di classpath runtime
        ├── models/                # Kelas Model / Entitas data
        ├── services/              # Layanan logika bisnis (Auth, Keranjang, Struk, dll.)
        ├── util/                  # Utilitas keamanan & komponen UI
        └── views/                 # Antarmuka Swing (antri/, pembeli/, penjual/)
```

---

## 🗄️ Struktur Database

Aplikasi terhubung ke database MySQL/MariaDB bernama **`db_kantinkudesktop`** yang terdiri dari **7 tabel utama** dan **1 trigger otomatis**:

| No | Nama Tabel | Fungsi |
| :-: | :--- | :--- |
| 1 | `users` | Menyimpan data akun penjual (`username`, `email`, `password` terenkripsi BCrypt, `role`). |
| 2 | `menu` | Menyimpan daftar menu makanan/minuman (`nama`, `deskripsi`, `kategori`, `harga`, `gambar`, `aktif`, `stok`). |
| 3 | `detail_pemesanan` | Menyimpan data utama setiap transaksi pemesanan (`nama_pembeli`, `no_hp_pembeli`, `catatan`, `tanggal_pemesanan`, `status`, `total_jumlah`, `tracking_token`). |
| 4 | `order_item` | Menyimpan rincian item menu yang dibeli pada setiap pesanan beserta jumlah, harga satuan, subtotal, dan catatan per item. |
| 5 | `pembayaran` | Menyimpan metode pembayaran (`QRIS`, `Tunai / COD`, `Transfer`) dan status verifikasi pembayarannya. |
| 6 | `riwayat_status_pesanan` | Mencatat log historis setiap perubahan status pesanan beserta waktu perubahannya. |
| 7 | `riwayat_status_pembayaran` | Mencatat log historis setiap perubahan status pembayaran beserta waktu perubahannya. |

> **⚙️ Trigger Otomatis (`trg_order_item_sync_catatan`):**
> Secara otomatis menggabungkan catatan dari setiap item di tabel `order_item` ke kolom `catatan` pada tabel `detail_pemesanan` agar penjual mudah membaca seluruh permintaan khusus pembeli.

---

## 🚀 Panduan Instalasi hingga Aplikasi Berjalan

Ikuti langkah-langkah berikut secara berurutan. Panduan ini disusun agar mudah diikuti bahkan jika Anda baru pertama kali menjalankan proyek Java + MySQL.

### Prasyarat (Software yang Harus Terpasang)

Pastikan di komputer Anda sudah terpasang:
1. **Java Development Kit (JDK) versi 17 atau lebih baru**
   - Unduh dari [Adoptium Temurin](https://adoptium.net/) atau [Oracle JDK](https://www.oracle.com/java/technologies/downloads/).
   - **Cara mengecek:** Buka **Command Prompt (CMD)** atau **PowerShell**, lalu ketik:
     ```bash
     java -version
     javac -version
     ```
     Pastikan keduanya menampilkan versi `17` atau lebih tinggi (misal `17.0.x`, `21.0.x`).
2. **MySQL / MariaDB Server** (paling mudah menggunakan **XAMPP** atau **Laragon**)
   - Unduh XAMPP di [apachefriends.org](https://www.apachefriends.org/).
3. *(Opsional)* **Git** untuk meng-clone repositori, atau cukup unduh langsung sebagai file ZIP dari GitHub.

---

### Langkah 1: Unduh Proyek

Pilih salah satu cara berikut:

- **Cara A — Menggunakan Git:**
  ```bash
  git clone https://github.com/raniasyifa-ux/KantinKu---Sistem-Pemesanan-Kantin-Kampus-Berbasis-Web.git
  cd KantinKu---Sistem-Pemesanan-Kantin-Kampus-Berbasis-Web
  ```
- **Cara B — Download ZIP (Tanpa Git):**
  1. Klik tombol hijau **`<> Code`** di halaman GitHub repositori ini.
  2. Pilih **Download ZIP**.
  3. Ekstrak file ZIP tersebut ke folder pilihan Anda (misalnya `Documents\PROYEK PBO`).

---

### Langkah 2: Menyiapkan Database MySQL

1. Buka **XAMPP Control Panel**.
2. Klik tombol **Start** pada modul **Apache** dan **MySQL** hingga keduanya berwarna hijau.
3. Buka browser dan kunjungi **`http://localhost/phpmyadmin`**.
4. Di panel kiri, klik **New** (Baru) untuk membuat database baru:
   - Isi nama database dengan tepat: **`db_kantinkudesktop`**
   - Klik **Create** (Buat).
5. Pastikan database `db_kantinkudesktop` sedang terpilih, lalu klik tab **Import** (Impor) di bagian atas.
6. Klik **Choose File** (Pilih File), lalu arahkan ke file **`db_kantinkudesktop.sql`** yang berada di folder utama proyek ini.
7. Gulir ke bawah lalu klik tombol **Import** / **Go**.
8. Jika muncul pesan sukses berwarna hijau dan 7 tabel muncul di daftar, berarti database siap digunakan!

> **💡 Catatan:** File `db_kantinkudesktop.sql` sudah mencakup seluruh kolom terbaru (termasuk `no_hp_pembeli` dan `stok`). Anda **tidak perlu** menjalankan file migrasi di `KantinKuApp/sql/mysql_add_buyer_phone_and_menu_stock.sql` kecuali Anda sedang memperbarui database versi lama.

---

### Langkah 3: Konfigurasi Koneksi Database *(Opsional)*

Secara bawaan (*default*), aplikasi sudah dikonfigurasi untuk langsung terhubung ke pengaturan standar **XAMPP**:
- **Host & Port:** `localhost:3306`
- **Nama Database:** `db_kantinkudesktop`
- **Username:** `root`
- **Password:** *(kosong)*

Jika MySQL di komputer Anda menggunakan pengaturan default XAMPP di atas, **Anda bisa langsung melewati langkah ini dan lanjut ke Langkah 4!**

Namun, jika MySQL Anda memakai **username atau password khusus**, atur melalui *Environment Variable* di PowerShell sebelum menjalankan aplikasi:
```powershell
$env:KANTINKU_MYSQL_USERNAME = "username_mysql_anda"
$env:KANTINKU_MYSQL_PASSWORD = "password_mysql_anda"
```
*(Atau melalui Java system properties: `-Dkantinku.mysql.jdbcUrl=... -Dkantinku.mysql.username=... -Dkantinku.mysql.password=...`)*

---

### Langkah 4: Menjalankan Aplikasi

Anda dapat menjalankan **satu, dua, atau ketiga jendela sekaligus** untuk mencoba sinkronisasi secara *real-time*!

#### ✅ Cara 1: Klik Ganda Skrip `.bat` (Paling Mudah — Khusus Windows)
Buka folder utama proyek di File Explorer, lalu klik ganda file sesuai modul yang ingin dibuka:
- **`run-pembeli.bat`** ➔ Membuka jendela **Aplikasi Pembeli** (`app.Main`)
- **`run-penjual.bat`** ➔ Membuka jendela **Login & Dashboard Penjual** (`app.MainPenjual`)
- **`run-antri.bat`** ➔ Membuka jendela **Monitor Antrian** (`app.MainAntri`)

Skrip tersebut akan otomatis mengompilasi seluruh kode Java ke folder `KantinKuApp/out` lalu langsung menjalankan aplikasinya.

---

#### 💻 Cara 2: Melalui Terminal (PowerShell / CMD)
Buka PowerShell di dalam folder **`KantinKuApp`**, lalu jalankan perintah kompilasi sekali saja:

```powershell
# 1. Buat folder output dan kompilasi seluruh kode sumber
New-Item -ItemType Directory -Force -Path .\out | Out-Null
javac --release 17 -encoding UTF-8 -cp ".\lib\*" -d .\out (Get-ChildItem -Recurse -Filter *.java -Path .\src | ForEach-Object { $_.FullName })
```

Setelah kompilasi berhasil tanpa error, jalankan modul yang diinginkan:

```powershell
# Jalankan Aplikasi Pembeli
java -cp "out;src;lib/*" app.Main

# Jalankan Dashboard Penjual
java -cp "out;src;lib/*" app.MainPenjual

# Jalankan Monitor Antrian
java -cp "out;src;lib/*" app.MainAntri
```
> **Catatan untuk pengguna macOS / Linux:** Ganti tanda titik koma (`;`) pada `-cp` menjadi titik dua (`:`), contoh: `java -cp "out:src:lib/*" app.Main`.

---

#### 🧩 Cara 3: Melalui Visual Studio Code
1. Pastikan ekstensi **Extension Pack for Java** sudah terpasang di VS Code.
2. Buka folder proyek di VS Code (file `.vscode/settings.json` sudah dikonfigurasi agar mengenali seluruh JAR di `KantinKuApp/lib`).
3. Buka salah satu file entry point di `KantinKuApp/src/app/`:
   - `Main.java` (Pembeli)
   - `MainPenjual.java` (Penjual)
   - `MainAntri.java` (Monitor Antrian)
4. Klik tombol **Run** di atas method `main(String[] args)`.

---

### 🔐 Masuk ke Dashboard Penjual

Saat membuka `run-penjual.bat`, Anda akan melihat halaman **Login Penjual**:
- Anda dapat langsung klik **"Daftarkan toko"** untuk membuat akun penjual baru Anda sendiri (hanya perlu username 4–12 karakter, email, dan password minimal 8 karakter berisi huruf & angka).
- Data akun akan tersimpan aman di tabel `users` dengan enkripsi BCrypt.

---

## 🧪 Pengujian Sistem (Testing)

Proyek ini menyediakan kelas pengujian di folder `KantinKuApp/tests/` untuk memverifikasi koneksi database, DAO, dan fungsi layanan:

```powershell
# Jalankan dari dalam folder KantinKuApp (setelah kompilasi src)
javac --release 17 -encoding UTF-8 -cp "out;lib/*" -d out tests/*.java
java -cp "out;src;lib/*" tests.TestRunner
```
Jika semua berjalan normal, terminal akan menampilkan pesan:
`ALL BASIC FUNCTIONS PASSED SUCCESSFULLY!`

---

## 🔧 Pemecahan Masalah (Troubleshooting)

| Masalah yang Muncul | Penyebab | Solusi |
| :--- | :--- | :--- |
| `'javac' is not recognized as an internal or external command` | JDK belum terpasang atau belum ditambahkan ke `PATH` Windows. | Install JDK 17+ dan pastikan folder `bin` JDK (misal `C:\Program Files\Java\jdk-17\bin`) masuk ke *System Environment Variables* `PATH`, lalu buka ulang terminal. |
| `Aplikasi tidak dapat terhubung ke MySQL` | Layanan MySQL di XAMPP belum dinyalakan atau nama database salah. | Pastikan **MySQL** di XAMPP berstatus **Running (hijau)** dan database bernama tepat `db_kantinkudesktop`. |
| `Access denied for user 'root'@'localhost'` | MySQL Anda menggunakan password, bukan kosong. | Atur environment variable `KANTINKU_MYSQL_PASSWORD` sesuai password MySQL Anda sebelum menjalankan aplikasi. |
| Gambar menu atau QRIS tidak muncul | Folder `src` tidak ikut dimasukkan dalam *classpath* saat menjalankan `java`. | Pastikan perintah menjalankan aplikasi menyertakan `src` di `-cp`, yaitu: `java -cp "out;src;lib/*" app.Main`. |
| Error `Duplicate column name 'no_hp_pembeli'` saat import SQL | Menjalankan file migrasi lama setelah mengimpor `db_kantinkudesktop.sql`. | Cukup impor `db_kantinkudesktop.sql` saja; file di `KantinKuApp/sql/` tidak perlu dijalankan lagi. |

---

## 👥 Tim Pengembang

Proyek ini disusun oleh **Kelompok 1** untuk memenuhi tugas mata kuliah **Pemrograman Berorientasi Objek (PBO)**:

| No | Nama Anggota | NIM |
| :-: | :--- | :--- |
| 1 | Rania Syifa | 25071101294 |
| 2 | Gledis Naomi Marsella | 25071101301 |
| 3 | Fatih Hamzah Zulkarnain | 25071306040 |
| 4 | Sang Prabu Warku Dhara | 25071207847 |
| 5 | Muhammad Hujjatul Isdihar | 25071305930 |

---

<div align="center">
  <sub>Dibuat dengan ❤️ oleh Tim KantinKu — Tugas Proyek Pemrograman Berorientasi Objek (PBO)</sub>
</div>
