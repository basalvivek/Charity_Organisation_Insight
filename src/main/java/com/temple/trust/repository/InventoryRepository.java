package com.temple.trust.repository;

import com.temple.trust.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Query("SELECT i FROM Inventory i WHERE " +
           "(:category IS NULL OR i.category = :category) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:q = '' OR LOWER(i.itemName) LIKE LOWER(CONCAT('%',:q,'%')))")
    Page<Inventory> filter(@Param("category") Inventory.ItemCategory category,
                           @Param("status") Inventory.ItemStatus status,
                           @Param("q") String q,
                           Pageable pageable);

    // Items where availableQuantity <= lowStockThreshold and status is ACTIVE
    @Query("SELECT i FROM Inventory i WHERE i.status = :status AND i.availableQuantity <= i.lowStockThreshold")
    List<Inventory> findLowStockItems(@Param("status") Inventory.ItemStatus status);
}
