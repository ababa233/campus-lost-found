package com.campus.lostfound.controller;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.service.CategoryService;
import jakarta.validation.Valid;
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

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String needCategory, Model model) {
        Map<Long, Long> usage = new HashMap<>();
        categoryService.findAll().forEach(c -> usage.put(c.getId(), categoryService.countItems(c.getId())));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("usage", usage);
        model.addAttribute("active", "categories");
        if (needCategory != null) {
            model.addAttribute("error", "请先创建至少一个物品分类，再发布失物招领信息");
        }
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("mode", "create");
        model.addAttribute("active", "categories");
        model.addAttribute("actionUrl", "/categories");
        return "categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "create");
            model.addAttribute("active", "categories");
            model.addAttribute("actionUrl", "/categories");
            return "categories/form";
        }
        try {
            Category saved = categoryService.create(category);
            redirectAttributes.addFlashAttribute("success", "分类「" + saved.getName() + "」已创建");
            return "redirect:/categories";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("mode", "create");
            model.addAttribute("active", "categories");
            model.addAttribute("actionUrl", "/categories");
            return "categories/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.getById(id));
        model.addAttribute("mode", "edit");
        model.addAttribute("active", "categories");
        model.addAttribute("actionUrl", "/categories/" + id);
        return "categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("mode", "edit");
            model.addAttribute("active", "categories");
            model.addAttribute("actionUrl", "/categories/" + id);
            return "categories/form";
        }
        try {
            categoryService.update(id, category);
            redirectAttributes.addFlashAttribute("success", "分类已更新");
            return "redirect:/categories";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("mode", "edit");
            model.addAttribute("active", "categories");
            model.addAttribute("actionUrl", "/categories/" + id);
            return "categories/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("success", "分类已删除");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
