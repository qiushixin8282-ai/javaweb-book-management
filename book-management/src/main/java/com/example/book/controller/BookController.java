package com.example.book.controller;

import com.example.book.entity.Book;
import com.example.book.service.BookService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 图书管理控制器：处理列表分页检索、新增/编辑表单校验、删除与 CSV 导出请求。
 */
@Controller
@RequestMapping("/books")
public class BookController {

    private static final List<String> PRESET_CATEGORIES = List.of(
            "计算机", "文学", "历史", "科学", "经济管理", "艺术", "教育", "其他");

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @ModelAttribute("categories")
    public List<String> categories() {
        Set<String> merged = new LinkedHashSet<>(PRESET_CATEGORIES);
        merged.addAll(bookService.listCategories());
        return new ArrayList<>(merged);
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "id") String sort,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Book> bookPage = bookService.search(keyword, category, sort, page);
        int totalPages = bookPage.getTotalPages();
        int current = bookPage.getNumber();
        int startPage = Math.max(0, current - 2);
        int endPage = Math.min(totalPages - 1, current + 2);

        model.addAttribute("bookPage", bookPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("sort", sort);
        model.addAttribute("startPage", startPage);
        model.addAttribute("endPage", endPage);
        model.addAttribute("stats", bookService.stats());
        return "books/list";
    }

    @GetMapping("/export")
    public void exportCsv(@RequestParam(defaultValue = "") String keyword,
                          @RequestParam(defaultValue = "") String category,
                          @RequestParam(defaultValue = "id") String sort,
                          HttpServletResponse response) throws IOException {
        List<Book> books = bookService.listForExport(keyword, category, sort);
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"books.csv\"");
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("ID,书名,ISBN,作者,出版社,分类,价格,库存,状态");
        for (Book b : books) {
            writer.println(String.join(",",
                    csvCell(b.getId()),
                    csvCell(b.getTitle()),
                    csvCell(b.getIsbn()),
                    csvCell(b.getAuthor()),
                    csvCell(b.getPublisher()),
                    csvCell(b.getCategory()),
                    csvCell(b.getPrice().toPlainString()),
                    csvCell(b.getStock()),
                    csvCell(b.getStock() == 0 ? "缺货" : "有货")));
        }
        writer.flush();
    }

    private String csvCell(Object value) {
        String text = value == null ? "" : value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("pageMode", "create");
        return "books/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("book") Book book,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!result.hasFieldErrors("isbn") && bookService.isIsbnTaken(book.getIsbn(), null)) {
            result.rejectValue("isbn", "duplicate", "该 ISBN 已存在，请填写其他 ISBN");
        }
        if (result.hasErrors()) {
            model.addAttribute("pageMode", "create");
            return "books/form";
        }
        try {
            bookService.save(book);
        } catch (DataIntegrityViolationException e) {
            result.rejectValue("isbn", "duplicate", "该 ISBN 已存在，请填写其他 ISBN");
            model.addAttribute("pageMode", "create");
            return "books/form";
        }
        redirectAttributes.addFlashAttribute("flash", "新增图书《" + book.getTitle() + "》成功");
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getById(id));
        model.addAttribute("pageMode", "edit");
        return "books/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("book") Book book,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        book.setId(id);
        if (!result.hasFieldErrors("isbn") && bookService.isIsbnTaken(book.getIsbn(), id)) {
            result.rejectValue("isbn", "duplicate", "该 ISBN 已存在，请填写其他 ISBN");
        }
        if (result.hasErrors()) {
            model.addAttribute("pageMode", "edit");
            return "books/form";
        }
        try {
            bookService.update(id, book);
        } catch (DataIntegrityViolationException e) {
            result.rejectValue("isbn", "duplicate", "该 ISBN 已存在，请填写其他 ISBN");
            model.addAttribute("pageMode", "edit");
            return "books/form";
        }
        redirectAttributes.addFlashAttribute("flash", "修改图书《" + book.getTitle() + "》成功");
        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Book book = bookService.getById(id);
        bookService.delete(id);
        redirectAttributes.addFlashAttribute("flash", "已删除《" + book.getTitle() + "》");
        return "redirect:/books";
    }
}
