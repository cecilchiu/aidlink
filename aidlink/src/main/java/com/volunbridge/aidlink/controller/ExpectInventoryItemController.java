package com.volunbridge.aidlink.controller;



import com.volunbridge.aidlink.entity.ExpectInventoryItem;
import com.volunbridge.aidlink.enums.ExpectItemStatus;
import com.volunbridge.aidlink.repository.ExpectInventoryItemRepository;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/expect-items")
public class ExpectInventoryItemController {


    private final ExpectInventoryItemRepository repository;

    public ExpectInventoryItemController(ExpectInventoryItemRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "模糊查詢所需物資")
    @GetMapping("/find-item")
    public List<ExpectInventoryItem> findFilteredItems(
            @RequestParam(required = false) String itemName,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) ExpectItemStatus status) {
        return repository.findFilteredExpectItems(itemName, unit, status);
    }

    @PostMapping
    public ExpectInventoryItem create(@RequestBody ExpectInventoryItem item) {
        return repository.save(item);
    }

    @PutMapping("/{id}")
    public ExpectInventoryItem update(@PathVariable Long id, @RequestBody ExpectInventoryItem item) {
        Optional<ExpectInventoryItem> existing = repository.findById(id);
        if (existing.isEmpty()) throw new RuntimeException("物資不存在");
        item.setId(id);
        return repository.save(item);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }

    @PatchMapping("/{id}/status")
    public ExpectInventoryItem updateStatus(@PathVariable Long id, @RequestParam ExpectItemStatus status) {
        ExpectInventoryItem item = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("物資不存在"));
        item.setStatus(status);
        return repository.save(item);
    }
}
