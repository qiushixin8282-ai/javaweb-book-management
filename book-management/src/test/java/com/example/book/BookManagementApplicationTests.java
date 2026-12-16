package com.example.book;

import com.example.book.dto.CategoryStat;
import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import com.example.book.service.BookService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookManagementApplicationTests {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Validator validator;

    @Test
    void contextLoads() {
        assertThat(bookService).isNotNull();
    }

    @Test
    void serviceSupportsCreateSearchUpdateAndDelete() {
        Book book = new Book();
        book.setTitle("测试驱动开发实战");
        book.setIsbn("978-7-000-00001-1");
        book.setAuthor("测试作者");
        book.setPublisher("测试出版社");
        book.setPrice(new BigDecimal("66.00"));
        book.setStock(3);
        book.setCategory("计算机");

        Book saved = bookService.save(book);
        assertThat(saved.getId()).isNotNull();
        assertThat(bookService.isIsbnTaken("978-7-000-00001-1", null)).isTrue();

        Page<Book> page = bookService.search("测试驱动", "计算机", 0);
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("测试驱动开发实战");

        Book form = new Book();
        form.setTitle("测试驱动开发实战（第2版）");
        form.setIsbn("978-7-000-00001-1");
        form.setAuthor("测试作者");
        form.setPublisher("测试出版社");
        form.setPrice(new BigDecimal("79.00"));
        form.setStock(0);
        form.setCategory("计算机");
        Book updated = bookService.update(saved.getId(), form);
        assertThat(updated.getPrice()).isEqualByComparingTo("79.00");
        assertThat(updated.getStock()).isZero();

        bookService.delete(saved.getId());
        assertThat(bookService.isIsbnTaken("978-7-000-00001-1", null)).isFalse();
    }

    @Test
    void entityValidationRejectsBlankTitleAndNegativePrice() {
        Book book = new Book();
        book.setTitle(" ");
        book.setIsbn("978-7-000-00002-8");
        book.setAuthor("作者");
        book.setPublisher("出版社");
        book.setPrice(new BigDecimal("-1.00"));
        book.setStock(-5);
        book.setCategory("文学");

        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("title", "price", "stock");
    }

    @Test
    void statsAndSortingWork() {
        var stats = bookService.stats();
        assertThat(stats.get("titleCount")).isGreaterThanOrEqualTo(12);
        assertThat(stats.get("outOfStock")).isGreaterThanOrEqualTo(1);

        var priceAsc = bookService.search("", "", "price_asc", 0);
        assertThat(priceAsc.getContent().get(0).getPrice())
                .isLessThanOrEqualTo(priceAsc.getContent().get(1).getPrice());

        var stockAsc = bookService.search("", "", "stock_asc", 0);
        assertThat(stockAsc.getContent().get(0).getStock()).isZero();
    }

    @Test
    void listPageAndDuplicateIsbnValidationWork() throws Exception {
        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/list"))
                .andExpect(model().attributeExists("bookPage"));

        mockMvc.perform(post("/books")
                        .param("title", "重复 ISBN 测试")
                        .param("isbn", "978-7-111-54742-6")
                        .param("author", "测试作者")
                        .param("publisher", "测试出版社")
                        .param("category", "计算机")
                        .param("price", "50.00")
                        .param("stock", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attributeHasFieldErrors("book", "isbn"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("该 ISBN 已存在")));
    }

    @Test
    void formValidationErrorsAreShownForInvalidInput() throws Exception {
        mockMvc.perform(post("/books")
                        .param("title", "")
                        .param("isbn", "bad")
                        .param("author", "")
                        .param("publisher", "")
                        .param("category", "")
                        .param("price", "-1")
                        .param("stock", "-2"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/form"))
                .andExpect(model().attributeHasFieldErrors("book",
                        "title", "isbn", "author", "publisher", "category", "price", "stock"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("书名不能为空")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("价格不能为负数")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("库存不能为负数")));
    }

    @Test
    void createEditDeleteFlowViaMockMvc() throws Exception {
        String isbn = "978-7-000-22222-2";
        mockMvc.perform(post("/books")
                        .param("title", "MockMvc 流程测试")
                        .param("isbn", isbn)
                        .param("author", "测试作者")
                        .param("publisher", "测试出版社")
                        .param("category", "计算机")
                        .param("price", "52.00")
                        .param("stock", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/books")));

        Book created = bookRepository.findByIsbn(isbn).orElseThrow();
        assertThat(created.getTitle()).isEqualTo("MockMvc 流程测试");

        mockMvc.perform(post("/books/" + created.getId())
                        .param("id", String.valueOf(created.getId()))
                        .param("title", "MockMvc 流程测试（已修改）")
                        .param("isbn", isbn)
                        .param("author", "测试作者")
                        .param("publisher", "测试出版社")
                        .param("category", "计算机")
                        .param("price", "59.00")
                        .param("stock", "0"))
                .andExpect(status().is3xxRedirection());

        Book updated = bookRepository.findById(created.getId()).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("MockMvc 流程测试（已修改）");
        assertThat(updated.getStock()).isZero();

        mockMvc.perform(post("/books/" + created.getId() + "/delete"))
                .andExpect(status().is3xxRedirection());
        assertThat(bookRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void exportCsvRespectsFilter() throws Exception {
        mockMvc.perform(get("/books/export").param("keyword", "余华"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition",
                        org.hamcrest.Matchers.containsString("books.csv")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("活着")))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("Java 核心技术"))));
    }

    @Test
    void categoryStatsAggregateCorrectly() {
        var stats = bookService.categoryStats();
        assertThat(stats).isNotEmpty();
        assertThat(stats).extracting(CategoryStat::getCategory).contains("计算机", "文学");
        long totalTitles = stats.stream().mapToLong(CategoryStat::getTitleCount).sum();
        assertThat(totalTitles).isGreaterThanOrEqualTo(12);
        assertThat(bookService.totalStockValue()).isPositive();
    }

    @Test
    void statsPageRendersChartsWithData() throws Exception {
        mockMvc.perform(get("/stats"))
                .andExpect(status().isOk())
                .andExpect(view().name("books/stats"))
                .andExpect(model().attributeExists("categoryStats", "categoryLabels",
                        "titleCounts", "stockTotals", "general", "stockValue", "lowStockBooks"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("分类图书种类分布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("categoryChart")));
    }
}
