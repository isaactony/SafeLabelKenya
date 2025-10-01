package com.safelabel.controller;

import com.safelabel.service.ExportService;
import com.safelabel.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/label/pdf/{labelId}")
    public ResponseEntity<byte[]> exportLabelPdf(@PathVariable Long labelId) {
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow();
        byte[] pdf = exportService.exportLabelPdf(userId, labelId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=label-" + labelId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping(value = "/barcode/{contents}", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> barcode(@PathVariable String contents) {
        byte[] png = exportService.generateBarcodePng(contents, 400, 120);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=barcode-" + contents + ".png")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }
}


