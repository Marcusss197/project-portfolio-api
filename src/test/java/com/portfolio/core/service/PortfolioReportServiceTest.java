package com.portfolio.core.service;

import com.portfolio.core.model.Member;
import com.portfolio.core.model.Project;
import com.portfolio.core.model.ProjectStatus;
import com.portfolio.core.repository.ProjectMemberRepository;
import com.portfolio.core.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PortfolioReportServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @InjectMocks
    private PortfolioReportService portfolioReportService;

    @Test
    void deveGerarRelatorioComProjetosEmStatusDiferentes() {
        Member manager = Member.builder().id(1L).name("gerente").assignment("gerente").build();

        Project projetoAndamento = Project.builder()
                .id(1L)
                .status(ProjectStatus.EM_ANDAMENTO)
                .totalBudget(new BigDecimal("50000"))
                .startDate(LocalDate.of(2026, 1, 1))
                .expectedEndDate(LocalDate.of(2026, 3, 1))
                .manager(manager)
                .build();

        Project projetoEncerrado = Project.builder()
                .id(2L)
                .status(ProjectStatus.ENCERRADO)
                .totalBudget(new BigDecimal("30000"))
                .startDate(LocalDate.of(2026, 1, 1))
                .actualEndDate(LocalDate.of(2026, 1, 31))
                .expectedEndDate(LocalDate.of(2026, 2, 1))
                .manager(manager)
                .build();

        when(projectRepository.findAll()).thenReturn(List.of(projetoAndamento, projetoEncerrado));
        when(projectMemberRepository.findDistinctMemberIds()).thenReturn(List.of(1L, 2L, 3L));

        var report = portfolioReportService.generate();

        assertEquals(1L, report.projectsByStatus().get(ProjectStatus.EM_ANDAMENTO));
        assertEquals(1L, report.projectsByStatus().get(ProjectStatus.ENCERRADO));
        assertEquals(new BigDecimal("50000"), report.budgetByStatus().get(ProjectStatus.EM_ANDAMENTO));
        assertEquals(30.0, report.averageDurationClosedProjectsInDays());
        assertEquals(3L, report.totalUniqueMembersAllocated());
    }

    @Test
    void deveRetornarMediaZeroQuandoNaoHaProjetosEncerrados() {
        when(projectRepository.findAll()).thenReturn(List.of());
        when(projectMemberRepository.findDistinctMemberIds()).thenReturn(List.of());

        var report = portfolioReportService.generate();

        assertEquals(0.0, report.averageDurationClosedProjectsInDays());
        assertEquals(0L, report.totalUniqueMembersAllocated());
    }

}
