package com.tema.user.cart;

import com.tema.common.model.CartItem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Wrapper sederhana untuk keranjang belanja di memori + notifikasi listener
 * supaya panel-panel Swing (badge jumlah item, tab keranjang) bisa auto-refresh.
 */
public class CartModel {
    private final List<CartItem> items = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public void addListener(Runnable listener) { listeners.add(listener); }

    private void notifyChanged() { listeners.forEach(Runnable::run); }

    public void addItem(CartItem newItem) {
        for (CartItem existing : items) {
            if (existing.getProductId() == newItem.getProductId()) {
                existing.setQty(existing.getQty() + newItem.getQty());
                notifyChanged();
                return;
            }
        }
        items.add(newItem);
        notifyChanged();
    }

    public void updateQty(int productId, int qty) {
        items.stream()
                .filter(i -> i.getProductId() == productId)
                .findFirst()
                .ifPresent(i -> i.setQty(qty));
        notifyChanged();
    }

    public void removeItem(int productId) {
        items.removeIf(i -> i.getProductId() == productId);
        notifyChanged();
    }

    public void clear() {
        items.clear();
        notifyChanged();
    }

    public List<CartItem> getItems() { return items; }

    public BigDecimal getTotal() {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getItemCount() { return items.size(); }
}
