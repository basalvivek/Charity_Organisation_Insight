package com.temple.trust.service;

import com.temple.trust.entity.BorrowedItem;
import com.temple.trust.entity.Inventory;
import com.temple.trust.entity.Member;
import com.temple.trust.repository.BorrowedItemRepository;
import com.temple.trust.repository.InventoryRepository;
import com.temple.trust.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowedItemRepository borrowRepo;
    private final MemberRepository memberRepository;
    private final InventoryRepository inventoryRepository;

    public Page<BorrowedItem> findAll(String status, String q, Pageable pageable) {
        BorrowedItem.BorrowStatus bs = (status != null && !status.isBlank())
            ? BorrowedItem.BorrowStatus.valueOf(status) : null;
        String search = (q != null && !q.isBlank()) ? q.trim() : "";
        return borrowRepo.filter(bs, search, pageable);
    }

    public BorrowedItem findById(Long id) {
        return borrowRepo.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Borrow record not found: " + id));
    }

    public List<BorrowedItem> getOverdue() {
        return borrowRepo.findByStatus(BorrowedItem.BorrowStatus.OVERDUE);
    }

    public long countBorrowed() {
        return borrowRepo.countByStatus(BorrowedItem.BorrowStatus.BORROWED);
    }

    public List<Member> getActiveMembers() {
        return memberRepository.findAll().stream()
            .filter(m -> m.getStatus() == Member.MemberStatus.ACTIVE)
            .toList();
    }

    public List<Inventory> getActiveInventory() {
        return inventoryRepository.findAll().stream()
            .filter(i -> i.getStatus() == Inventory.ItemStatus.ACTIVE)
            .toList();
    }

    @Transactional
    public void save(Long memberId, Long inventoryId, BorrowedItem borrow) {
        Member member = memberRepository.findById(memberId)
            .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        borrow.setMember(member);

        if (inventoryId != null && inventoryId > 0) {
            inventoryRepository.findById(inventoryId).ifPresent(inv -> {
                borrow.setLinkedInventory(inv);
                // Auto-set item name from inventory if not provided
                if (borrow.getItemName() == null || borrow.getItemName().isBlank()) {
                    borrow.setItemName(inv.getItemName());
                }
                // Reduce available stock
                inv.setAvailableQuantity(Math.max(0, inv.getAvailableQuantity() - borrow.getQuantity()));
                inv.setUpdatedAt(LocalDateTime.now());
                inventoryRepository.save(inv);
                log.info("Inventory '{}' reduced by {} (borrowed)", inv.getItemName(), borrow.getQuantity());
            });
        }
        borrowRepo.save(borrow);
        log.info("Borrow saved: {} × {} to {}", borrow.getQuantity(), borrow.getItemName(), member.getFullName());
    }

    @Transactional
    public void markReturned(Long id) {
        BorrowedItem borrow = findById(id);
        if (borrow.getStatus() == BorrowedItem.BorrowStatus.RETURNED) return;

        borrow.setStatus(BorrowedItem.BorrowStatus.RETURNED);
        borrow.setActualReturnDate(LocalDate.now());

        // Restore inventory stock
        if (borrow.getLinkedInventory() != null) {
            Inventory inv = borrow.getLinkedInventory();
            inv.setAvailableQuantity(inv.getAvailableQuantity() + borrow.getQuantity());
            inv.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inv);
            log.info("Inventory '{}' restored by {} (returned)", inv.getItemName(), borrow.getQuantity());
        }
        borrowRepo.save(borrow);
        log.info("Borrow {} marked returned", id);
    }

    @Transactional
    public void syncOverdueStatus() {
        // Update BORROWED items past their expected return date to OVERDUE
        List<BorrowedItem> overdue = borrowRepo.findBorrowedPastDue(BorrowedItem.BorrowStatus.BORROWED, LocalDate.now());
        overdue.forEach(b -> {
            b.setStatus(BorrowedItem.BorrowStatus.OVERDUE);
            borrowRepo.save(b);
        });
        if (!overdue.isEmpty()) log.info("Marked {} borrow records as OVERDUE", overdue.size());
    }

    @Transactional
    public void delete(Long id) {
        BorrowedItem borrow = findById(id);
        // Restore stock if not yet returned
        if (borrow.getStatus() != BorrowedItem.BorrowStatus.RETURNED
            && borrow.getLinkedInventory() != null) {
            Inventory inv = borrow.getLinkedInventory();
            inv.setAvailableQuantity(inv.getAvailableQuantity() + borrow.getQuantity());
            inv.setUpdatedAt(LocalDateTime.now());
            inventoryRepository.save(inv);
        }
        borrowRepo.deleteById(id);
        log.info("Borrow deleted: {}", id);
    }
}
