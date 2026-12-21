package com.campus.lostfound.dto;

import com.campus.lostfound.entity.AppUser;

public record UserView(
        Long id,
        String username,
        String displayName,
        String email,
        String role,
        String roleLabel,
        boolean enabled,
        String createdAt) {

    public static UserView of(AppUser user) {
        return new UserView(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole() == null ? null : user.getRole().name(),
                user.getRole() == null ? null : user.getRole().getLabel(),
                user.isEnabled(),
                user.getCreatedAtText());
    }
}
