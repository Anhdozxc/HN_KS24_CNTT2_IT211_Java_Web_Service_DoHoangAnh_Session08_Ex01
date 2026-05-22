package com.example.inventory.repository;

import com.example.inventory.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Chỉ lấy mỗi quantity, không load cả Product vào bộ nhớ
    @Query("SELECT p.quantity FROM Product p WHERE p.sku = :sku")
    Integer getStockBySku(@Param("sku") String sku);

    // Update trực tiếp dưới DB bằng JPQL
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity + :qty WHERE p.sku = :sku")
    void addStock(@Param("sku") String sku, @Param("qty") int qty);

    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity - :qty WHERE p.sku = :sku")
    void reduceStock(@Param("sku") String sku, @Param("qty") int qty);
}