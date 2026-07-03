package com.portfolio.core.dto;

import com.portfolio.core.model.ProjectStatus;

import java.math.BigDecimal;
import java.util.Map;

public record PortfolioReportDTO(
        Map<ProjectStatus, Long> projectsByStatus,
        Map<ProjectStatus, BigDecimal> budgetByStatus,
        Double averageDurationClosedProjectsInDays,
        Long totalUniqueMembersAllocated
) {
}
