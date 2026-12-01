package com.campus.lostfound.controller;

import com.campus.lostfound.service.HeatZone;
import com.campus.lostfound.service.HeatmapService;
import com.campus.lostfound.service.MatchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 「智能洞察」相关页面：智能配对中心与校园失物热力图。
 */
@Controller
public class InsightController {

    private final MatchService matchService;
    private final HeatmapService heatmapService;

    public InsightController(MatchService matchService, HeatmapService heatmapService) {
        this.matchService = matchService;
        this.heatmapService = heatmapService;
    }

    /** 智能配对中心：每条寻物启事 + 系统给出的候选失物。 */
    @GetMapping("/matches")
    public String matches(Model model) {
        List<MatchService.PairView> pairs = matchService.overview(3);
        long matchedCount = pairs.stream().filter(MatchService.PairView::isMatched).count();
        model.addAttribute("pairs", pairs);
        model.addAttribute("matchedCount", matchedCount);
        model.addAttribute("active", "matches");
        return "matches";
    }

    /** 失物热力图：按校园区域统计丢失 / 招领数量。 */
    @GetMapping("/heatmap")
    public String heatmap(Model model) {
        List<HeatZone> zones = heatmapService.zones();
        long total = zones.stream().mapToLong(HeatZone::getTotal).sum();
        long max = zones.stream().mapToLong(HeatZone::getTotal).max().orElse(0);
        model.addAttribute("zones", zones);
        model.addAttribute("totalCount", total);
        model.addAttribute("maxCount", max);
        model.addAttribute("active", "heatmap");
        return "heatmap";
    }

    /** 校园地图：在杨林校区区域图上按位置打点，离线可用。 */
    @GetMapping("/map")
    public String campusMap(Model model) {
        List<HeatZone> zones = heatmapService.zones();
        long total = zones.stream().mapToLong(HeatZone::getTotal).sum();
        long onMap = zones.stream().filter(HeatZone::isOnMap).count();
        model.addAttribute("zones", zones);
        model.addAttribute("totalCount", total);
        model.addAttribute("onMapCount", onMap);
        model.addAttribute("active", "map");
        return "map";
    }
}
