package com.tema.common.model;

import java.util.List;

/**
 * Wrapper generik untuk hasil query yang dipaginasi, supaya UI (JTable dll)
 * tidak perlu me-load semua baris sekaligus kalau datanya banyak (produk,
 * transaksi TeMa Pay, dst). DAO yang mendukung pagination mengembalikan ini
 * alih-alih List biasa.
 */
public class PageResult<T> {
    private final List<T> items;
    private final int page;       // halaman saat ini, mulai dari 1
    private final int pageSize;
    private final long totalItems;

    public PageResult(List<T> items, int page, int pageSize, long totalItems) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public long getTotalItems() { return totalItems; }

    public int getTotalPages() {
        if (pageSize <= 0) return 1;
        return (int) Math.max(1, Math.ceil((double) totalItems / pageSize));
    }

    public boolean hasNextPage() { return page < getTotalPages(); }
    public boolean hasPreviousPage() { return page > 1; }
}
