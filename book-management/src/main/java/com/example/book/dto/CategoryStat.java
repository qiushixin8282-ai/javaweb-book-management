package com.example.book.dto;

import java.math.BigDecimal;

/**
 * 分类统计结果：用于数据统计页面的图表与明细表展示。
 */
public class CategoryStat {

    private final String category;
    private final long titleCount;
    private final long stockTotal;
    private final long outOfStock;
    private final BigDecimal stockValue;

    public CategoryStat(String category, long titleCount, long stockTotal, long outOfStock, BigDecimal stockValue) {
        this.category = category;
        this.titleCount = titleCount;
        this.stockTotal = stockTotal;
        this.outOfStock = outOfStock;
        this.stockValue = stockValue;
    }

    public String getCategory() {
        return category;
    }

    public long getTitleCount() {
        return titleCount;
    }

    public long getStockTotal() {
        return stockTotal;
    }

    public long getOutOfStock() {
        return outOfStock;
    }

    public BigDecimal getStockValue() {
        return stockValue;
    }
}
