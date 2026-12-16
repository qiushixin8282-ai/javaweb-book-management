package com.example.book.service;

import com.example.book.dto.CategoryStat;
import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书业务逻辑层：封装分页检索、排序、ISBN 唯一性校验、增删改与统计聚合。
 * 查询类方法使用只读事务，写操作通过 {@link Transactional} 保证原子性。
 */
@Service
@Transactional(readOnly = true)
public class BookService {

    public static final int PAGE_SIZE = 6;
    public static final int EXPORT_LIMIT = 10000;

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<Book> search(String keyword, String category, int page) {
        return search(keyword, category, "id", page);
    }

    public Page<Book> search(String keyword, String category, String sort, int page) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, resolveSort(sort));
        return bookRepository.search(keywordPattern(keyword), categoryFilter(category), pageable);
    }

    public List<Book> listForExport(String keyword, String category, String sort) {
        Pageable pageable = PageRequest.of(0, EXPORT_LIMIT, resolveSort(sort));
        return bookRepository.search(keywordPattern(keyword), categoryFilter(category), pageable).getContent();
    }

    private String keywordPattern(String keyword) {
        return (keyword == null || keyword.isBlank())
                ? null
                : "%" + keyword.trim().toLowerCase() + "%";
    }

    private String categoryFilter(String category) {
        return (category == null || category.isBlank()) ? null : category.trim();
    }

    private Sort resolveSort(String sort) {
        String key = sort == null ? "id" : sort.trim();
        return switch (key) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price").and(Sort.by(Sort.Direction.ASC, "id"));
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price").and(Sort.by(Sort.Direction.ASC, "id"));
            case "stock_asc" -> Sort.by(Sort.Direction.ASC, "stock").and(Sort.by(Sort.Direction.ASC, "id"));
            case "title" -> Sort.by(Sort.Direction.ASC, "title").and(Sort.by(Sort.Direction.ASC, "id"));
            default -> Sort.by(Sort.Direction.ASC, "id");
        };
    }

    public Map<String, Long> stats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("titleCount", bookRepository.count());
        stats.put("totalStock", bookRepository.sumStock());
        stats.put("outOfStock", bookRepository.countOutOfStock());
        stats.put("categoryCount", bookRepository.countCategories());
        return stats;
    }

    /**
     * 按分类聚合图书种类、库存总量、缺货种类与库存码洋，供统计图表与明细表使用。
     */
    public List<CategoryStat> categoryStats() {
        List<CategoryStat> result = new ArrayList<>();
        for (Object[] row : bookRepository.aggregateByCategory()) {
            BigDecimal stockValue = row[4] == null ? BigDecimal.ZERO : new BigDecimal(row[4].toString());
            result.add(new CategoryStat(
                    (String) row[0],
                    ((Number) row[1]).longValue(),
                    ((Number) row[2]).longValue(),
                    ((Number) row[3]).longValue(),
                    stockValue));
        }
        return result;
    }

    public BigDecimal totalStockValue() {
        BigDecimal value = bookRepository.totalStockValue();
        return value == null ? BigDecimal.ZERO : value;
    }

    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "图书不存在，ID=" + id));
    }

    public List<String> listCategories() {
        return bookRepository.findDistinctCategories();
    }

    public boolean isIsbnTaken(String isbn, Long excludeId) {
        if (isbn == null || isbn.isBlank()) {
            return false;
        }
        String normalized = isbn.trim();
        if (excludeId == null) {
            return bookRepository.findByIsbn(normalized).isPresent();
        }
        return bookRepository.existsByIsbnAndIdNot(normalized, excludeId);
    }

    @Transactional
    public Book save(Book book) {
        book.setTitle(trim(book.getTitle()));
        book.setIsbn(trim(book.getIsbn()));
        book.setAuthor(trim(book.getAuthor()));
        book.setPublisher(trim(book.getPublisher()));
        book.setCategory(trim(book.getCategory()));
        return bookRepository.save(book);
    }

    @Transactional
    public Book update(Long id, Book form) {
        Book existing = getById(id);
        existing.setTitle(trim(form.getTitle()));
        existing.setIsbn(trim(form.getIsbn()));
        existing.setAuthor(trim(form.getAuthor()));
        existing.setPublisher(trim(form.getPublisher()));
        existing.setCategory(trim(form.getCategory()));
        existing.setPrice(form.getPrice());
        existing.setStock(form.getStock());
        return bookRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Book book = getById(id);
        bookRepository.delete(book);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
