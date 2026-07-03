package com.portfolio.core.dto;

import com.portfolio.core.model.Project;
import com.portfolio.core.model.ProjectStatus;
import com.portfolio.core.model.RiskLevel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProjectResponseDTO(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate actualEndDate,
        BigDecimal totalBudget,
        String description,
        MemberResponseDTO manager,
        ProjectStatus status,
        RiskLevel riskLevel,
        List<MemberResponseDTO> members
) {
    public static ProjectResponseDTO from(Project project, RiskLevel riskLevel, List<MemberResponseDTO> members) {
        return new ProjectResponseDTO(
                project.getId(),
                project.getName(),
                project.getStartDate(),
                project.getExpectedEndDate(),
                project.getActualEndDate(),
                project.getTotalBudget(),
                project.getDescription(),
                MemberResponseDTO.from(project.getManager()),
                project.getStatus(),
                riskLevel,
                members
        );
    }
}
