package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemStatus;

public class StatusRequest {

    private ItemStatus status;

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }
}
