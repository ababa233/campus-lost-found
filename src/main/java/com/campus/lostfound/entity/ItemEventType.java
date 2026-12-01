package com.campus.lostfound.entity;

/**
 * 物品事件类型，用于在详情页还原完整的处理轨迹。
 */
public enum ItemEventType {

    CREATED("发布信息", "event-created"),
    UPDATED("信息更新", "event-updated"),
    CLAIM("认领验证通过", "event-claim"),
    STATUS("状态变更", "event-status");

    private final String label;
    private final String cssClass;

    ItemEventType(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }
}
