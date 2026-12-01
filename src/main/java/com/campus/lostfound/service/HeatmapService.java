package com.campus.lostfound.service;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 失物热力分析：把零散的「地点」文本归并到校园的固定区域，
 * 统计各区域的丢失 / 招领数量，用于提示"哪些地方最容易丢东西"。
 */
@Service
public class HeatmapService {

    private record ZoneDef(String name, String icon, String regex, int mapX, int mapY) {
    }

    /**
     * 区域定义。坐标对应 static/img/campus-map.jpg 的像素位置（原图 1078 × 917，左上角为原点），
     * 需要按校园实际位置标注时只需修改这里的数字。
     */
    private static final List<ZoneDef> DEFS = List.of(
            new ZoneDef("图书馆", "📚", "图书馆", 735, 430),
            new ZoneDef("第二教学楼", "🏫", "第二教学|二教", 455, 700),
            new ZoneDef("第三教学楼", "🏫", "第三教学|三教", 645, 700),
            new ZoneDef("实验楼", "🔬", "实验楼|机房", 500, 460),
            new ZoneDef("食堂", "🍚", "食堂", 530, 240),
            new ZoneDef("体育馆", "🏸", "体育馆|球场|羽毛球", 150, 575),
            new ZoneDef("田径场", "🏃", "田径|操场|看台", 300, 620),
            new ZoneDef("宿舍区", "🏠", "宿舍", 830, 400),
            new ZoneDef("服务台", "🛎️", "服务台|学生会|前台|宿管", 590, 330));

    private final ItemRepository itemRepository;

    public HeatmapService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<HeatZone> zones() {
        Map<String, HeatZone> map = new LinkedHashMap<>();
        for (ZoneDef def : DEFS) {
            map.put(def.name(), new HeatZone(def.name(), def.icon(), def.regex(), def.mapX(), def.mapY()));
        }
        HeatZone other = new HeatZone("其他地点", "📍", "", 0, 0);
        map.put(other.getName(), other);

        for (Item item : itemRepository.findAll()) {
            HeatZone zone = resolve(map, item.getLocation());
            if (item.getType() == ItemType.LOST) {
                zone.setLost(zone.getLost() + 1);
            } else {
                zone.setFound(zone.getFound() + 1);
            }
        }

        long max = map.values().stream().mapToLong(HeatZone::getTotal).max().orElse(0);
        for (HeatZone zone : map.values()) {
            if (zone.getTotal() == 0 || max == 0) {
                zone.setLevel(0);
            } else {
                zone.setLevel((int) Math.max(1, Math.ceil(zone.getTotal() * 4.0 / max)));
            }
        }
        return new ArrayList<>(map.values());
    }

    private HeatZone resolve(Map<String, HeatZone> map, String location) {
        if (location != null && !location.isBlank()) {
            for (HeatZone zone : map.values()) {
                String regex = zone.getKeyword();
                if (regex != null && !regex.isBlank() && location.matches(".*(" + regex + ").*")) {
                    return zone;
                }
            }
        }
        return map.get("其他地点");
    }

    /** 丢失数量最多的区域，用于工作台提示。 */
    @Transactional(readOnly = true)
    public HeatZone hottest() {
        return zones().stream()
                .filter(z -> z.getTotal() > 0)
                .max((a, b) -> Long.compare(a.getTotal(), b.getTotal()))
                .orElse(null);
    }
}
