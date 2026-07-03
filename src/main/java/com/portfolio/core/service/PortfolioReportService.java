package com.portfolio.core.service;

import com.portfolio.core.dto.PortfolioReportDTO;
import com.portfolio.core.model.Project;
import com.portfolio.core.model.ProjectStatus;
import com.portfolio.core.repository.ProjectMemberRepository;
import com.portfolio.core.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PortfolioReportService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public PortfolioReportDTO generate() {
        List<Project> allProjects = projectRepository.findAll();

        Map<ProjectStatus, Long> projectsByStatus = allProjects.stream()
                .collect(Collectors.groupingBy(Project::getStatus, Collectors.counting()));

        Map<ProjectStatus, BigDecimal> budgetByStatus = allProjects.stream()
                .collect(Collectors.groupingBy(
                        Project::getStatus,
                        Collectors.reducing(BigDecimal.ZERO, Project::getTotalBudget, BigDecimal::add)
                ));

        // media de duracao dos projetos encerrados, em dias
        OptionalDouble avgDurationOpt = allProjects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.ENCERRADO && p.getActualEndDate() != null)
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getStartDate(), p.getActualEndDate()))
                .average();

        double averageDuration = avgDurationOpt.isPresent() ? avgDurationOpt.getAsDouble() : 0.0;

        long totalUniqueMembers = projectMemberRepository.findDistinctMemberIds().size();

        return new PortfolioReportDTO(projectsByStatus, budgetByStatus, averageDuration, totalUniqueMembers);
    }

}
