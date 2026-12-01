package com.campus.lostfound.service;

import java.util.List;

/**
 * 一条「智能配对」结果：把寻物启事与失物招领做特征比对后的推荐。
 */
public class MatchResult {

    private final Long id;
    private final String title;
    private final String emoji;
    private final String location;
    private final String eventDateText;
    private final String statusLabel;
    private final String statusCss;
    private final int score;
    private final List<String> reasons;

    public MatchResult(Long id, String title, String emoji, String location, String eventDateText,
                       String statusLabel, String statusCss, int score, List<String> reasons) {
        this.id = id;
        this.title = title;
        this.emoji = emoji;
        this.location = location;
        this.eventDateText = eventDateText;
        this.statusLabel = statusLabel;
        this.statusCss = statusCss;
        this.score = score;
        this.reasons = reasons;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getLocation() {
        return location;
    }

    public String getEventDateText() {
        return eventDateText;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public String getStatusCss() {
        return statusCss;
    }

    public int getScore() {
        return score;
    }

    public List<String> getReasons() {
        return reasons;
    }

    /** 匹配等级，用于前端着色：high / mid / low。 */
    public String getLevel() {
        if (score >= 75) {
            return "high";
        }
        return score >= 55 ? "mid" : "low";
    }

    public String getLevelText() {
        if (score >= 75) {
            return "高度疑似";
        }
        return score >= 55 ? "较为相似" : "可能相关";
    }
}
