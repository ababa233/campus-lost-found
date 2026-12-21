package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.UserView;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台 API：用户管理与管理台统计。该路径由 SecurityConfig 限定 ADMIN 角色。
 */
@RestController
@RequestMapping("/api/admin")
public class ApiAdminController {

    private final ItemService itemService;
    private final CategoryService categoryService;
    private final UserService userService;

    public ApiAdminController(ItemService itemService, CategoryService categoryService,
                              UserService userService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<UserView> users() {
        return userService.findAll().stream().map(UserView::of).toList();
    }

    @PostMapping("/users/{id}/toggle")
    public UserView toggleUser(@PathVariable Long id, Authentication authentication) {
        userService.toggleEnabled(id, authentication.getName());
        return UserView.of(userService.getById(id));
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("stats", itemService.stats());
        body.put("userCount", userService.userCount());
        body.put("adminCount", userService.adminCount());
        body.put("enabledCount", userService.enabledCount());
        body.put("categoryCount", categoryService.findAll().size());
        ItemQuery query = new ItemQuery();
        query.setSize(6);
        body.put("latestItems", itemService.searchView(query).getContent());
        body.put("latestUsers", userService.findAll().stream()
                .limit(6).map(UserView::of).toList());
        return body;
    }
}
