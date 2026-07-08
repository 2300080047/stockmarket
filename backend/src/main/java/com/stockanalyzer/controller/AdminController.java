package com.stockanalyzer.controller;

import com.stockanalyzer.dto.AnalysisResponse;
import com.stockanalyzer.dto.UploadHistoryResponse;
import com.stockanalyzer.service.StockAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final StockAnalysisService stockAnalysisService;

    public AdminController(StockAnalysisService stockAnalysisService) {
        this.stockAnalysisService = stockAnalysisService;
    }

    @GetMapping("/history")
    public ResponseEntity<List<UploadHistoryResponse>> getAllHistory() {
        return ResponseEntity.ok(stockAnalysisService.getHistory(true));
    }

    @GetMapping("/analysis/{id}")
    public ResponseEntity<AnalysisResponse> getAnalysis(@PathVariable Long id) {
        return ResponseEntity.ok(stockAnalysisService.getAnalysisById(id, true));
    }
}
