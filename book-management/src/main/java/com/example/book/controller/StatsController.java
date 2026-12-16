package com.example.book.controller;

import com.example.book.dto.CategoryStat;
import com.example.book.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 数据统计页控制器：提供分类分布、库存分析图表与库存预警清单。
 */
@Controller
@RequestMapping("/stats")
public class StatsController {

    private final BookService bookService;

    public StatsController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String stats(Model model) {
        List<CategoryStat> categoryStats = bookService.categoryStats();
        model.addAttribute("categoryStats", categoryStats);
        model.addAttribute("categoryLabels", categoryStats.stream().map(CategoryStat::getCategory).toList());
        model.addAttribute("titleCounts", categoryStats.stream().map(CategoryStat::getTitleCount).toList());
        model.addAttribute("stockTotals", categoryStats.stream().map(CategoryStat::getStockTotal).toList());
        model.addAttribute("general", bookService.stats());
        model.addAttribute("stockValue", bookService.totalStockValue());
        model.addAttribute("lowStockBooks", bookService.search("", "", "stock_asc", 0).getContent().stream().limit(5).toList());
        return "books/stats";
    }
}
