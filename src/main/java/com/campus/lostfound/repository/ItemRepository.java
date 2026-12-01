package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    long countByStatus(ItemStatus status);

    long countByType(ItemType type);

    long countByCategoryId(Long categoryId);

    long countByCreatedAtGreaterThanEqual(LocalDateTime time);

    List<Item> findTop6ByOrderByCreatedAtDesc();

    /** 智能配对：取相反类型的候选记录。 */
    List<Item> findByTypeAndIdNot(ItemType type, Long id);

    /** 配对总览：按类型列出全部记录。 */
    List<Item> findByTypeOrderByCreatedAtDesc(ItemType type);

    /**
     * 按分类统计信息数量，返回 [分类名称, 数量] 数组。
     */
    @Query("select c.name, count(i) from Item i join i.category c group by c.id, c.name order by count(i) desc")
    List<Object[]> countGroupByCategory();
}
