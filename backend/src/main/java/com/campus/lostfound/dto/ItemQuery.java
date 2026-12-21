package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;

/**
 * 列表页的组合查询条件。
 */
public class ItemQuery {

    private String keyword;
    private ItemType type;
    private ItemStatus status;
    private Long categoryId;
    private int page = 0;
    private int size = 8;

    public boolean isEmpty() {
        return (keyword == null || keyword.isBlank())
                && type == null && status == null && categoryId == null;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ItemType getType() {
        return type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = Math.max(page, 0);
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size <= 0 ? 8 : Math.min(size, 50);
    }
}
