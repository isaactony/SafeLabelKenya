package com.safelabel.controller;

import com.safelabel.dto.request.ProductRequest;
import com.safelabel.dto.response.ApiResponse;
import com.safelabel.dto.response.ProductResponse;
import com.safelabel.service.ProductService;
import com.safelabel.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        ProductResponse response = productService.create(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Product created", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> get(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        ProductResponse response = productService.get(userId, id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> listMine() {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        List<ProductResponse> response = productService.listMine(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> update(@PathVariable Long id,
                                                               @Valid @RequestBody ProductRequest request) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        ProductResponse response = productService.update(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        productService.delete(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted", null));
    }
}


