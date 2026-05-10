package com.temple.trust.service;

import com.temple.trust.entity.Inventory;
import com.temple.trust.entity.Purchase;
import com.temple.trust.repository.InventoryRepository;
import com.temple.trust.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final InventoryRepository inventoryRepository;

    public Page<Purchase> findAll(String category, String q, String from, String to, Pageable pageable) {
        Purchase.PurchaseCategory cat = (category != null && !category.isBlank())
            ? Purchase.PurchaseCategory.valueOf(category) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : "";
        // Use boundary dates instead of null to avoid PostgreSQL type inference issues
        LocalDate dateFrom = (from != null && !from.isBlank()) ? LocalDate.parse(from) : LocalDate.of(1900, 1, 1);
        LocalDate dateTo   = (to   != null && !to.isBlank())   ? LocalDate.parse(to)   : LocalDate.of(2100, 12, 31);
        return purchaseRepository.filter(cat, search, dateFrom, dateTo, pageable);
    }

    public Purchase findById(Long id) {
        return purchaseRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Purchase not found: " + id));
    }

    public List<Inventory> getActiveInventoryItems() {
        return inventoryRepository.findAll().stream()
            .filter(i -> i.getStatus() == Inventory.ItemStatus.ACTIVE)
            .toList();
    }

    public BigDecimal totalSpend() {
        BigDecimal result = purchaseRepository.totalSpend();
        return result != null ? result : BigDecimal.ZERO;
    }

    @Transactional
    public void save(Purchase purchase, Long inventoryId) {
        linkInventory(purchase, inventoryId);
        purchaseRepository.save(purchase);

        // Auto-update inventory stock if linked
        if (purchase.getLinkedInventory() != null) {
            Inventory inv = purchase.getLinkedInventory();
            inv.setTotalQuantity(inv.getTotalQuantity() + purchase.getQuantity());
            inv.setAvailableQuantity(inv.getAvailableQuantity() + purchase.getQuantity());
            inv.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inv);
            log.info("Inventory '{}' updated +{} from purchase", inv.getItemName(), purchase.getQuantity());
        }
        log.info("Purchase saved: {} x{} from {}", purchase.getItemName(), purchase.getQuantity(), purchase.getVendor());
    }

    @Transactional
    public void update(Long id, Purchase form, Long inventoryId) {
        Purchase existing = findById(id);
        existing.setItemName(form.getItemName());
        existing.setQuantity(form.getQuantity());
        existing.setUnit(form.getUnit());
        existing.setAmount(form.getAmount());
        existing.setVendor(form.getVendor());
        existing.setPurchaseDate(form.getPurchaseDate());
        existing.setCategory(form.getCategory());
        existing.setInvoiceNumber(form.getInvoiceNumber());
        existing.setRemarks(form.getRemarks());
        linkInventory(existing, inventoryId);
        purchaseRepository.save(existing);
        log.info("Purchase updated: {}", id);
    }

    @Transactional
    public void delete(Long id) {
        purchaseRepository.deleteById(id);
        log.info("Purchase deleted: {}", id);
    }

    private void linkInventory(Purchase purchase, Long inventoryId) {
        if (inventoryId != null && inventoryId > 0) {
            inventoryRepository.findById(inventoryId)
                .ifPresent(purchase::setLinkedInventory);
        } else {
            purchase.setLinkedInventory(null);
        }
    }
}
