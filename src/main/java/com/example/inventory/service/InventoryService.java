package com.example.inventory.service;

import com.example.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class InventoryService {

    private final ProductRepository productRepo;

    public InventoryService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public void stockIn(String sku, Integer quantity, String username, String role) {
        if (productRepo.getStockBySku(sku) == null) {
            throw new RuntimeException("Sản phẩm không tồn tại trong kho!");
        }
        productRepo.addStock(sku, quantity);
    }

    public void stockOut(String sku, Integer quantity, String username, String role) {
        Integer currentStock = productRepo.getStockBySku(sku);
        if (currentStock == null) {
            throw new RuntimeException("Sản phẩm không tồn tại trong kho!");
        }
        if (currentStock < quantity) {
            throw new RuntimeException("Lỗi: Số lượng xuất vượt quá tồn kho!");
        }
        productRepo.reduceStock(sku, quantity);
    }

    public void deleteProduct(Long id, String username, String role) {
        productRepo.deleteById(id);
    }

    public Map<String, Object> inspectInventory() {
        // Logic giả định đếm tổng số sản phẩm
        Map<String, Object> result = new HashMap<>();
        result.put("totalProducts", productRepo.count());
        result.put("status", "Kho đang hoạt động bình thường");
        return result;
    }
}