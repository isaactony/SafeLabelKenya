package com.safelabel.controller;

import com.safelabel.dto.request.LabelRequest;
import com.safelabel.dto.response.ApiResponse;
import com.safelabel.dto.response.LabelResponse;
import com.safelabel.service.LabelService;
import com.safelabel.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/labels")
@RequiredArgsConstructor
public class LabelController {

    private final LabelService labelService;

    @PostMapping
    public ResponseEntity<ApiResponse<LabelResponse>> create(@Valid @RequestBody LabelRequest request) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        LabelResponse label = labelService.create(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Label created", label));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LabelResponse>> get(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        LabelResponse label = labelService.get(userId, id);
        return ResponseEntity.ok(ApiResponse.success(label));
    }
}


