# TeMa — E-Commerce Desktop (Java Swing)

## 1. Struktur Project

```
TeMa/
├── pom.xml                  <- parent POM (dependencyManagement terpusat)
├── sql/schema.sql           <- script SQL lengkap (tabel + FK + index + seed kategori)
├── tema-common/              <- module shared: model, DAO, koneksi DB, util
│   └── com.tema.common.{model, dao, db, util}
├── tema-user/                 <- aplikasi TeMa (customer)
│   └── com.tema.user.{App, ui.LoginFrame, ui.RegisterFrame, ui.MainFrame}
├── tema-merchant/              <- aplikasi TeMa Merchant (lengkap)
└── tema-admin/                  <- aplikasi TeMa Admin (lengkap)
```

## 2. Modul & Package

```
tema-common: model, dao, db, service (TransactionService), ui (TemaPayPanel), util
tema-user:    cart (CartModel), ui (Login/Register/Main/Browse/Cart/OrderHistory/ProfileEdit)
tema-merchant: ui (Login/Register/Main/ProductManage/OrdersManage/Dashboard/Reviews/ProfileEdit)
tema-admin:    ui (Login/Main/Dashboard/CategoryManage/UserMerchantManage/TransactionMonitor/ReviewModeration)
```

## 3. Status Fitur

Semua fitur di brief awal sudah diimplementasikan:

**TeMa (User):**
- ✅ Register & Login, edit profil + ganti password
- ✅ Browse produk (filter kategori + search bar), detail produk (rating, review)
- ✅ Keranjang belanja & checkout (potong stok otomatis, bayar pakai TeMa Pay)
- ✅ Riwayat pesanan + beri rating/komentar (khusus produk dari order berstatus "selesai")
- ✅ TeMa Pay: saldo, top up (simulasi), transfer ke user/merchant lain, riwayat transaksi

**TeMa Merchant:**
- ✅ Login pakai akun TeMa yang sama, auto-redirect ke form daftar toko kalau belum merchant
- ✅ Edit profil toko + profil pribadi
- ✅ CRUD produk (kategori diambil dari master milik admin)
- ✅ Dashboard penjualan: total penjualan + grafik produk terlaris (JFreeChart)
- ✅ Kelola pesanan masuk (lihat item milik toko sendiri, update status)
- ✅ Lihat review masuk untuk produk mereka
- ✅ TeMa Pay: saldo toko, riwayat, transfer ke akun lain (tanpa top up manual)

**TeMa Admin:**
- ✅ Login terpisah (tabel `admins`)
- ✅ Dashboard analytics: total user/merchant/transaksi/revenue, rata-rata rating, grafik tren revenue bulanan
- ✅ Kelola kategori master (CRUD)
- ✅ Monitoring & nonaktifkan akun user, monitoring daftar merchant
- ✅ Monitoring semua transaksi TeMa Pay platform
- ✅ Moderasi review (hapus komentar melanggar)

## 4. Cara Menjalankan (Windows + VS Code)

### a. Siapkan MySQL
1. Buka MySQL Workbench / phpMyAdmin / CLI.
2. Jalankan seluruh isi `sql/schema.sql`. Ini akan membuat database `tema_db`
   beserta semua tabel dan beberapa kategori awal.
3. Buat user MySQL khusus untuk aplikasi ini (jangan pakai root langsung,
   supaya aplikasi cuma punya akses ke `tema_db` saja):
   ```sql
   CREATE USER 'tema_app'@'localhost' IDENTIFIED BY 'tema123';
   GRANT ALL PRIVILEGES ON tema_db.* TO 'tema_app'@'localhost';
   FLUSH PRIVILEGES;
   ```
   Ganti `'tema123'` dengan password yang kamu mau, lalu samakan di `DBConfig.java`
   (langkah berikutnya).
4. Buat akun admin: jalankan `com.tema.common.util.PasswordUtil` (klik kanan
   file di VS Code → Run Java, atau lewat terminal
   `mvn -pl tema-common exec:java -Dexec.mainClass=com.tema.common.util.PasswordUtil -Dexec.args=admin123`),
   copy hash yang muncul, lalu jalankan manual:
   ```sql
   INSERT INTO admins (username, password_hash) VALUES ('admin', '<hasil_hash>');
   ```

### b. Konfigurasi koneksi
Edit `tema-common/src/main/java/com/tema/common/db/DBConfig.java` —
`USER`/`PASSWORD` sudah di-set ke `tema_app`/`tema123` (samakan dengan yang
kamu pakai di step CREATE USER di atas). Kalau muncul error
`Access denied for user ... (using password: NO)`, itu tandanya kredensial
di file ini belum cocok dengan user MySQL kamu — cek lagi usernamenya benar,
passwordnya benar, dan user itu memang sudah di-GRANT ke `tema_db`.

### c. Build & jalankan lewat VS Code
1. Install extension **Extension Pack for Java** dan **Maven for Java**.
2. Buka folder `TeMa/` di VS Code (folder root, yang ada `pom.xml` parent).
3. Buka panel **Maven** di sidebar kiri → klik kanan project `tema-parent` →
   **Reload Project** (ini akan download semua dependency dari Maven Central).
4. Jalankan module secara berurutan (harus tema-common duluan karena
   di-consume module lain):
   ```
   mvn -pl tema-common install
   mvn -pl tema-user compile exec:java -Dexec.mainClass=com.tema.user.App
   mvn -pl tema-merchant compile exec:java -Dexec.mainClass=com.tema.merchant.App
   mvn -pl tema-admin compile exec:java -Dexec.mainClass=com.tema.admin.App
   ```
   Atau paling simpel: buka `App.java` di module yang mau dijalankan, klik
   tombol **Run** yang muncul di atas method `main` (VS Code otomatis handle
   classpath multi-module).
5. Untuk build jar yang bisa di-double click:
   ```
   mvn clean package
   ```
   Hasilnya ada di `tema-user/target/tema-user-jar-with-dependencies.jar`,
   `tema-merchant/target/tema-merchant-jar-with-dependencies.jar`, dan
   `tema-admin/target/tema-admin-jar-with-dependencies.jar`.

### d. Alur coba pakai yang disarankan
1. Jalankan **TeMa (user)** → register akun baru → login.
2. Login **TeMa Admin** (pakai akun admin yang sudah dibuat manual) → buat
   beberapa kategori di tab "Kategori Master" (produk butuh kategori valid).
3. Jalankan **TeMa Merchant** → login pakai akun TeMa yang sama dari langkah 1
   → lengkapi form "Daftar Jadi Merchant" → tambah beberapa produk di tab "Produk".
4. Balik ke **TeMa (user)** → top up saldo TeMa Pay dulu di tab "TeMa Pay" →
   browse produk → checkout.
5. Di **TeMa Merchant**, update status pesanan yang masuk jadi "selesai".
6. Balik ke **TeMa (user)** → tab "Riwayat Pesanan" → buka detail produk yang
   sudah "selesai" → beri rating & komentar.

## 5. Alasan Desain (ringkas, buat laporan)

- **Maven multi-module dengan `tema-common`**: menghindari duplikasi kode
  model/DAO/koneksi DB di 3 aplikasi berbeda — prinsip *DRY (Don't Repeat
  Yourself)*. Kalau skema tabel berubah, cukup update satu tempat.
- **DAO Pattern**: memisahkan logic akses database dari logic UI (Swing),
  sehingga sesuai prinsip *separation of concerns* dan lebih gampang di-test
  atau diganti sumber datanya nanti.
- **PreparedStatement di semua query**: mencegah SQL Injection karena
  parameter user tidak pernah digabung langsung ke string SQL.
- **BCrypt untuk hashing password**: password tidak pernah disimpan
  plaintext; BCrypt juga otomatis salted per-password sehingga tahan
  terhadap rainbow-table attack.
- **Akun merchant menumpang di tabel `users`**: mencerminkan alur bisnis
  nyata (mirip e-commerce sungguhan) — semua orang mulai sebagai pembeli,
  baru upgrade jadi penjual lewat tabel `merchants` (relasi 1-to-1).
  Ini juga menyederhanakan sistem login karena hanya ada satu source of
  truth kredensial untuk user & merchant.
- **`tema_pay_wallets` polymorphic (`owner_type` + `owner_id`)**: satu
  tabel wallet dipakai untuk saldo user maupun merchant tanpa duplikasi
  struktur, dan `tema_pay_transactions` mencatat dua baris (OUT/IN) di
  setiap transfer supaya riwayat saldo di kedua sisi selalu konsisten dan
  bisa diaudit (double-entry style).
- **FlatLaf + ThemeManager di `tema-common`**: preferensi tema disimpan di
  file properties lokal (`~/.tema/theme.properties`) sehingga 3 aplikasi
  yang berjalan terpisah tetap konsisten tampilannya tanpa perlu database.
- **`TransactionService` dengan manual commit/rollback**: checkout melibatkan
  4 perubahan sekaligus (buat order, kurangi stok, potong saldo user, tambah
  saldo merchant) — semuanya dibungkus satu transaksi JDBC (`setAutoCommit(false)`)
  supaya kalau salah satu gagal (misal stok kurang), semuanya di-rollback dan
  data tidak jadi setengah-setengah (prinsip *atomicity*).
- **Keranjang belanja tidak disimpan ke database**: keranjang bersifat sementara
  (state UI) sampai user checkout, baru dipermanenkan jadi `orders` +
  `order_items`. Ini menghindari tabel `cart` yang harus terus dibersihkan.
- **`ProductSummary` sebagai DTO gabungan (join)**: dipakai khusus untuk
  browsing/listing produk supaya 1 query sudah membawa nama toko, nama
  kategori, dan rata-rata rating sekaligus — menghindari N+1 query per baris
  produk di tabel/list Swing.
- **Variasi komponen input Swing (radio button, checkbox, toggle button)**:
  dipilih berdasarkan sifat datanya, bukan asal variasi —
  radio button untuk rating (harus pilih **tepat 1** dari 5 nilai, mutually
  exclusive → `ButtonGroup`), checkbox untuk filter kategori di halaman
  Belanja (boleh pilih **banyak/nol** kategori sekaligus), dan toggle button
  untuk status on/off seperti "Hanya yang Tersedia" (filter stok), "Hanya
  yang Aktif" (filter user di Admin), dan switch tema Light/Dark.
- **NetworkX/Dijkstra tidak dipakai di sini** (beda dari project routing
  kamu sebelumnya) — untuk e-commerce, struktur data yang relevan justru
  relasi antar tabel (graph implisit lewat FK) dan pencarian/filter produk;
  ini bisa jadi poin pembeda kalau dosen membandingkan dua project kamu.
