package com.example.springlab01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class StockAlertService {

    private static final Logger log = LoggerFactory.getLogger(StockAlertService.class);

    @Async("stockAlertExecutor")
    public void sendLowStockAlert(Long shelfId, String itemCode, int currentStock, int threshold) {
        String threadName = Thread.currentThread().getName();
        log.info("[{}] Начало отправки stock-level alert: полка={}, товар={}, остаток={}, порог={}",
                threadName, shelfId, itemCode, currentStock, threshold);

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[{}] Уведомление прервано", threadName);
            return;
        }

        log.warn("[{}] LOW STOCK ALERT: полка={}, товар={}, остаток={} (порог={})",
                threadName, shelfId, itemCode, currentStock, threshold);
    }
}
