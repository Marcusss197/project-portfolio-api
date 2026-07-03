package com.portfolio.core.controller;

import com.portfolio.core.dto.PortfolioReportDTO;
import com.portfolio.core.service.PortfolioReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Relatorios", description = "Relatorio resumido do portfolio de projetos")
public class ReportController {

    private final PortfolioReportService portfolioReportService;

    @GetMapping("/portfolio")
    public ResponseEntity<PortfolioReportDTO> getPortfolioReport() {
        return ResponseEntity.ok(portfolioReportService.generate());
    }

}
