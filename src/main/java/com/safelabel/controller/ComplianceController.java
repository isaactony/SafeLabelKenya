package com.safelabel.controller;

import com.safelabel.dto.response.ApiResponse;
import com.safelabel.dto.response.ComplianceCheckResponse;
import com.safelabel.service.ComplianceService;
import com.safelabel.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceController {

    private final ComplianceService complianceService;

    @PostMapping("/run/{productId}")
    public ResponseEntity<ApiResponse<ComplianceCheckResponse>> run(@PathVariable Long productId) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        ComplianceCheckResponse response = complianceService.runCheck(userId, productId);
        return ResponseEntity.ok(ApiResponse.success("Compliance check completed", response));
    }

    @GetMapping("/history/{productId}")
    public ResponseEntity<ApiResponse<List<ComplianceCheckResponse>>> history(@PathVariable Long productId) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        List<ComplianceCheckResponse> response = complianceService.history(userId, productId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}


