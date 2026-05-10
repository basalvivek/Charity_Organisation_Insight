package com.temple.trust.service;

import com.temple.trust.entity.Inventory;
import com.temple.trust.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public Page<Inventory> findAll(String category, String status, String q, Pageable pageable) {
        Inventory.ItemCategory cat = (category != null && !category.isBlank())
            ? Inventory.ItemCategory.valueOf(category) : null;
        Inventory.ItemStatus st = (status != null && !status.isBlank())
            ? Inventory.ItemStatus.valueOf(status) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : "";
        return inventoryRepository.filter(cat, st, search, pageable);
    }

    public Inventory findById(Long id) {
        return inventoryRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Inventory item not found: " + id));
    }

    public List<Inventory> getLowStockItems() {
        return inventoryRepository.findLowStockItems(Inventory.ItemStatus.ACTIVE);
    }

    @Transactional
    public void save(Inventory item) {
        inventoryRepository.save(item);
        log.info("Inventory saved: {}", item.getItemName());
    }

    @Transactional
    public void update(Long id, Inventory form) {
        Inventory existing = findById(id);
        existing.setItemName(form.getItemName());
        existing.setCategory(form.getCategory());
        existing.setUnit(form.getUnit());
        existing.setTotalQuantity(form.getTotalQuantity());
        existing.setAvailableQuantity(form.getAvailableQuantity());
        existing.setDamagedQuantity(form.getDamagedQuantity());
        existing.setLowStockThreshold(form.getLowStockThreshold());
        existing.setNotes(form.getNotes());
        existing.setStatus(form.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(existing);
        log.info("Inventory updated: {} — available: {}", id, existing.getAvailableQuantity());
    }

    // Add stock: increase total and available
    @Transactional
    public void addStock(Long id, int quantity) {
        Inventory item = findById(id);
        item.setTotalQuantity(item.getTotalQuantity() + quantity);
        item.setAvailableQuantity(item.getAvailableQuantity() + quantity);
        item.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(item);
        log.info("Stock added to {}: +{}", item.getItemName(), quantity);
    }

    // Mark damaged: reduce available, increase damaged
    @Transactional
    public void markDamaged(Long id, int quantity) {
        Inventory item = findById(id);
        int canDamage = Math.min(quantity, item.getAvailableQuantity());
        item.setAvailableQuantity(item.getAvailableQuantity() - canDamage);
        item.setDamagedQuantity(item.getDamagedQuantity() + canDamage);
        item.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(item);
        log.info("Marked {} damaged in {}", canDamage, item.getItemName());
    }

    @Transactional
    public void delete(Long id) {
        inventoryRepository.deleteById(id);
        log.info("Inventory deleted: {}", id);
    }
}
