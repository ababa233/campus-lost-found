package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemType;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 新增 / 编辑失物招领信息的表单对象（DTO），隔离页面输入与数据库实体。
 */
public class ItemForm {

    private Long id;

    @NotBlank(message = "请填写物品名称")
    @Size(max = 60, message = "物品名称不超过 60 个字符")
    private String title;

    @NotNull(message = "请选择信息类型")
    private ItemType type = ItemType.LOST;

    @NotNull(message = "请选择物品分类")
    private Long categoryId;

    @NotBlank(message = "请填写地点")
    @Size(max = 80, message = "地点不超过 80 个字符")
    private String location;

    @NotNull(message = "请选择发生时间")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime eventDate;

    @Size(max = 500, message = "详细描述不超过 500 个字符")
    private String description;

    @NotBlank(message = "请填写联系人")
    @Size(max = 30, message = "联系人不超过 30 个字符")
    private String contactName;

    @NotBlank(message = "请填写联系电话")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入 11 位有效手机号")
    private String contactPhone;

    /** 认领验证问题（选填），用于防止他人冒领。 */
    @Size(max = 60, message = "验证问题不超过 60 个字符")
    private String verifyQuestion;

    /** 认领验证答案（选填）。 */
    @Size(max = 60, message = "验证答案不超过 60 个字符")
    private String verifyAnswer;

    /** 物品照片地址（选填），可从内置图库选择或填写外链。 */
    @Size(max = 200, message = "图片地址不超过 200 个字符")
    private String imageUrl;

    public static ItemForm from(Item item) {
        ItemForm form = new ItemForm();
        form.setId(item.getId());
        form.setTitle(item.getTitle());
        form.setType(item.getType());
        form.setCategoryId(item.getCategory() == null ? null : item.getCategory().getId());
        form.setLocation(item.getLocation());
        form.setEventDate(item.getEventDate());
        form.setDescription(item.getDescription());
        form.setContactName(item.getContactName());
        form.setContactPhone(item.getContactPhone());
        form.setVerifyQuestion(item.getVerifyQuestion());
        form.setVerifyAnswer(item.getVerifyAnswer());
        form.setImageUrl(item.getImageUrl());
        return form;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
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
}
