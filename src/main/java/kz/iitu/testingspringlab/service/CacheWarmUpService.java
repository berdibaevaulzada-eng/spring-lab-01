package kz.iitu.testingspringlab.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CacheWarmUpService {

    private static final Logger log =
            LoggerFactory.getLogger(CacheWarmUpService.class);

    private final CatalogueService catalogueService;

    public CacheWarmUpService(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.MINUTES)
    public void warmUpCache() {
        int count = catalogueService.search("Spring").size();

        log.info("Cache warm-up completed: {} books, thread {}",
                count, Thread.currentThread().getName());
    }
}