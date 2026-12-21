package com.campus.lostfound.entity;

/**
 * 信息类型：寻物（失主发布） / 招领（拾得者发布）。
 */
public enum ItemType {

    LOST("寻物启事", "我丢了东西", "type-lost"),
    FOUND("失物招领", "我捡到东西", "type-found");

    private final String label;
    private final String hint;
    private final String cssClass;

    ItemType(String label, String hint, String cssClass) {
        this.label = label;
        this.hint = hint;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getHint() {
        return hint;
    }

    public String getCssClass() {
        return cssClass;
    }
}
