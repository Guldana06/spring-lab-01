package com.example.springlab01;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DailyStatsService {

    private static final Logger log = LoggerFactory.getLogger(DailyStatsService.class);

    private final TaskRepository taskRepository;

    public DailyStatsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Scheduled(cron = "${app.stats.cron=0/15 * * * * *}")
    public void reportDailyStats() {
        long totalTasks = taskRepository.count();
        log.info("Daily stats report [{}]: total tasks = {}", LocalDateTime.now(), totalTasks);
    }
}