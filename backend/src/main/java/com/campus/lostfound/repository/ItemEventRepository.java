package com.campus.lostfound.repository;

import com.campus.lostfound.entity.ItemEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItemEventRepository extends JpaRepository<ItemEvent, Long> {

    List<ItemEvent> findByItemIdOrderByCreatedAtDescIdDesc(Long itemId);

    void deleteByItemId(Long itemId);
}
