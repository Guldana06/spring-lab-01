package com.example.springlab01;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@CacheConfig(cacheNames = "shelfLayout")
public class ShelfService {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final StockAlertService stockAlertService;
    private final Map<Long, ShelfLayoutDto> store = new ConcurrentHashMap<>(Map.of(
            1L, new ShelfLayoutDto(1L, "A1", List.of("slot-1", "slot-2", "slot-3"))
    ));

    public ShelfService(StockAlertService stockAlertService) {
        this.stockAlertService = stockAlertService;
    }

    @Cacheable(key = "#shelfId", unless = "#result == null")
    public ShelfLayoutDto layout(Long shelfId) {
        simulateSlowDbRead();
        return store.get(shelfId);
    }

    @CacheEvict(key = "#shelfId")
    public ShelfLayoutDto updateLayout(Long shelfId, String zoneCode, List<String> slots) {
        ShelfLayoutDto updated = new ShelfLayoutDto(shelfId, zoneCode, List.copyOf(slots));
        store.put(shelfId, updated);
        return updated;
    }

    @CacheEvict(key = "#shelfId")
    public void deleteLayout(Long shelfId) {
        store.remove(shelfId);
    }

    @CacheEvict(key = "#shelfId")
    public void updateStock(Long shelfId, String itemCode, int newQuantity) {
        if (newQuantity <= LOW_STOCK_THRESHOLD) {
            stockAlertService.sendLowStockAlert(shelfId, itemCode, newQuantity, LOW_STOCK_THRESHOLD);
        }
    }

    private void simulateSlowDbRead() {
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public record ShelfLayoutDto(
            Long shelfId,
            String zoneCode,
            List<String> slots
    ) implements Serializable {
    }
}