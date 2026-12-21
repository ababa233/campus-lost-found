package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.dto.ItemQuery;
import com.campus.lostfound.dto.ItemView;
import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemEvent;
import com.campus.lostfound.entity.ItemEventType;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.exception.BusinessException;
import com.campus.lostfound.exception.NotFoundException;
import com.campus.lostfound.repository.ItemEventRepository;
import com.campus.lostfound.repository.ItemRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 核心业务逻辑：失物招领信息的 CRUD、条件检索、状态流转与统计。
 */
@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CategoryService categoryService;
    private final ItemEventRepository eventRepository;

    public ItemService(ItemRepository itemRepository, CategoryService categoryService,
                       ItemEventRepository eventRepository) {
        this.itemRepository = itemRepository;
        this.categoryService = categoryService;
        this.eventRepository = eventRepository;
    }

    /**
     * 组合条件 + 分页 + 按创建时间倒序检索。
     */
    @Transactional(readOnly = true)
    public Page<Item> search(ItemQuery query) {
        Pageable pageable = PageRequest.of(query.getPage(), query.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return itemRepository.findAll(buildSpecification(query), pageable);
    }

    /**
     * JSON 接口专用：在事务内把实体转换为视图对象，避免懒加载问题。
     */
    @Transactional(readOnly = true)
    public Page<ItemView> searchView(ItemQuery query) {
        Pageable pageable = PageRequest.of(query.getPage(), query.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        return itemRepository.findAll(buildSpecification(query), pageable).map(ItemView::of);
    }

    @Transactional(readOnly = true)
    public ItemView view(Long id) {
        return ItemView.of(getById(id));
    }

    /**
     * 详情视图：累加浏览量并在事务内完成 DTO 映射。
     */
    @Transactional
    public ItemView viewDetail(Long id) {
        return ItemView.of(findDetail(id));
    }

    private Specification<Item> buildSpecification(ItemQuery query) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            String keyword = query.getKeyword();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like),
                        cb.like(cb.lower(root.<String>get("location")), like),
                        cb.like(cb.lower(cb.coalesce(root.<String>get("description"), "")), like),
                        cb.like(cb.lower(root.<String>get("contactName")), like)));
            }
            if (query.getType() != null) {
                predicates.add(cb.equal(root.get("type"), query.getType()));
            }
            if (query.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), query.getStatus()));
            }
            if (query.getCategoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("id"), query.getCategoryId()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Transactional
    public Item findDetail(Long id) {
        Item item = getById(id);
        item.setViewCount(item.getViewCount() == null ? 1 : item.getViewCount() + 1);
        return itemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public Item getById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("失物招领信息不存在，id=" + id));
    }

    @Transactional
    public Item create(ItemForm form) {
        Category category = categoryService.getById(requireCategory(form.getCategoryId()));
        Item item = new Item();
        applyForm(item, form, category);
        item.setStatus(ItemStatus.OPEN);
        item.setViewCount(0);
        Item saved = itemRepository.save(item);
        record(saved, ItemEventType.CREATED, "发布了一条「" + saved.getType().getLabel() + "」信息");
        return saved;
    }

    @Transactional
    public Item update(Long id, ItemForm form) {
        Item item = getById(id);
        String oldQuestion = item.getVerifyQuestion();
        String oldAnswer = item.getVerifyAnswer();
        Category category = categoryService.getById(requireCategory(form.getCategoryId()));
        applyForm(item, form, category);
        // 编辑页不会回显验证答案：留空表示保留原答案；问题留空也保留原问题
        if (form.getVerifyQuestion() == null || form.getVerifyQuestion().isBlank()) {
            item.setVerifyQuestion(oldQuestion);
        }
        if (form.getVerifyAnswer() == null || form.getVerifyAnswer().isBlank()) {
            item.setVerifyAnswer(oldAnswer);
        }
        Item saved = itemRepository.save(item);
        record(saved, ItemEventType.UPDATED, "更新了物品信息与联系方式");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Item item = getById(id);
        eventRepository.deleteByItemId(id);
        itemRepository.delete(item);
    }

    @Transactional
    public Item changeStatus(Long id, ItemStatus target) {
        Item item = getById(id);
        if (target == null) {
            throw new BusinessException("请选择要流转的状态");
        }
        if (!item.getStatus().canMoveTo(target)) {
            throw new BusinessException("状态不能从「" + item.getStatus().getLabel()
                    + "」变更为「" + target.getLabel() + "」");
        }
        item.setStatus(target);
        Item saved = itemRepository.save(item);
        record(saved, ItemEventType.STATUS, "状态变更为「" + target.getLabel() + "」");
        return saved;
    }

    /**
     * 认领：先通过验证问题，再把状态推进到「认领中」，并留下一条事件记录。
     */
    @Transactional
    public Item claim(Long id, String answer) {
        Item item = getById(id);
        if (item.getStatus() == ItemStatus.RETURNED) {
            throw new BusinessException("该物品已归还，无需再次认领");
        }
        if (item.getStatus() == ItemStatus.CLAIMED) {
            throw new BusinessException("该信息已处于认领中，请直接联系发布者核对");
        }
        boolean verified = item.isVerifyRequired();
        if (verified && !normalize(answer).equals(normalize(item.getVerifyAnswer()))) {
            throw new BusinessException("验证答案不正确，请再仔细回忆物品特征");
        }
        item.setStatus(ItemStatus.CLAIMED);
        Item saved = itemRepository.save(item);
        record(saved, ItemEventType.CLAIM,
                verified ? "通过验证问题「" + item.getVerifyQuestion() + "」，进入认领环节"
                        : "未设置验证问题，直接提交认领申请");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<ItemEvent> timeline(Long itemId) {
        return eventRepository.findByItemIdOrderByCreatedAtDescIdDesc(itemId);
    }

    private void record(Item item, ItemEventType type, String note) {
        eventRepository.save(new ItemEvent(item, type, note));
    }

    /** 忽略大小写、空白与常见标点后比较，避免因格式差异误判。 */
    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.replaceAll("[\\s\\p{Punct}，。、；：？！“”‘’（）《》【】]", "")
                .toLowerCase();
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        long total = itemRepository.count();
        long open = itemRepository.countByStatus(ItemStatus.OPEN);
        long claimed = itemRepository.countByStatus(ItemStatus.CLAIMED);
        long returned = itemRepository.countByStatus(ItemStatus.RETURNED);
        long recentWeek = itemRepository.countByCreatedAtGreaterThanEqual(LocalDateTime.now().minusDays(7));
        long lost = itemRepository.countByType(ItemType.LOST);
        long found = itemRepository.countByType(ItemType.FOUND);

        List<DashboardStats.CategoryStat> categoryStats = itemRepository.countGroupByCategory().stream()
                .map(row -> new DashboardStats.CategoryStat((String) row[0], ((Number) row[1]).longValue()))
                .toList();

        return new DashboardStats(total, open, claimed, returned, recentWeek, lost, found, categoryStats);
    }

    @Transactional(readOnly = true)
    public List<Item> latest(int limit) {
        return itemRepository.findTop6ByOrderByCreatedAtDesc().stream().limit(limit).toList();
    }

    private void applyForm(Item item, ItemForm form, Category category) {
        item.setTitle(form.getTitle().trim());
        item.setType(form.getType() == null ? ItemType.LOST : form.getType());
        item.setCategory(category);
        item.setLocation(form.getLocation().trim());
        item.setEventDate(form.getEventDate());
        item.setDescription(form.getDescription() == null || form.getDescription().isBlank()
                ? null : form.getDescription().trim());
        item.setContactName(form.getContactName().trim());
        item.setContactPhone(form.getContactPhone().trim());
        item.setVerifyQuestion(blankToNull(form.getVerifyQuestion()));
        item.setVerifyAnswer(blankToNull(form.getVerifyAnswer()));
        item.setImageUrl(blankToNull(form.getImageUrl()));
    }

    private String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }

    private Long requireCategory(Long categoryId) {
        if (categoryId == null) {
            throw new BusinessException("请选择物品分类");
        }
        return categoryId;
    }
}
