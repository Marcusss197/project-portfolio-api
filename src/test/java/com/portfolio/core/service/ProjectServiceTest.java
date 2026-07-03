package com.portfolio.core.service;

import com.portfolio.core.exception.BusinessException;
import com.portfolio.core.exception.MemberAllocationException;
import com.portfolio.core.exception.ResourceNotFoundException;
import com.portfolio.core.dto.ProjectRequestDTO;
import com.portfolio.core.model.Member;
import com.portfolio.core.model.Project;
import com.portfolio.core.model.ProjectStatus;
import com.portfolio.core.model.RiskLevel;
import com.portfolio.core.repository.ProjectMemberRepository;
import com.portfolio.core.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMemberRepository projectMemberRepository;

    @Mock
    private MemberService memberService;

    @Mock
    private RiskCalculatorService riskCalculatorService;

    @Mock
    private StatusTransitionValidator statusTransitionValidator;

    @InjectMocks
    private ProjectService projectService;

    private Project project;

    @BeforeEach
    void setUp() {
        Member manager = Member.builder().id(1L).name("gerente teste").assignment("gerente").build();

        project = Project.builder()
                .id(10L)
                .name("projeto teste")
                .startDate(LocalDate.of(2026, 1, 1))
                .expectedEndDate(LocalDate.of(2026, 4, 1))
                .totalBudget(new BigDecimal("80000"))
                .manager(manager)
                .status(ProjectStatus.EM_ANALISE)
                .allocations(new ArrayList<>())
                .build();
    }

    @Test
    void naoDevePermitirExcluirProjetoIniciado() {
        project.setStatus(ProjectStatus.INICIADO);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        assertThrows(BusinessException.class, () -> projectService.delete(10L));

        verify(projectRepository, never()).delete(any());
    }

    @Test
    void devePermitirExcluirProjetoEmAnalise() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        projectService.delete(10L);

        verify(projectRepository, times(1)).delete(project);
    }

    @Test
    void naoDevePermitirAlocarMaisDeDezMembros() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        List<Long> onzeMembros = List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L);

        assertThrows(MemberAllocationException.class,
                () -> projectService.allocateMembers(10L, onzeMembros));
    }

    @Test
    void naoDevePermitirAlocarMembroComAtribuicaoDiferenteDeFuncionario() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        Member terceirizado = Member.builder().id(2L).name("fulano").assignment("terceirizado").build();
        when(memberService.getMemberOrThrow(2L)).thenReturn(terceirizado);

        assertThrows(MemberAllocationException.class,
                () -> projectService.allocateMembers(10L, List.of(2L)));
    }

    @Test
    void naoDevePermitirAlocarMembroQueJaEstaEmTresProjetosAtivos() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        Member funcionario = Member.builder().id(3L).name("ciclana").assignment("funcionario").build();
        when(memberService.getMemberOrThrow(3L)).thenReturn(funcionario);
        when(projectMemberRepository.countActiveAllocationsByMember(3L)).thenReturn(3L);

        assertThrows(MemberAllocationException.class,
                () -> projectService.allocateMembers(10L, List.of(3L)));
    }

    @Test
    void deveCriarProjetoComSucesso() {
        Member manager = project.getManager();
        when(memberService.getMemberOrThrow(1L)).thenReturn(manager);
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project p = invocation.getArgument(0);
            p.setId(20L);
            return p;
        });
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        ProjectRequestDTO dto = new ProjectRequestDTO(
                "projeto novo", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 1),
                null, new BigDecimal("30000"), "descricao", 1L);

        var response = projectService.create(dto);

        assertEquals("projeto novo", response.name());
        assertEquals(ProjectStatus.EM_ANALISE, response.status());
        assertEquals(RiskLevel.BAIXO, response.riskLevel());
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    void deveAtualizarProjetoComSucesso() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(memberService.getMemberOrThrow(1L)).thenReturn(project.getManager());
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.MEDIO);

        ProjectRequestDTO dto = new ProjectRequestDTO(
                "nome atualizado", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 1),
                null, new BigDecimal("120000"), "nova descricao", 1L);

        var response = projectService.update(10L, dto);

        assertEquals("nome atualizado", response.name());
        assertEquals(new BigDecimal("120000"), response.totalBudget());
    }

    @Test
    void deveLancarExcecaoAoBuscarProjetoInexistente() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> projectService.findById(99L));
    }

    @Test
    void deveBuscarProjetoPorId() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        var response = projectService.findById(10L);

        assertEquals(10L, response.id());
        assertEquals("projeto teste", response.name());
    }

    @Test
    void deveListarProjetosSemFiltro() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Project> page = new PageImpl<>(List.of(project));
        when(projectRepository.findAll(pageable)).thenReturn(page);
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        Page<?> result = projectService.findAll(null, null, pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deveListarProjetosFiltrandoPorStatusENome() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Project> page = new PageImpl<>(List.of(project));
        when(projectRepository.findByStatusAndNameContainingIgnoreCase(ProjectStatus.EM_ANALISE, "teste", pageable))
                .thenReturn(page);
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        Page<?> result = projectService.findAll(ProjectStatus.EM_ANALISE, "teste", pageable);

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deveMudarStatusComSucesso() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        var response = projectService.changeStatus(10L, ProjectStatus.ANALISE_REALIZADA);

        assertEquals(ProjectStatus.ANALISE_REALIZADA, response.status());
        verify(statusTransitionValidator, times(1)).validate(ProjectStatus.EM_ANALISE, ProjectStatus.ANALISE_REALIZADA);
    }

    @Test
    void deveAlocarMembroFuncionarioComSucesso() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));

        Member funcionario = Member.builder().id(5L).name("beltrano").assignment("funcionario").build();
        when(memberService.getMemberOrThrow(5L)).thenReturn(funcionario);
        when(projectMemberRepository.countActiveAllocationsByMember(5L)).thenReturn(0L);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(riskCalculatorService.calculate(any(), any(), any())).thenReturn(RiskLevel.BAIXO);

        var response = projectService.allocateMembers(10L, List.of(5L));

        assertEquals(1, response.members().size());
        assertEquals("beltrano", response.members().get(0).name());
    }

}
