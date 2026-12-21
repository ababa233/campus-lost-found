package com.campus.lostfound.entity;

/**
 * 账号角色：普通用户与管理员。
 */
public enum Role {

    USER("普通用户"),
    ADMIN("管理员");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
