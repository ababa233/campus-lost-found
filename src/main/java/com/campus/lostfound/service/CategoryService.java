package com.campus.lostfound.service;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.exception.NotFoundException;
import com.campus.lostfound.repository.CategoryRepository;
import com.campus.lostfound.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 分类业务逻辑：分类的增删改查，并保证"被引用的分类不可删除"。
 */
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    public CategoryService(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAllByOrderBySortOrderAscIdAsc();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("分类不存在，id=" + id));
    }

    @Transactional
    public Category create(Category form) {
        String name = normalizeName(form.getName());
        if (categoryRepository.existsByName(name)) {
            throw new BusinessException("分类「" + name + "」已存在，请更换名称");
        }
        Category category = new Category();
        category.setName(name);
        category.setIcon(defaultIcon(form.getIcon()));
        category.setDescription(trimToNull(form.getDescription()));
        category.setSortOrder(form.getSortOrder() == null ? 0 : form.getSortOrder());
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, Category form) {
        Category category = getById(id);
        String name = normalizeName(form.getName());
        if (categoryRepository.existsByNameAndIdNot(name, id)) {
            throw new BusinessException("分类「" + name + "」已存在，请更换名称");
        }
        category.setName(name);
        category.setIcon(defaultIcon(form.getIcon()));
        category.setDescription(trimToNull(form.getDescription()));
        category.setSortOrder(form.getSortOrder() == null ? 0 : form.getSortOrder());
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = getById(id);
        long used = itemRepository.countByCategoryId(id);
        if (used > 0) {
            throw new BusinessException("分类「" + category.getName() + "」下还有 " + used + " 条信息，无法删除");
        }
        categoryRepository.delete(category);
    }

    public long countItems(Long categoryId) {
        return itemRepository.countByCategoryId(categoryId);
    }

    private String normalizeName(String name) {
        String value = name == null ? "" : name.trim();
        if (value.isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        return value;
    }

    private String defaultIcon(String icon) {
        return (icon == null || icon.isBlank()) ? "📦" : icon.trim();
    }

    private String trimToNull(String text) {
        if (text == null) {
            return null;
        }
        String value = text.trim();
        return value.isEmpty() ? null : value;
    }
}
