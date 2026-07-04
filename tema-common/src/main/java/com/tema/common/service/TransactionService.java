package com.tema.common.service;

import com.tema.common.dao.*;
import com.tema.common.db.DatabaseConnection;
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
 */
public class TransactionService {

    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final TemaPayWalletDAO walletDAO = new TemaPayWalletDAO();
    private final TemaPayTransactionDAO txDAO = new TemaPayTransactionDAO();
    private final UserDAO userDAO = new UserDAO();
    private final MerchantDAO merchantDAO = new MerchantDAO();

    /**
     * Checkout keranjang: buat order + order_items, kurangi stok tiap produk,
     * debit saldo user sebesar total, kredit saldo tiap merchant sesuai subtotal
     * produk mereka. Semua dalam satu transaksi.
     */
    public Order checkout(int userId, List<CartItem> cartItems) throws SQLException {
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

                // Kelompokkan subtotal per merchant supaya kredit saldo toko cukup 1x per toko
                Map<Integer, BigDecimal> subtotalPerMerchant = new HashMap<>();

                for (CartItem item : cartItems) {
                    orderItemDAO.insert(conn, order.getId(), item.getProductId(), item.getQty(), item.getHarga());
                    productDAO.decreaseStock(conn, item.getProductId(), item.getQty());
                    subtotalPerMerchant.merge(item.getMerchantId(), item.getSubtotal(), BigDecimal::add);
                }

                // Debit total dari saldo user (PAYMENT)
                walletDAO.adjustBalance(conn, userWallet.getId(), total.negate());
                txDAO.insert(conn, userWallet.getId(), Tipe.PAYMENT, total, null,
                        "Checkout order #" + order.getId());

                // Kredit tiap merchant (RECEIVE_PAYMENT)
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

    /** Simulasi top up saldo TeMa Pay (input nominal manual, tanpa gateway pembayaran sungguhan). */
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

    /**
     * Transfer saldo dari satu wallet ke wallet lain (user maupun merchant),
     * dicari lewat username (untuk user) atau nama toko (untuk merchant).
     */
    public void transfer(TemaPayWallet fromWallet, OwnerType targetType, String targetIdentifier,
                          BigDecimal jumlah, String keterangan) throws SQLException {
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
}
