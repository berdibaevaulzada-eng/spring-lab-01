package kz.iitu.testingspringlab.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class SearchIndexService {

    private static final Logger log =
            LoggerFactory.getLogger(SearchIndexService.class);

    public void updateSync(Long bookId) {
        log.info("Updating search index for book {} on thread {}",
                bookId, Thread.currentThread().getName());

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        log.info("Search index updated for book {}", bookId);
    }

    @Async
    public CompletableFuture<Void> updateAsync(Long bookId) {
        updateSync(bookId);
        return CompletableFuture.completedFuture(null);
    }

    public void updateSelfInvocation(Long bookId) {
        updateAsync(bookId);
    }
}