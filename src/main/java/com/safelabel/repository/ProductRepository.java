package com.safelabel.repository;

import com.safelabel.model.Product;
import com.safelabel.model.enums.Jurisdiction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    List<Product> findByUserId(Long userId);
    
    List<Product> findByCategory(String category);
    
    List<Product> findByBrand(String brand);
    
    @Query("SELECT p FROM Product p WHERE :jurisdiction MEMBER OF p.targetJurisdictions")
    List<Product> findByTargetJurisdiction(@Param("jurisdiction") Jurisdiction jurisdiction);
    
    List<Product> findByContainsGMOTrue();
    
    List<Product> findByIsImportedTrue();
    
    List<Product> findByUserIdAndActiveTrue(Long userId);
    
    @Query("SELECT p FROM Product p WHERE p.user.id = :userId AND p.name LIKE %:searchTerm%")
    List<Product> searchUserProducts(@Param("userId") Long userId, @Param("searchTerm") String searchTerm);
}

