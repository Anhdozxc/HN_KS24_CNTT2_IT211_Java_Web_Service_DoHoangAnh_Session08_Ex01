package com.example.inventory.aspect;

import com.example.inventory.entity.InventoryLog;
import com.example.inventory.repository.InventoryLogRepository;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Aspect
@Component
public class InventoryAspect {

    private final InventoryLogRepository logRepo;

    public InventoryAspect(InventoryLogRepository logRepo) {
        this.logRepo = logRepo;
    }

    // 1. Check Quyền (@Before) - Bắt args()
    @Before("execution(* com.example.inventory.service.InventoryService.deleteProduct(..)) && args(id, username, role)")
    public void checkSecurity(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Access Denied: Only ADMIN can perform this action.");
        }
    }

    // 2. Ghi Log (@AfterReturning) - Bắt args() của hàm stockIn và stockOut
    @AfterReturning("execution(* com.example.inventory.service.InventoryService.stock*(..)) && args(sku, quantity, username, role)")
    public void logActivity(JoinPoint jp, String sku, Integer quantity, String username, String role) {
        String action = jp.getSignature().getName(); // Lấy tên hàm: stockIn hoặc stockOut

        InventoryLog log = new InventoryLog();
        log.setTimestamp(LocalDateTime.now());
        log.setUsername(username);
        log.setAction(action);
        log.setDetail(String.format("[%s] - User: %s performed %s successfully. Quantity changed: %d",
                LocalDateTime.now(), username, action, quantity));

        logRepo.save(log);
    }

    // 3. Đo hiệu năng (@Around)
    @Around("execution(* com.example.inventory.service.InventoryService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = pjp.proceed(); // Cho phép hàm chạy

        long end = System.currentTimeMillis();
        System.out.println("⏳ [Performance] Hàm " + pjp.getSignature().getName() + " chạy mất: " + (end - start) + " ms");

        return result;
    }
}