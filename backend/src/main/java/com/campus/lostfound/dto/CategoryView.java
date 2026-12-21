package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Category;

public record CategoryView(
        Long id,
        String name,
        String icon,
        String description,
        int sortOrder,
        long itemCount) {

    public static CategoryView of(Category category, long itemCount) {
        return new CategoryView(
                category.getId(),
                category.getName(),
                category.getIcon(),
                category.getDescription(),
                category.getSortOrder() == null ? 0 : category.getSortOrder(),
                itemCount);
    }
}
