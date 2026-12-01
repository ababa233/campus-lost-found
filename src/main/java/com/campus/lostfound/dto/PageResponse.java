package com.campus.lostfound.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 统一的分页响应结构，便于前端或第三方直接消费。
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
