package com.example.shop.application.fake;

import java.util.LinkedHashMap;
import java.util.Map;

/** Một "bảng" trong bộ nhớ, chụp lại và khôi phục được để giả lập rollback. */
abstract class InMemoryTable<V> {

    protected Map<String, V> rows = new LinkedHashMap<>();
    private Map<String, V> snapshot = Map.of();

    void takeSnapshot() {
        snapshot = new LinkedHashMap<>(rows);
    }

    void restoreSnapshot() {
        rows = new LinkedHashMap<>(snapshot);
    }
}
