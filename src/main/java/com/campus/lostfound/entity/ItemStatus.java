package com.campus.lostfound.entity;

/**
 * 信息状态，体现"发布 -> 认领 -> 归还"的业务流转。
 */
public enum ItemStatus {

    OPEN("待认领", "status-open"),
    CLAIMED("认领中", "status-claimed"),
    RETURNED("已归还", "status-returned");

    private final String label;
    private final String cssClass;

    ItemStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }

    /**
     * 状态是否允许向后流转，用于详情页按钮的可用性判断。
     */
    public boolean canMoveTo(ItemStatus target) {
        if (target == null || target == this) {
            return false;
        }
        return switch (this) {
            case OPEN -> target == CLAIMED || target == RETURNED;
            case CLAIMED -> target == RETURNED || target == OPEN;
            case RETURNED -> target == OPEN;
        };
    }
}
