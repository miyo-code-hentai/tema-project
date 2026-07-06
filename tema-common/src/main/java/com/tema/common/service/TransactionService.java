package com.tema.common.service;

import com.tema.common.dao.*;
import com.tema.common.db.DatabaseConnection;
import com.tema.common.exception.InvalidPinException;
import com.tema.common.model.*;
import com.tema.common.model.TemaPayWallet.OwnerType;
import com.tema.common.model.TemaPayTransaction.Tipe;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menyatukan logic yang melibatkan lebih dari satu DAO dalam satu transaksi
 * database (auto-commit dimatikan, di-commit/rollback manual) supaya data
 * tetap konsisten -- misalnya checkout harus mengubah stok produk, saldo
 * user, saldo merchant, dan riwayat transaksi sekaligus atau tidak sama sekali.
 *
 * Semua operasi yang MENGELUARKAN saldo (checkout, transfer, bayar tagihan)
 * wajib verifikasi PIN TeMa Pay dulu. PIN diikat ke user_id pemilik wallet,
 * bukan ke wallet itu sendiri -- lihat TemaPayAccountDAO.
 */
public class TransactionService {

    private static final int PLATFORM_WALLET_OWNER_ID = 0; // wallet tunggal milik admin/platform

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();
    private final TemaPayTransactionDAO txDAO = new TemaPayTransactionDAO();
    private final TemaPayAccountDAO accountDAO = new TemaPayAccountDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MerchantDAO merchantDAO = new MerchantDAO();
    private final BillPaymentDAO billPaymentDAO = new BillPaymentDAO();

    // ---------------- Registrasi TeMa Pay ----------------

    public boolean isTemaPayRegistered(int userId) throws SQLException {
        return accountDAO.isRegistered(userId);
    }

    /** Daftar TeMa Pay sekali untuk user ini. PIN yang sama otomatis berlaku untuk wallet toko kalau dia jadi merchant. */
    public void registerTemaPay(int userId, String pin) throws SQLException {
        validatePinFormat(pin);
        accountDAO.register(userId, pin);
    }

    public void changeTemaPayPin(int userId, String oldPin, String newPin) throws SQLException {
        validatePinFormat(newPin);
        accountDAO.changePin(userId, oldPin, newPin);
    }

    private void validatePinFormat(String pin) throws SQLException {
        if (pin == null || !pin.matches("\\d{6}")) {
            throw new InvalidPinException("PIN harus 6 digit angka.");
        }
    }

    /** Cari user_id pemilik sesungguhnya dari sebuah wallet (dipakai untuk verifikasi PIN). */
    private Integer resolveOwningUserId(TemaPayWallet wallet) throws SQLException {
        if (wallet.getOwnerType() == OwnerType.USER) {
            return wallet.getOwnerId();
        }
        if (wallet.getOwnerType() == OwnerType.MERCHANT) {
            Merchant merchant = merchantDAO.findById(wallet.getOwnerId());
            return merchant == null ? null : merchant.getUserId();
        }
        return null; // ADMIN/platform wallet tidak diikat ke PIN user manapun
    }

    // ---------------- Checkout ----------------

    public Order checkout(int userId, List<CartItem> cartItems, String pin) throws SQLException {
        accountDAO.verifyPin(userId, pin);

        if (cartItems == null || cartItems.isEmpty()) {
            throw new SQLException("Keranjang masih kosong.");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) total = total.add(item.getSubtotal());

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TemaPayWallet userWallet = walletDAO.findByOwner(OwnerType.USER, userId);
                if (userWallet == null) throw new SQLException("Wallet user tidak ditemukan.");

                Order order = orderDAO.createOrder(conn, userId, total);

                Map<Integer, BigDecimal> subtotalPerMerchant = new HashMap<>();
                for (CartItem item : cartItems) {
                    orderItemDAO.insert(conn, order.getId(), item.getProductId(), item.getQty(), item.getHarga());
                    productDAO.decreaseStock(conn, item.getProductId(), item.getQty());
                    subtotalPerMerchant.merge(item.getMerchantId(), item.getSubtotal(), BigDecimal::add);
                }

                walletDAO.adjustBalance(conn, userWallet.getId(), total.negate());
                txDAO.insert(conn, userWallet.getId(), Tipe.PAYMENT, total, null, "Checkout order #" + order.getId());

                for (Map.Entry<Integer, BigDecimal> entry : subtotalPerMerchant.entrySet()) {
                    TemaPayWallet merchantWallet = walletDAO.findByOwner(OwnerType.MERCHANT, entry.getKey());
                    if (merchantWallet == null) throw new SQLException("Wallet merchant id=" + entry.getKey() + " tidak ditemukan.");
                    walletDAO.adjustBalance(conn, merchantWallet.getId(), entry.getValue());
                    txDAO.insert(conn, merchantWallet.getId(), Tipe.RECEIVE_PAYMENT, entry.getValue(),
                            userWallet.getId(), "Pembayaran order #" + order.getId());
                }

                conn.commit();
                return order;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ---------------- Top Up (tidak perlu PIN, karena tidak ada saldo yang keluar) ----------------

    public void topup(OwnerType ownerType, int ownerId, BigDecimal jumlah) throws SQLException {
        if (jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Nominal top up harus lebih dari 0.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TemaPayWallet wallet = walletDAO.findByOwner(ownerType, ownerId);
                if (wallet == null) throw new SQLException("Wallet tidak ditemukan.");
                walletDAO.adjustBalance(conn, wallet.getId(), jumlah);
                txDAO.insert(conn, wallet.getId(), Tipe.TOPUP, jumlah, null, "Top up saldo TeMa Pay");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ---------------- Transfer ----------------

    public void transfer(TemaPayWallet fromWallet, OwnerType targetType, String targetIdentifier,
                          BigDecimal jumlah, String keterangan, String pin) throws SQLException {
        Integer owningUserId = resolveOwningUserId(fromWallet);
        if (owningUserId == null) throw new InvalidPinException("Wallet ini tidak bisa transfer.");
        accountDAO.verifyPin(owningUserId, pin);

        if (jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Nominal transfer harus lebih dari 0.");
        }

        TemaPayWallet targetWallet;
        if (targetType == OwnerType.USER) {
            User target = userDAO.findByUsername(targetIdentifier);
            if (target == null) throw new SQLException("Username tujuan tidak ditemukan.");
            targetWallet = walletDAO.findByOwner(OwnerType.USER, target.getId());
        } else {
            Merchant target = merchantDAO.findByNamaToko(targetIdentifier);
            if (target == null) throw new SQLException("Toko tujuan tidak ditemukan.");
            targetWallet = walletDAO.findByOwner(OwnerType.MERCHANT, target.getId());
        }
        if (targetWallet == null) throw new SQLException("Wallet tujuan tidak ditemukan.");
        if (targetWallet.getId() == fromWallet.getId()) {
            throw new SQLException("Tidak bisa transfer ke wallet sendiri.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                walletDAO.adjustBalance(conn, fromWallet.getId(), jumlah.negate());
                walletDAO.adjustBalance(conn, targetWallet.getId(), jumlah);

                txDAO.insert(conn, fromWallet.getId(), Tipe.TRANSFER_OUT, jumlah, targetWallet.getId(), keterangan);
                txDAO.insert(conn, targetWallet.getId(), Tipe.TRANSFER_IN, jumlah, fromWallet.getId(), keterangan);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // ---------------- Bayar Tagihan (PPOB simulasi: listrik/air/pulsa/dst) ----------------

    /**
     * Bayar tagihan: saldo user berkurang, saldo wallet platform (milik admin) bertambah,
     * seolah-olah TeMa juga jadi penyedia layanan pembayaran tagihan seperti PPOB di GoPay/OVO.
     */
    public void payBill(int userId, int billerId, String nomorPelanggan, BigDecimal jumlah, String pin) throws SQLException {
        accountDAO.verifyPin(userId, pin);

        if (jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Nominal tagihan harus lebih dari 0.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                TemaPayWallet userWallet = walletDAO.findByOwner(OwnerType.USER, userId);
                if (userWallet == null) throw new SQLException("Wallet user tidak ditemukan.");

                TemaPayWallet platformWallet = walletDAO.findByOwner(OwnerType.ADMIN, PLATFORM_WALLET_OWNER_ID);
                if (platformWallet == null) throw new SQLException("Wallet platform tidak ditemukan (jalankan schema_v3_additions.sql).");

                walletDAO.adjustBalance(conn, userWallet.getId(), jumlah.negate());
                int billTxId = txDAO.insert(conn, userWallet.getId(), Tipe.BILL_PAYMENT, jumlah,
                        platformWallet.getId(), "Bayar tagihan #" + nomorPelanggan);

                walletDAO.adjustBalance(conn, platformWallet.getId(), jumlah);
                txDAO.insert(conn, platformWallet.getId(), Tipe.BILL_REVENUE, jumlah,
                        userWallet.getId(), "Revenue tagihan dari user id=" + userId);

                billPaymentDAO.insert(conn, userId, billerId, nomorPelanggan, jumlah, billTxId);

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
