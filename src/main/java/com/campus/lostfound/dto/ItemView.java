package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Item;

/**
 * 对外 JSON 接口使用的信息视图对象，避免直接序列化 JPA 实体。
 */
public record ItemView(
        Long id,
        String title,
        String type,
        String typeLabel,
        String status,
        String statusLabel,
        Long categoryId,
        String categoryName,
        String categoryIcon,
        String location,
        String eventDate,
        String description,
        String imageUrl,
        String contactName,
        String contactPhoneMasked,
        boolean verifyRequired,
        int viewCount,
        String createdAt) {

    public static ItemView of(Item item) {
        return new ItemView(
                item.getId(),
                item.getTitle(),
                item.getType() == null ? null : item.getType().name(),
                item.getType() == null ? null : item.getType().getLabel(),
                item.getStatus() == null ? null : item.getStatus().name(),
                item.getStatus() == null ? null : item.getStatus().getLabel(),
                item.getCategory() == null ? null : item.getCategory().getId(),
                item.getCategory() == null ? null : item.getCategory().getName(),
                item.getCategory() == null ? null : item.getCategory().getIcon(),
                item.getLocation(),
                item.getEventDateText(),
                item.getDescription(),
                item.getImageUrl(),
                item.getContactName(),
                item.getMaskedPhone(),
                item.isVerifyRequired(),
                item.getViewCount() == null ? 0 : item.getViewCount(),
                item.getCreatedAtText());
    }
}
