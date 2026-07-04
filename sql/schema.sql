-- =========================================================
-- TeMa Database Schema
-- Jalankan file ini di MySQL untuk membuat database & tabel
-- =========================================================

CREATE DATABASE IF NOT EXISTS tema_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tema_db;

-- ---------------------------------------------------------
-- 1. USERS (akun utama, dipakai untuk TeMa & TeMa Merchant)
-- ---------------------------------------------------------
CREATE TABLE users (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    email           VARCHAR(100) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    no_hp           VARCHAR(20),
    alamat          TEXT,
    foto_profil     VARCHAR(255),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 2. MERCHANTS (profil toko, one-to-one ke users)
-- ---------------------------------------------------------
CREATE TABLE merchants (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL UNIQUE,
    nama_toko       VARCHAR(100) NOT NULL,
    deskripsi_toko  TEXT,
    alamat_toko     TEXT,
    logo_toko       VARCHAR(255),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_merchants_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 3. ADMINS (akun terpisah, tidak terhubung ke users)
-- ---------------------------------------------------------
CREATE TABLE admins (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    username        VARCHAR(50) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 4. CATEGORIES (kategori master, dikelola admin)
-- ---------------------------------------------------------
CREATE TABLE categories (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori   VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 5. PRODUCTS
-- ---------------------------------------------------------
CREATE TABLE products (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    merchant_id     INT NOT NULL,
    category_id     INT NOT NULL,
    nama            VARCHAR(150) NOT NULL,
    deskripsi       TEXT,
    harga           DECIMAL(15,2) NOT NULL DEFAULT 0,
    stok            INT NOT NULL DEFAULT 0,
    gambar_path     VARCHAR(255),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_merchant
        FOREIGN KEY (merchant_id) REFERENCES merchants(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 6. ORDERS
-- ---------------------------------------------------------
CREATE TABLE orders (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    total_harga     DECIMAL(15,2) NOT NULL DEFAULT 0,
    status          ENUM('diproses','dikirim','selesai','batal') NOT NULL DEFAULT 'diproses',
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 7. ORDER_ITEMS
-- ---------------------------------------------------------
CREATE TABLE order_items (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    order_id        INT NOT NULL,
    product_id      INT NOT NULL,
    qty             INT NOT NULL DEFAULT 1,
    harga_saat_beli DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_orderitems_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_orderitems_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 8. TEMA_PAY_WALLETS
--    owner_type=USER     -> owner_id merujuk ke users.id
--    owner_type=MERCHANT -> owner_id merujuk ke merchants.id
--    (tidak pakai FK langsung karena owner_id bersifat polymorphic)
-- ---------------------------------------------------------
CREATE TABLE tema_pay_wallets (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    owner_type      ENUM('USER','MERCHANT') NOT NULL,
    owner_id        INT NOT NULL,
    saldo           DECIMAL(15,2) NOT NULL DEFAULT 0,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_wallet_owner (owner_type, owner_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 9. TEMA_PAY_TRANSACTIONS
-- ---------------------------------------------------------
CREATE TABLE tema_pay_transactions (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    wallet_id           INT NOT NULL,
    tipe                ENUM('TOPUP','TRANSFER_IN','TRANSFER_OUT','PAYMENT','RECEIVE_PAYMENT') NOT NULL,
    jumlah              DECIMAL(15,2) NOT NULL,
    related_wallet_id   INT NULL,
    keterangan          VARCHAR(255),
    created_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_temapay_wallet
        FOREIGN KEY (wallet_id) REFERENCES tema_pay_wallets(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_temapay_related_wallet
        FOREIGN KEY (related_wallet_id) REFERENCES tema_pay_wallets(id)
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- 10. REVIEWS
-- ---------------------------------------------------------
CREATE TABLE reviews (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    product_id      INT NOT NULL,
    user_id         INT NOT NULL,
    order_id        INT NULL,
    rating          TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    komentar        TEXT,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_reviews_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- Index tambahan untuk mempercepat query yang sering dipakai
-- ---------------------------------------------------------
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_merchant ON products(merchant_id);
CREATE INDEX idx_orders_user ON orders(user_id);
CREATE INDEX idx_reviews_product ON reviews(product_id);
CREATE INDEX idx_temapay_tx_wallet ON tema_pay_transactions(wallet_id);

-- ---------------------------------------------------------
-- Seed data awal (opsional, biar bisa langsung dicoba)
-- ---------------------------------------------------------
INSERT INTO categories (nama_kategori) VALUES
    ('Elektronik'), ('Fashion'), ('Makanan & Minuman'), ('Kesehatan'), ('Peralatan Rumah');

-- Akun admin TIDAK di-insert di sini karena password harus di-hash pakai BCrypt.
-- Jalankan class com.tema.common.util.PasswordUtil (ada method main untuk generate hash),
-- lalu copy hasilnya ke query di bawah:
--
-- INSERT INTO admins (username, password_hash) VALUES ('admin', '<hasil_hash_bcrypt>');
