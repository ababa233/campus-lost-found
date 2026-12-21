package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ClaimRequest;
import com.campus.lostfound.dto.EventView;
import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.ItemView;
import com.campus.lostfound.dto.MatchPairView;
import com.campus.lostfound.dto.PageResponse;
import com.campus.lostfound.dto.StatusRequest;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemEvent;
import com.campus.lostfound.service.DashboardStats;
import com.campus.lostfound.service.HeatZone;
import com.campus.lostfound.service.HeatmapService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchResult;
import com.campus.lostfound.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 前后端分离后的 RESTful 业务接口：失物招领信息、配对、统计与区域数据。
 */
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

    @GetMapping("/ping")
    public Map<String, Object> ping() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "campus-lost-found");
        body.put("architecture", "backend + frontend separated");
        body.put("time", LocalDateTime.now().toString());
        return body;
    }

    // ------------------------------ 失物招领 CRUD ------------------------------

    @GetMapping("/items")
    public PageResponse<ItemView> items(@ModelAttribute ItemQuery query) {
        return PageResponse.of(itemService.searchView(query));
    }

    @GetMapping("/items/{id}")
    public ItemView item(@PathVariable Long id) {
        return itemService.viewDetail(id);
    }

    @PostMapping("/items")
    public ItemView create(@Valid @RequestBody ItemForm form) {
        return ItemView.of(itemService.create(form));
    }

    @PutMapping("/items/{id}")
    public ItemView update(@PathVariable Long id, @Valid @RequestBody ItemForm form) {
        return ItemView.of(itemService.update(id, form));
    }

    @DeleteMapping("/items/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Item item = itemService.getById(id);
        String title = item.getTitle();
        itemService.delete(id);
        return Map.of("message", "已删除「" + title + "」");
    }

    @PostMapping("/items/{id}/claim")
    public ItemView claim(@PathVariable Long id,
                          @RequestBody(required = false) ClaimRequest request) {
        String answer = request == null ? null : request.getAnswer();
        return ItemView.of(itemService.claim(id, answer));
    }

    @PostMapping("/items/{id}/status")
    public ItemView changeStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return ItemView.of(itemService.changeStatus(id, request.getStatus()));
    }

    @GetMapping("/items/{id}/timeline")
    public List<EventView> timeline(@PathVariable Long id) {
        return itemService.timeline(id).stream()
                .map(this::toEventView)
                .toList();
    }

    @GetMapping("/items/{id}/matches")
    public List<MatchResult> matches(@PathVariable Long id) {
        Item item = itemService.getById(id);
        return matchService.findMatches(item, 3);
    }

    // ------------------------------ 智能配对总览 ------------------------------

    @GetMapping("/matches")
    public List<MatchPairView> matchesOverview() {
        return matchService.overview(3).stream()
                .map(pair -> new MatchPairView(ItemView.of(pair.getItem()), pair.getMatches()))
                .toList();
    }

    // ------------------------------ 统计与区域 ------------------------------

    @GetMapping("/stats")
    public DashboardStats stats() {
        return itemService.stats();
    }

    @GetMapping("/zones")
    public List<HeatZone> zones() {
        return heatmapService.zones();
    }

    private EventView toEventView(ItemEvent event) {
        return new EventView(
                event.getId(),
                event.getType() == null ? null : event.getType().name(),
                event.getType() == null ? null : event.getType().getLabel(),
                event.getNote(),
                event.getCreatedAtText());
    }
}
