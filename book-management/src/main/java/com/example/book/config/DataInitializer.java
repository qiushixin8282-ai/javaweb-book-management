package com.example.book.config;

import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 首次启动时写入示例图书数据，便于演示分页、检索、排序与缺货标记。
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final BookRepository bookRepository;

    public DataInitializer(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(String... args) {
        if (bookRepository.count() > 0) {
            return;
        }
        List<Book> books = List.of(
                book("Java 核心技术 卷 I", "978-7-111-54742-6", "Cay S. Horstmann", "机械工业出版社", "89.00", 12, "计算机"),
                book("深入理解 Java 虚拟机", "978-7-111-64145-4", "周志明", "机械工业出版社", "129.00", 0, "计算机"),
                book("Spring Boot 实战", "978-7-115-53908-3", "Craig Walls", "人民邮电出版社", "79.00", 8, "计算机"),
                book("活着", "978-7-5063-6543-7", "余华", "作家出版社", "39.50", 20, "文学"),
                book("百年孤独", "978-7-5442-5399-4", "加西亚·马尔克斯", "南海出版公司", "55.00", 5, "文学"),
                book("围城", "978-7-02-002475-6", "钱钟书", "人民文学出版社", "36.00", 7, "文学"),
                book("万历十五年", "978-7-101-05203-3", "黄仁宇", "中华书局", "42.00", 3, "历史"),
                book("人类简史", "978-7-5086-4735-7", "尤瓦尔·赫拉利", "中信出版社", "68.00", 0, "历史"),
                book("时间简史", "978-7-5357-3230-9", "史蒂芬·霍金", "湖南科学技术出版社", "45.00", 6, "科学"),
                book("经济学原理", "978-7-301-25720-5", "N.格里高利·曼昆", "北京大学出版社", "88.00", 4, "经济管理"),
                book("艺术的故事", "978-7-80746-328-7", "贡布里希", "广西美术出版社", "280.00", 2, "艺术"),
                book("算法导论", "978-7-111-40701-0", "Thomas H. Cormen", "机械工业出版社", "128.00", 9, "计算机")
        );
        bookRepository.saveAll(books);
    }

    private Book book(String title, String isbn, String author, String publisher,
                      String price, int stock, String category) {
        Book b = new Book();
        b.setTitle(title);
        b.setIsbn(isbn);
        b.setAuthor(author);
        b.setPublisher(publisher);
        b.setPrice(new BigDecimal(price));
        b.setStock(stock);
        b.setCategory(category);
        return b;
    }
}
