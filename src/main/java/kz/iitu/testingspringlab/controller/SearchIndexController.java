package kz.iitu.testingspringlab.controller;

import kz.iitu.testingspringlab.service.SearchIndexService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/index")
public class SearchIndexController {

    private static final Logger log =
            LoggerFactory.getLogger(SearchIndexController.class);

    private final SearchIndexService searchIndexService;

    public SearchIndexController(SearchIndexService searchIndexService) {
        this.searchIndexService = searchIndexService;
    }

    @PostMapping("/sync/{id}")
    public Map<String, Object> sync(@PathVariable Long id) {
        log.info("Caller thread: {}", Thread.currentThread().getName());
        searchIndexService.updateSync(id);

        return Map.of("status", "completed", "bookId", id);
    }

    @PostMapping("/async/{id}")
    public Map<String, Object> async(@PathVariable Long id) {
        log.info("Caller thread: {}", Thread.currentThread().getName());
        searchIndexService.updateAsync(id);

        return Map.of("status", "accepted", "bookId", id);
    }

    @PostMapping("/self/{id}")
    public Map<String, Object> self(@PathVariable Long id) {
        log.info("Caller thread: {}", Thread.currentThread().getName());
        searchIndexService.updateSelfInvocation(id);

        return Map.of("status", "completed", "bookId", id);
    }
}