package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Item;

import java.time.format.DateTimeFormatter;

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
        String eventDateIso,
        String description,
        String imageUrl,
        String contactName,
        String contactPhone,
        boolean contactVisible,
        String contactPhoneMasked,
        boolean verifyRequired,
        String verifyQuestion,
        int viewCount,
        String createdAt) {

    private static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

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
                item.getEventDate() == null ? null : item.getEventDate().format(ISO_FMT),
                item.getDescription(),
                item.getImageUrl(),
                item.getContactName(),
                item.isContactVisible() ? item.getContactPhone() : item.getMaskedPhone(),
                item.isContactVisible(),
                item.getMaskedPhone(),
                item.isVerifyRequired(),
                item.getVerifyQuestion(),
                item.getViewCount() == null ? 0 : item.getViewCount(),
                item.getCreatedAtText());
    }
}
