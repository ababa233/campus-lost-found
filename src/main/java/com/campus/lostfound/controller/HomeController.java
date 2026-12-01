package com.campus.lostfound.controller;

import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.DashboardStats;
import com.campus.lostfound.service.ItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ItemService itemService;
    private final CategoryService categoryService;

    public HomeController(ItemService itemService, CategoryService categoryService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        DashboardStats stats = itemService.stats();
        long maxCount = stats.categoryStats().stream()
                .mapToLong(DashboardStats.CategoryStat::count)
                .max()
                .orElse(1L);
        model.addAttribute("stats", stats);
        model.addAttribute("maxCategoryCount", Math.max(maxCount, 1L));
        model.addAttribute("latestItems", itemService.latest(6));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("active", "dashboard");
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("active", "about");
        return "about";
    }
}
