package com.example.book.repository;

import com.example.book.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 图书数据访问层：基于 Spring Data JPA，提供分页条件检索与统计聚合查询。
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
            select b from Book b
            where (:keyword is null or lower(b.title) like :keyword or lower(b.author) like :keyword)
              and (:category is null or b.category = :category)
            """)
    Page<Book> search(@Param("keyword") String keyword,
                      @Param("category") String category,
                      Pageable pageable);

    @Query("select distinct b.category from Book b order by b.category")
    List<String> findDistinctCategories();

    @Query("select count(b) from Book b where b.stock = 0")
    long countOutOfStock();

    @Query("select coalesce(sum(b.stock), 0) from Book b")
    long sumStock();

    @Query("select count(distinct b.category) from Book b")
    long countCategories();

    @Query("""
            select b.category,
                   count(b),
                   coalesce(sum(b.stock), 0),
                   sum(case when b.stock = 0 then 1 else 0 end),
                   sum(b.price * b.stock)
            from Book b
            group by b.category
            order by count(b) desc, b.category asc
            """)
    List<Object[]> aggregateByCategory();

    @Query("select sum(b.price * b.stock) from Book b")
    BigDecimal totalStockValue();

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);
}
