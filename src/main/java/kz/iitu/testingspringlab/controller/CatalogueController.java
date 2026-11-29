package kz.iitu.testingspringlab.controller;

import kz.iitu.testingspringlab.dto.BookDto;
import kz.iitu.testingspringlab.service.CatalogueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/search")
    public List<BookDto> search(@RequestParam String query) {
        return catalogueService.search(query);
    }

    @PostMapping
    public BookDto create(@RequestBody BookDto book) {
        return catalogueService.create(
                book.title(),
                book.author()
        );
    }

    @PutMapping("/{id}")
    public BookDto update(
            @PathVariable Long id,
            @RequestBody BookDto book) {

        return catalogueService.update(
                id,
                book.title(),
                book.author()
        );
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        catalogueService.delete(id);
    }
}