package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.DashboardStats;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理后台：用户、失物信息与分类的集中管理。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ItemService itemService;
    private final CategoryService categoryService;
    private final UserService userService;

    public AdminController(ItemService itemService, CategoryService categoryService,
                           UserService userService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(Model model) {
        DashboardStats stats = itemService.stats();
        long maxCount = stats.categoryStats().stream()
                .mapToLong(DashboardStats.CategoryStat::count)
                .max()
                .orElse(1L);
        model.addAttribute("stats", stats);
        model.addAttribute("maxCategoryCount", Math.max(maxCount, 1L));
        model.addAttribute("latestItems", itemService.latest(6));
        model.addAttribute("latestUsers", userService.findAll().stream().limit(6).toList());
        model.addAttribute("userCount", userService.userCount());
        model.addAttribute("enabledCount", userService.enabledCount());
        model.addAttribute("adminCount", userService.adminCount());
        model.addAttribute("categoryCount", categoryService.findAll().size());
        model.addAttribute("active", "dashboard");
        return "admin/dashboard";
    }

    // ------------------------------ 失物信息管理 ------------------------------

    @GetMapping("/items")
    public String items(@ModelAttribute("query") ItemQuery query, Model model) {
        Page<Item> page = itemService.search(query);
        model.addAttribute("page", page);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("types", ItemType.values());
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("active", "items");
        return "admin/items";
    }

    @PostMapping("/items/{id}/status")
    public String changeItemStatus(@PathVariable Long id,
                                   @RequestParam ItemStatus status,
                                   RedirectAttributes redirectAttributes) {
        try {
            Item item = itemService.changeStatus(id, status);
            redirectAttributes.addFlashAttribute("success",
                    "「" + item.getTitle() + "」状态已更新为「" + item.getStatus().getLabel() + "」");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/items";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Item item = itemService.getById(id);
        String title = item.getTitle();
        itemService.delete(id);
        redirectAttributes.addFlashAttribute("success", "已删除「" + title + "」");
        return "redirect:/admin/items";
    }

    // ------------------------------ 用户管理 ------------------------------

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("active", "users");
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.toggleEnabled(id, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "用户状态已更新");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    // ------------------------------ 分类管理 ------------------------------

    @GetMapping("/categories")
    public String categories(Model model) {
        Map<Long, Long> usage = new HashMap<>();
        var list = categoryService.findAll();
        list.forEach(c -> usage.put(c.getId(), categoryService.countItems(c.getId())));
        model.addAttribute("categories", list);
        model.addAttribute("usage", usage);
        model.addAttribute("active", "categories");
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategory(Model model) {
        model.addAttribute("category", new Category());
        prepareCategoryForm(model, "create", "/admin/categories");
        return "admin/category-form";
    }

    @PostMapping("/categories")
    public String createCategory(@Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareCategoryForm(model, "create", "/admin/categories");
            return "admin/category-form";
        }
        try {
            Category saved = categoryService.create(category);
            redirectAttributes.addFlashAttribute("success", "分类「" + saved.getName() + "」已创建");
            return "redirect:/admin/categories";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareCategoryForm(model, "create", "/admin/categories");
            return "admin/category-form";
        }
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategory(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getById(id));
        prepareCategoryForm(model, "edit", "/admin/categories/" + id);
        return "admin/category-form";
    }

    @PostMapping("/categories/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareCategoryForm(model, "edit", "/admin/categories/" + id);
            return "admin/category-form";
        }
        try {
            categoryService.update(id, category);
            redirectAttributes.addFlashAttribute("success", "分类已更新");
            return "redirect:/admin/categories";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareCategoryForm(model, "edit", "/admin/categories/" + id);
            return "admin/category-form";
        }
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "分类已删除");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    private void prepareCategoryForm(Model model, String mode, String actionUrl) {
        model.addAttribute("mode", mode);
        model.addAttribute("active", "categories");
        model.addAttribute("actionUrl", actionUrl);
    }
}
