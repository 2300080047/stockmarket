package com.stockanalyzer.controller;

import com.stockanalyzer.dto.AnalysisResponse;
import com.stockanalyzer.dto.ManualUploadRequest;
import com.stockanalyzer.dto.UploadHistoryResponse;
import com.stockanalyzer.service.StockAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockAnalysisService stockAnalysisService;

    public StockController(StockAnalysisService stockAnalysisService) {
        this.stockAnalysisService = stockAnalysisService;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AnalysisResponse> uploadCsv(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(stockAnalysisService.analyzeCsv(file));
    }

    @PostMapping("/manual")
    public ResponseEntity<AnalysisResponse> uploadManual(@Valid @RequestBody ManualUploadRequest request) {
        return ResponseEntity.ok(stockAnalysisService.analyzeManual(request));
    }

    @GetMapping("/history")
    public ResponseEntity<List<UploadHistoryResponse>> getMyHistory() {
        return ResponseEntity.ok(stockAnalysisService.getHistory(false));
    }

    @GetMapping("/analysis/{id}")
    public ResponseEntity<AnalysisResponse> getAnalysis(@PathVariable Long id) {
        return ResponseEntity.ok(stockAnalysisService.getAnalysisById(id, false));
    }
}
