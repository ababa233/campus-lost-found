package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.ItemView;
import com.campus.lostfound.dto.PageResponse;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.service.HeatZone;
import com.campus.lostfound.service.HeatmapService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchResult;
import com.campus.lostfound.service.MatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 对外的 JSON 接口层：把页面背后的能力以 REST 形式开放，
 * 同时作为 OpenAPI / Swagger UI 文档的数据来源。
 */
@Tag(name = "失物招领接口", description = "列表查询、详情、智能配对与统计接口")
@RestController
@RequestMapping("/api")
public class ApiController {

    private final ItemService itemService;
    private final MatchService matchService;
    private final HeatmapService heatmapService;

    public ApiController(ItemService itemService, MatchService matchService,
                         HeatmapService heatmapService) {
        this.itemService = itemService;
        this.matchService = matchService;
        this.heatmapService = heatmapService;
    }

    @Operation(summary = "健康检查", description = "返回服务状态与当前时间，便于监控探活")
    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "campus-lost-found");
        body.put("time", LocalDateTime.now().toString());
        return body;
    }

    @Operation(summary = "分页查询失物招领信息",
            description = "支持关键词、类型、状态、分类四个条件的自由组合，按创建时间倒序返回")
    @GetMapping("/items")
    public PageResponse<ItemView> items(@ModelAttribute ItemQuery query) {
        return PageResponse.of(itemService.searchView(query));
    }

    @Operation(summary = "查询单条信息详情", description = "返回物品信息与打码后的联系方式")
    @GetMapping("/items/{id}")
    public ItemView item(
            @Parameter(description = "信息编号") @PathVariable Long id) {
        return itemService.view(id);
    }

    @Operation(summary = "智能配对建议", description = "返回与该信息最相似的反向类型记录及匹配理由")
    @GetMapping("/items/{id}/matches")
    public List<MatchResult> matches(
            @Parameter(description = "信息编号") @PathVariable Long id) {
        Item item = itemService.getById(id);
        return matchService.findMatches(item, 3);
    }

    @Operation(summary = "工作台统计", description = "总数、待认领、已归还、近 7 天新增与分类分布")
    @GetMapping("/stats")
    public Object stats() {
        return itemService.stats();
    }

    @Operation(summary = "校园区域热力统计", description = "按校园区域汇总寻物与招领数量")
    @GetMapping("/zones")
    public List<HeatZone> zones() {
        return heatmapService.zones();
    }
}
