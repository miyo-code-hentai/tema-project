# TeMa — E-Commerce Desktop (Java Swing)

## 1. Struktur Project

```
TeMa/
├── pom.xml                          <- parent POM (dependencyManagement terpusat)
├── sql/
│   ├── schema.sql                   <- skema dasar (WAJIB dijalankan pertama)
│   ├── schema_v2_additions.sql      <- migrasi fitur v2 (wishlist, alamat, promo, dst)
│   └── schema_v3_additions.sql      <- migrasi fitur v3 (PIN TeMa Pay, bayar tagihan)
├── tema-common/                     <- shared module
│   └── com.tema.common.
│         ├── model/       (POJO + DTO: ProductSummary, CartItem, PageResult, dll)
│         ├── dao/         (akses database, PreparedStatement only)
│         ├── db/          (DatabaseConnection via HikariCP, DBConfig)
│         ├── config/      (AppConfig - loader konfigurasi eksternal)
│         ├── exception/   (custom exception: InsufficientBalanceException, InvalidPinException, dst)
│         ├── service/     (TransactionService - checkout/topup/transfer/bayar tagihan transaksional)
│         ├── ui/          (TemaPayPanel - reusable di 3 app)
│         └── util/        (PasswordUtil, ValidationUtil, ThemeManager)
├── tema-user/       <- aplikasi TeMa (customer)
├── tema-merchant/   <- aplikasi TeMa Merchant
└── tema-admin/      <- aplikasi TeMa Admin
```

## 2. v3 — Perubahan Terbaru

- **Popup "Tambah/Edit Produk" (Merchant) didesain ulang jadi persegi panjang HORIZONTAL**
  (`ProductFormDialog`, 760x420, 2 kolom: info utama di kiri, deskripsi & gambar di kanan) —
  menggantikan form vertikal panjang yang lama supaya muat penuh di layar laptop tanpa scroll.
- **TeMa Pay sekarang daftar SEKALI per akun (per user), bukan per wallet.**
  PIN 6 digit disimpan di tabel `tema_pay_accounts` (key: `user_id`, bukan wallet id).
  Kalau kamu daftar TeMa Pay di aplikasi TeMa (user), dan belakangan juga daftar jadi
  merchant, kamu **tidak perlu daftar TeMa Pay lagi** di TeMa Merchant — PIN yang sama
  otomatis berlaku untuk wallet toko kamu (`TemaPayPanel` menerima parameter
  `registrationUserId` yang selalu merujuk ke user_id pemilik, bukan owner_id wallet).
- **PIN wajib untuk setiap transaksi yang MENGELUARKAN saldo**: checkout, transfer,
  dan bayar tagihan semuanya minta PIN dulu (diverifikasi lewat `TemaPayAccountDAO.verifyPin`,
  dilempar sebagai `InvalidPinException`). Top up TIDAK perlu PIN karena tidak ada saldo yang keluar.
- **Fitur baru: Bayar Tagihan** (tab "Bayar Tagihan" di TeMa user) — simulasi PPOB
  seperti di GoPay/OVO: bayar listrik (PLN), air (PDAM), pulsa, internet, BPJS, dst.
  Uangnya masuk ke **wallet platform milik admin** (`owner_type='ADMIN', owner_id=0`),
  seolah-olah TeMa juga berbisnis sebagai penyedia layanan tagihan, bukan cuma marketplace.
  Bisa dilihat di tab "TeMa Pay Platform" (Admin) dan stat card "Revenue Tagihan (PPOB)"
  di dashboard admin.

**Migrasi database baru**: jalankan `sql/schema_v3_additions.sql` setelah v1 & v2.

## 3. Status Fitur (lengkap)

**TeMa (User):**
- Register/Login, edit profil, ganti password, **lupa password (OTP simulasi)**
- Browse produk: filter kategori (checkbox), **filter rentang harga**, **sorting**
  (terbaru/termurah/termahal/rating tertinggi), toggle "hanya tersedia", **pagination**
- Detail produk: rating radio-button, review, **balasan merchant terlihat**, **wishlist (♡/❤)**
- Keranjang & checkout (potong stok otomatis, **wajib PIN TeMa Pay**, harga promo otomatis dipakai)
- **Wishlist** (tab terpisah)
- **Multi alamat pengiriman** (tambah/hapus/jadikan utama)
- Riwayat pesanan + beri rating untuk pesanan "selesai"
- **Notifikasi in-app** (badge jumlah belum dibaca, terisi otomatis saat merchant update status pesanan atau admin broadcast)
- **TeMa Pay: daftar sekali (bikin PIN 6 digit)**, saldo, top up (tanpa PIN), transfer (**wajib PIN**), riwayat transaksi, export CSV, ganti PIN di tab Profil
- **Bayar Tagihan** (PPOB simulasi): listrik/air/pulsa/internet/BPJS, wajib PIN, uang masuk ke wallet platform admin

**TeMa Merchant:**
- Login pakai akun TeMa yang sama, redirect ke form daftar toko kalau belum merchant
- **Toko harus di-approve admin dulu** sebelum bisa login penuh & produknya muncul ke publik
- CRUD produk, **atur promo produk** (harga promo + periode aktif)
- Kelola pesanan masuk, update status (otomatis kirim notifikasi ke buyer)
- Lihat review masuk + **balas review**
- Dashboard: total penjualan, produk terlaris (JFreeChart), **laporan penjualan per periode + export CSV**
- Edit profil toko & pribadi, **TeMa Pay toko otomatis aktif** (pakai PIN yang sama dengan akun TeMa pribadinya, tidak perlu daftar ulang), transfer (wajib PIN), riwayat

**TeMa Admin:**
- Login terpisah
- Dashboard: total user/merchant/transaksi/revenue/rating, tren revenue bulanan,
  **top merchant by revenue**, **pertumbuhan user per bulan**, **revenue tagihan (PPOB)** (semua JFreeChart)
- **Approval merchant baru** (approve/reject toko pending)
- Kelola kategori master (CRUD)
- Monitoring & nonaktifkan akun user, monitoring merchant
- Monitoring semua transaksi TeMa Pay platform
- **TeMa Pay Platform**: wallet khusus admin yang menampung hasil pembayaran tagihan user (PPOB)
- Moderasi review
- **Broadcast pengumuman** ke semua user (otomatis jadi notifikasi in-app)
- **Audit log** — semua aksi admin (approve/reject toko, aktif/nonaktifkan user, hapus kategori/review, broadcast) tercatat dengan admin ID + waktu

**Peningkatan teknis:**
- **Connection pooling** (HikariCP) menggantikan `DriverManager` langsung
- **Logging terstruktur** (SLF4J + Logback) menggantikan `printStackTrace()`, log tersimpan di `logs/tema.log` (rolling harian)
- **Konfigurasi eksternal**: kredensial DB & pool size bisa di-override lewat `config/application.properties` di working directory, tanpa rebuild
- **Custom exceptions**: `InsufficientBalanceException`, `OutOfStockException`, `DuplicateEntryException`, `MerchantNotApprovedException`, `InvalidPinException` (semua extends `SQLException` supaya kompatibel dengan kode lama)
- **Pagination**: `ProductDAO.browsePaged()` + `PageResult<T>` generik, dipakai di halaman Belanja
- **Unit test (JUnit 5)**: `ValidationUtilTest`, `PasswordUtilTest`, `ProductSummaryTest`, `PageResultTest` — semuanya test logic murni tanpa perlu koneksi database

## 4. Setup Database

Jalankan **dua file SQL secara berurutan**:

```sql
-- 1. Skema dasar
SOURCE sql/schema.sql;

-- 2. Migrasi fitur tambahan (wishlist, alamat, OTP, notifikasi, promo, approval, dll)
SOURCE sql/schema_v2_additions.sql;
```

Kalau kamu sudah pernah menjalankan `schema.sql` sebelumnya (dari versi project yang lama),
cukup jalankan `schema_v2_additions.sql` saja di database yang sudah ada.

Buat user MySQL khusus untuk aplikasi (jangan pakai root langsung):
```sql
CREATE USER 'tema_app'@'localhost' IDENTIFIED BY 'tema123';
GRANT ALL PRIVILEGES ON tema_db.* TO 'tema_app'@'localhost';
FLUSH PRIVILEGES;
```

Buat akun admin (password di-hash dulu lewat `PasswordUtil`):
```
mvn -pl tema-common exec:java -Dexec.mainClass=com.tema.common.util.PasswordUtil -Dexec.args=admin123
```
lalu:
```sql
INSERT INTO admins (username, password_hash) VALUES ('admin', '<hasil_hash>');
```

## 5. Konfigurasi

Default konfigurasi ada di `tema-common/src/main/resources/application.properties`
(ikut ter-bundle di jar). **Untuk override tanpa rebuild**, buat file
`config/application.properties` di folder tempat kamu menjalankan aplikasi:

```properties
db.host=localhost
db.port=3306
db.name=tema_db
db.user=tema_app
db.password=tema123
db.pool.maxSize=10
db.pool.minIdle=2
```

Kalau error `Access denied for user ...`, cek lagi username/password di sini
sudah sama dengan yang kamu buat di step CREATE USER.

## 6. Cara Menjalankan (VS Code)

1. Install **Extension Pack for Java** + **Maven for Java**.
2. Buka folder `TeMa/` di VS Code (yang ada `pom.xml` parent).
3. Panel Maven → klik kanan `tema-parent` → **Reload Project** (download dependency).
4. Jalankan tiap app:
   ```
   mvn -pl tema-common install
   mvn -pl tema-user compile exec:java -Dexec.mainClass=com.tema.user.App
   mvn -pl tema-merchant compile exec:java -Dexec.mainClass=com.tema.merchant.App
   mvn -pl tema-admin compile exec:java -Dexec.mainClass=com.tema.admin.App
   ```
   atau klik tombol **Run** di atas method `main` masing-masing `App.java`.
5. Build jar executable: `mvn clean package` → hasil di `target/*-jar-with-dependencies.jar` tiap module.
6. Jalankan test: `mvn -pl tema-common test`

## 7. Alur Coba Pakai yang Disarankan

1. **TeMa Admin**: login admin → buat beberapa kategori di "Kategori Master".
2. **TeMa (user)**: register akun baru → login.
3. **TeMa (user)**: buka tab "TeMa Pay" → daftar TeMa Pay (bikin PIN 6 digit) →
   top up saldo (tidak perlu PIN).
4. **TeMa Merchant**: login pakai akun yang sama → isi form daftar toko →
   status toko masih **pending**, belum bisa masuk penuh.
5. **TeMa Admin**: tab "Approval Merchant" → approve toko yang baru daftar.
6. **TeMa Merchant**: login lagi → sekarang bisa masuk → cek tab "TeMa Pay" (sudah
   otomatis aktif, tidak perlu daftar ulang) → tambah produk lewat popup horizontal baru,
   atur promo kalau mau.
7. **TeMa (user)**: browse produk (coba filter harga/kategori/sort) →
   tambah ke wishlist atau keranjang → checkout (masukkan PIN TeMa Pay).
8. **TeMa (user)**: coba tab "Bayar Tagihan" → pilih PLN/PDAM/pulsa → bayar (masukkan PIN).
9. **TeMa Admin**: cek tab "TeMa Pay Platform" & stat card "Revenue Tagihan (PPOB)" di Dashboard
   — saldo & statistik harus bertambah sesuai pembayaran tagihan tadi.
10. **TeMa Merchant**: update status pesanan jadi "selesai" (buyer otomatis dapat notifikasi).
11. **TeMa (user)**: cek tab Notifikasi → cek Riwayat Pesanan → beri rating produk.
12. **TeMa Merchant**: balas review di tab Ulasan.
13. **TeMa Admin**: coba broadcast pengumuman, cek Audit Log, cek Dashboard (top merchant, growth user).

## 8. Alasan Desain (untuk laporan)

- **Maven multi-module + `tema-common`**: DRY — model/DAO/service/util reusable ke 3 app tanpa duplikasi.
- **DAO Pattern + PreparedStatement**: pisah logic akses data dari UI, aman dari SQL Injection.
- **BCrypt**: password di-hash+salted, tidak pernah plaintext.
- **Akun merchant menumpang di `users`**: mencerminkan alur bisnis nyata (user bisa upgrade jadi penjual).
- **`tema_pay_wallets` polymorphic**: satu struktur wallet untuk user & merchant, transfer dicatat 2 baris (OUT/IN) untuk audit trail (double-entry style).
- **`TransactionService` dengan manual commit/rollback**: checkout mengubah 4 hal sekaligus (order, stok, saldo user, saldo merchant) — dibungkus 1 transaksi JDBC supaya atomic.
- **Keranjang tidak disimpan ke DB**: state sementara di memori, baru permanen jadi `orders` saat checkout.
- **`ProductSummary` DTO**: 1 query join sudah bawa nama toko/kategori/rating, hindari N+1 query.
- **Radio button vs checkbox vs toggle button**: dipilih sesuai sifat data — radio untuk pilihan tunggal wajib (rating), checkbox untuk pilihan jamak/opsional (filter kategori), toggle untuk status on/off (filter stok, filter user aktif, tema).
- **Approval workflow merchant**: mencegah toko abal-abal langsung jualan; produk dari toko `pending`/`rejected` otomatis disembunyikan dari `ProductDAO.browsePaged()` lewat filter `m.status = 'approved'`.
- **Custom exception extends SQLException**: `InsufficientBalanceException` dkk memberi pesan error yang jelas tanpa perlu ubah signature method yang sudah ada di seluruh codebase (karena semua sudah `throws SQLException`).
- **HikariCP**: reuse koneksi yang sudah terbuka alih-alih buka-tutup socket tiap query, penting untuk aplikasi yang sering hit database seperti dashboard/listing.
- **AppConfig dengan 2 lapis (jar default + file eksternal)**: memisahkan konfigurasi dari kode — ganti kredensial DB di server produksi tidak perlu rebuild/recompile.
- **SLF4J + Logback**: log terstruktur dengan level (INFO/ERROR) dan timestamp, tersimpan ke file harian — jauh lebih berguna untuk debugging produksi dibanding `printStackTrace()` yang cuma tampil di konsol.
- **Audit log admin**: setiap aksi sensitif (approve toko, nonaktifkan user, hapus data, broadcast) tercatat siapa & kapan — praktik umum di sistem admin panel sungguhan.
- **Notifikasi otomatis lintas app**: update status pesanan di TeMa Merchant langsung membuat baris di tabel `notifications` yang dibaca TeMa (user) — jadi contoh nyata bagaimana 3 aplikasi terpisah tetap terhubung lewat 1 database yang sama.
- **PIN TeMa Pay diikat ke `user_id`, bukan ke wallet**: mencerminkan kenyataan bahwa PIN itu punya *orang*, bukan punya *akun toko*. Ini juga yang membuat "daftar TeMa Pay sekali, otomatis berlaku di merchant" jadi mungkin — `TransactionService` cukup menelusuri `merchants.user_id` untuk tahu PIN siapa yang harus dicek saat transfer dari wallet toko.
- **Wallet platform admin (`owner_type='ADMIN', owner_id=0`)**: memakai struktur polymorphic wallet yang sudah ada (poin di atas) tanpa perlu tabel baru — pembayaran tagihan tinggal dianggap "transfer" dari wallet user ke wallet platform, dicatat dengan tipe transaksi baru (`BILL_PAYMENT`/`BILL_REVENUE`) supaya tetap bisa dibedakan dari transfer antar-user biasa di laporan.
- **PIN wajib untuk transaksi keluar, tidak untuk top up**: top up tidak menimbulkan risiko finansial ke pihak lain (uang masuk ke wallet sendiri, sumbernya simulasi), sedangkan checkout/transfer/bayar tagihan memindahkan uang ke pihak lain — jadi butuh lapisan verifikasi tambahan di luar sekadar login akun.
- **Popup produk horizontal (`ProductFormDialog`)**: form dengan banyak field kalau ditumpuk vertikal jadi sangat tinggi dan gampang kepotong di layar laptop (resolusi umum 1366x768). Membaginya jadi 2 kolom dalam dialog yang lebih lebar daripada tinggi memanfaatkan lebar layar yang biasanya berlebih dibanding tingginya.
