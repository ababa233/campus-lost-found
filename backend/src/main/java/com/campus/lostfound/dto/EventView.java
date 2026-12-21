package com.campus.lostfound.dto;

public record EventView(
        Long id,
        String type,
        String typeLabel,
        String note,
        String createdAt) {
}
