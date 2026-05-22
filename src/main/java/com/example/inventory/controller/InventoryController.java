package com.example.inventory.controller;

import com.example.inventory.dto.StockRequest;
import com.example.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @PostMapping("/stock-in")
    public ResponseEntity<String> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        service.stockIn(request.sku(), request.quantity(), username, role);
        return ResponseEntity.ok("Nhập kho thành công!");
    }

    @PostMapping("/stock-out")
    public ResponseEntity<String> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        service.stockOut(request.sku(), request.quantity(), username, role);
        return ResponseEntity.ok("Xuất kho thành công!");
    }

    @GetMapping("/inspect")
    public ResponseEntity<?> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {
        return ResponseEntity.ok(service.inspectInventory());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        service.deleteProduct(id, username, role);
        return ResponseEntity.ok("Xóa sản phẩm thành công!");
    }
}