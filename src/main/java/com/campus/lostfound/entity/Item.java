package com.campus.lostfound.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 核心业务实体：失物招领信息。
 */
@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 物品标题，例如"黑色雨伞""学生证"。 */
    @Column(nullable = false, length = 60)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItemType type = ItemType.LOST;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItemStatus status = ItemStatus.OPEN;

    /** 分类，多对一；使用 LAZY 并由 Service 层在事务内访问。 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** 丢失 / 拾得地点。 */
    @Column(nullable = false, length = 80)
    private String location;

    /** 丢失 / 拾得时间。 */
    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    @Column(length = 500)
    private String description;

    @Column(name = "contact_name", nullable = false, length = 30)
    private String contactName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    private String contactPhone;

    /** 详情页浏览次数。 */
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    /** 认领验证问题，例如"伞柄是什么颜色"，用于保护物品隐私。 */
    @Column(name = "verify_question", length = 60)
    private String verifyQuestion;

    /** 认领验证答案（教学项目以明文保存，生产环境应做哈希）。 */
    @Column(name = "verify_answer", length = 60)
    private String verifyAnswer;

    /** 物品照片地址，例如 /img/items/umbrella.jpg；为空时页面回退到分类图标。 */
    @Column(name = "image_url", length = 200)
    private String imageUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (viewCount == null) {
            viewCount = 0;
        }
        if (status == null) {
            status = ItemStatus.OPEN;
        }
        if (type == null) {
            type = ItemType.LOST;
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ItemType getType() {
        return type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDateTime getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDateTime eventDate) {
        this.eventDate = eventDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public String getVerifyQuestion() {
        return verifyQuestion;
    }

    public void setVerifyQuestion(String verifyQuestion) {
        this.verifyQuestion = verifyQuestion;
    }

    public String getVerifyAnswer() {
        return verifyAnswer;
    }

    public void setVerifyAnswer(String verifyAnswer) {
        this.verifyAnswer = verifyAnswer;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /** 是否有实物照片。 */
    public boolean isHasImage() {
        return imageUrl != null && !imageUrl.isBlank();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /* ---------------- 页面展示使用的只读派生属性 ---------------- */

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String getEventDateText() {
        return eventDate == null ? "-" : eventDate.format(DATE_TIME_FORMATTER);
    }

    public String getCreatedAtText() {
        return createdAt == null ? "-" : createdAt.format(DATE_TIME_FORMATTER);
    }

    public String getUpdatedAtText() {
        return updatedAt == null ? "-" : updatedAt.format(DATE_TIME_FORMATTER);
    }

    public String getContactInitial() {
        if (contactName == null || contactName.isBlank()) {
            return "?";
        }
        return contactName.trim().substring(0, 1);
    }

    public String getOwnerRole() {
        return type == ItemType.FOUND ? "拾得物品登记人" : "寻物启事发布者";
    }

    /** 是否设置了认领验证问题。 */
    public boolean isVerifyRequired() {
        return verifyQuestion != null && !verifyQuestion.isBlank()
                && verifyAnswer != null && !verifyAnswer.isBlank();
    }

    /** 手机号打码：未认领前只展示前 3 位与后 4 位。 */
    public String getMaskedPhone() {
        if (contactPhone == null || contactPhone.length() < 7) {
            return "***";
        }
        return contactPhone.substring(0, 3) + "****"
                + contactPhone.substring(contactPhone.length() - 4);
    }

    /** 已认领或已归还后才展示完整联系方式。 */
    public boolean isContactVisible() {
        return status != ItemStatus.OPEN;
    }

    /** 是否可以被认领（待认领状态）。 */
    public boolean isClaimable() {
        return status == ItemStatus.OPEN;
    }
}
