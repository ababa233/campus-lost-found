package com.campus.lostfound.controller;

import com.campus.lostfound.dto.CategoryForm;
import com.campus.lostfound.dto.CategoryView;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.service.CategoryService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class ApiCategoryController {

    private final CategoryService categoryService;

    public ApiCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryView> list() {
        return categoryService.findAll().stream()
                .map(c -> CategoryView.of(c, categoryService.countItems(c.getId())))
                .toList();
    }

    @PostMapping
    public CategoryView create(@RequestBody CategoryForm form) {
        Category saved = categoryService.create(toEntity(form));
        return CategoryView.of(saved, 0);
    }

    @PutMapping("/{id}")
    public CategoryView update(@PathVariable Long id, @RequestBody CategoryForm form) {
        Category saved = categoryService.update(id, toEntity(form));
        return CategoryView.of(saved, categoryService.countItems(id));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Map.of("message", "分类已删除");
    }

    private Category toEntity(CategoryForm form) {
        Category category = new Category();
        category.setName(form.getName());
        category.setIcon(form.getIcon());
        category.setDescription(form.getDescription());
        category.setSortOrder(form.getSortOrder());
        return category;
    }
}
