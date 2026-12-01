package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.ItemService;
import com.campus.lostfound.service.MatchService;
import com.campus.lostfound.service.QrCodeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.Duration;
import java.util.List;

@Controller
@RequestMapping("/items")
public class ItemController {

    /** 内置图库：发布/编辑时可一键选用这些实物照片。 */
    private static final List<String> IMAGE_LIBRARY = List.of(
            "/img/items/umbrella.jpg",
            "/img/items/card.jpg",
            "/img/items/earbuds-case.jpg",
            "/img/items/earpods.jpg",
            "/img/items/keys.jpg",
            "/img/items/textbook.jpg",
            "/img/items/backpack.jpg",
            "/img/items/glasses.jpg",
            "/img/items/usb-drive.jpg",
            "/img/items/thermos.jpg",
            "/img/items/jacket.jpg");

    private final ItemService itemService;
    private final CategoryService categoryService;
    private final MatchService matchService;
    private final QrCodeService qrCodeService;

    public ItemController(ItemService itemService, CategoryService categoryService,
                          MatchService matchService, QrCodeService qrCodeService) {
        this.itemService = itemService;
        this.categoryService = categoryService;
        this.matchService = matchService;
        this.qrCodeService = qrCodeService;
    }

    /** 生成该信息的二维码（PNG），供打印张贴或页面展示。 */
    @GetMapping(value = "/{id}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrcode(@PathVariable Long id) {
        Item item = itemService.getById(id);
        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        String content = baseUrl + "/items/" + item.getId();
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(30)).cachePublic())
                .body(qrCodeService.generatePng(content));
    }

    /** 列表 + 组合条件检索 + 分页。 */
    @GetMapping
    public String list(@ModelAttribute("query") ItemQuery query, Model model) {
        Page<Item> page = itemService.search(query);
        model.addAttribute("page", page);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("types", ItemType.values());
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("active", "items");
        return "items/list";
    }

    /** 详情：累加浏览量，并附带智能配对建议与事件时间线。 */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Item item = itemService.findDetail(id);
        model.addAttribute("item", item);
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("matches", matchService.findMatches(item, 3));
        model.addAttribute("timeline", itemService.timeline(id));
        model.addAttribute("active", "items");
        return "items/detail";
    }

    /** 认领：回答验证问题后进入「认领中」。 */
    @PostMapping("/{id}/claim")
    public String claim(@PathVariable Long id,
                        @RequestParam(required = false) String answer,
                        RedirectAttributes redirectAttributes) {
        try {
            Item item = itemService.claim(id, answer);
            redirectAttributes.addFlashAttribute("success",
                    "认领验证通过，状态已更新为「" + item.getStatus().getLabel() + "」，请尽快联系发布者核对物品");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/items/" + id;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        if (categoryService.findAll().isEmpty()) {
            return "redirect:/categories?needCategory=1";
        }
        model.addAttribute("form", new ItemForm());
        prepareFormModel(model, "create", null);
        return "items/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ItemForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, "create", null);
            return "items/form";
        }
        try {
            Item saved = itemService.create(form);
            redirectAttributes.addFlashAttribute("success", "已发布「" + saved.getTitle() + "」的失物招领信息");
            return "redirect:/items/" + saved.getId();
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormModel(model, "create", null);
            return "items/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Item item = itemService.getById(id);
        model.addAttribute("form", ItemForm.from(item));
        prepareFormModel(model, "edit", item);
        return "items/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") ItemForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        Item current = itemService.getById(id);
        if (bindingResult.hasErrors()) {
            prepareFormModel(model, "edit", current);
            return "items/form";
        }
        try {
            itemService.update(id, form);
            redirectAttributes.addFlashAttribute("success", "信息已更新");
            return "redirect:/items/" + id;
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            prepareFormModel(model, "edit", current);
            return "items/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        Item item = itemService.getById(id);
        String title = item.getTitle();
        itemService.delete(id);
        redirectAttributes.addFlashAttribute("success", "已删除「" + title + "」");
        return "redirect:/items";
    }

    /** 状态流转：待认领 -> 认领中 -> 已归还。 */
    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam ItemStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            Item item = itemService.changeStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "状态已更新为「" + item.getStatus().getLabel() + "」");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/items/" + id;
    }

    private void prepareFormModel(Model model, String mode, Item item) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("types", ItemType.values());
        model.addAttribute("mode", mode);
        model.addAttribute("currentItem", item);
        model.addAttribute("active", "items");
        model.addAttribute("imageLibrary", IMAGE_LIBRARY);
        model.addAttribute("actionUrl", "create".equals(mode) || item == null
                ? "/items" : "/items/" + item.getId());
    }
}
