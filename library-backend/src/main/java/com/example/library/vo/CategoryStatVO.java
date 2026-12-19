package com.example.library.vo;

/**
 * 图书分类统计结果
 */
public class CategoryStatVO {

    private String category;
    private Long count;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
