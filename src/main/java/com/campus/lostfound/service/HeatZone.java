package com.campus.lostfound.service;

/**
 * 校园区域热度：某个地点累计的寻物 / 招领数量，并附带校园地图上的坐标。
 */
public class HeatZone {

    private final String name;
    private final String icon;
    private final String keyword;
    /** 校园地图上的像素坐标（原图 1078 × 917，左上角为原点）；为 0 表示不在地图上标注。 */
    private final int mapX;
    private final int mapY;

    private long lost;
    private long found;
    private int level;

    public HeatZone(String name, String icon, String keyword, int mapX, int mapY) {
        this.name = name;
        this.icon = icon;
        this.keyword = keyword;
        this.mapX = mapX;
        this.mapY = mapY;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public String getKeyword() {
        return keyword;
    }

    public int getMapX() {
        return mapX;
    }

    public int getMapY() {
        return mapY;
    }

    /** 是否在校园地图上显示标记。 */
    public boolean isOnMap() {
        return mapX > 0 && mapY > 0;
    }

    public long getLost() {
        return lost;
    }

    public void setLost(long lost) {
        this.lost = lost;
    }

    public long getFound() {
        return found;
    }

    public void setFound(long found) {
        this.found = found;
    }

    public long getTotal() {
        return lost + found;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    /** 前端着色类名：heat-0 ~ heat-4。 */
    public String getLevelCss() {
        return "heat-" + level;
    }

    public String getRiskText() {
        return switch (level) {
            case 4 -> "高发区域";
            case 3 -> "较常发生";
            case 2 -> "偶有发生";
            case 1 -> "偶尔出现";
            default -> "暂无记录";
        };
    }
}
