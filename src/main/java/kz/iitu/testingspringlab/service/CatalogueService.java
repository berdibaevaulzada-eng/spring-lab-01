package kz.iitu.testingspringlab.service;

import kz.iitu.testingspringlab.dto.BookDto;
import kz.iitu.testingspringlab.entity.Book;
import kz.iitu.testingspringlab.repository.BookRepository;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@CacheConfig(cacheNames = "catalogue")
public class CatalogueService {

    private final BookRepository bookRepository;

    public CatalogueService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable(key = "#query")
    public List<BookDto> search(String query) {
        return bookRepository
                .findByTitleContainingIgnoreCase(query)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @CacheEvict(allEntries = true)
    public BookDto create(String title, String author) {
        Book book = new Book(title, author);
        return toDto(bookRepository.save(book));
    }

    @CacheEvict(allEntries = true)
    public BookDto update(Long id, String title, String author) {
        Book book = bookRepository.findById(id)
                .orElseThrow();

        book.setTitle(title);
        book.setAuthor(author);

        return toDto(bookRepository.save(book));
    }

    @CacheEvict(allEntries = true)
    public void delete(Long id) {
        bookRepository.deleteById(id);
    }

    private BookDto toDto(Book book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor()
        );
    }
}