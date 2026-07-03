package com.portfolio.core.service;

import com.portfolio.core.dto.*;
import com.portfolio.core.exception.BusinessException;
import com.portfolio.core.exception.MemberAllocationException;
import com.portfolio.core.exception.ResourceNotFoundException;
import com.portfolio.core.model.*;
import com.portfolio.core.repository.ProjectMemberRepository;
import com.portfolio.core.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private static final int MIN_MEMBERS = 1;
    private static final int MAX_MEMBERS = 10;
    private static final int MAX_ACTIVE_PROJECTS_PER_MEMBER = 3;
    private static final String REQUIRED_ASSIGNMENT = "funcionario";

    private static final Set<ProjectStatus> NOT_DELETABLE_STATUSES = Set.of(
            ProjectStatus.INICIADO, ProjectStatus.EM_ANDAMENTO, ProjectStatus.ENCERRADO
    );

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final MemberService memberService;
    private final RiskCalculatorService riskCalculatorService;
    private final StatusTransitionValidator statusTransitionValidator;

    @Transactional
    public ProjectResponseDTO create(ProjectRequestDTO dto) {
        Member manager = memberService.getMemberOrThrow(dto.managerId());

        Project project = Project.builder()
                .name(dto.name())
                .startDate(dto.startDate())
                .expectedEndDate(dto.expectedEndDate())
                .actualEndDate(dto.actualEndDate())
                .totalBudget(dto.totalBudget())
                .description(dto.description())
                .manager(manager)
                .status(ProjectStatus.EM_ANALISE)
                .build();

        Project saved = projectRepository.save(project);
        return toResponseDTO(saved);
    }

    @Transactional
    public ProjectResponseDTO update(Long id, ProjectRequestDTO dto) {
        Project project = getProjectOrThrow(id);
        Member manager = memberService.getMemberOrThrow(dto.managerId());

        project.setName(dto.name());
        project.setStartDate(dto.startDate());
        project.setExpectedEndDate(dto.expectedEndDate());
        project.setActualEndDate(dto.actualEndDate());
        project.setTotalBudget(dto.totalBudget());
        project.setDescription(dto.description());
        project.setManager(manager);

        return toResponseDTO(projectRepository.save(project));
    }

    public ProjectResponseDTO findById(Long id) {
        return toResponseDTO(getProjectOrThrow(id));
    }

    public Page<ProjectResponseDTO> findAll(ProjectStatus status, String name, Pageable pageable) {
        Page<Project> page;

        boolean hasStatus = status != null;
        boolean hasName = StringUtils.hasText(name);

        if (hasStatus && hasName) {
            page = projectRepository.findByStatusAndNameContainingIgnoreCase(status, name, pageable);
        } else if (hasStatus) {
            page = projectRepository.findByStatus(status, pageable);
        } else if (hasName) {
            page = projectRepository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            page = projectRepository.findAll(pageable);
        }

        return page.map(this::toResponseDTO);
    }

    @Transactional
    public ProjectResponseDTO changeStatus(Long id, ProjectStatus newStatus) {
        Project project = getProjectOrThrow(id);
        statusTransitionValidator.validate(project.getStatus(), newStatus);
        project.setStatus(newStatus);
        return toResponseDTO(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        Project project = getProjectOrThrow(id);

        if (NOT_DELETABLE_STATUSES.contains(project.getStatus())) {
            throw new BusinessException(
                    "projeto com status " + project.getStatus() + " nao pode ser excluido");
        }

        projectRepository.delete(project);
    }

    @Transactional
    public ProjectResponseDTO allocateMembers(Long projectId, List<Long> memberIds) {
        Project project = getProjectOrThrow(projectId);

        List<Long> distinctIds = memberIds.stream().distinct().toList();

        if (distinctIds.size() < MIN_MEMBERS || distinctIds.size() > MAX_MEMBERS) {
            throw new MemberAllocationException(
                    "um projeto precisa ter entre " + MIN_MEMBERS + " e " + MAX_MEMBERS + " membros alocados");
        }

        // limpa e recria as alocacoes do zero, mais facil que ficar comparando lista antiga com nova
        // TODO: se der tempo, trocar por um diff de verdade em vez de recriar tudo toda vez
        project.getAllocations().clear();

        for (Long memberId : distinctIds) {
            Member member = memberService.getMemberOrThrow(memberId);

            if (!REQUIRED_ASSIGNMENT.equalsIgnoreCase(member.getAssignment())) {
                throw new MemberAllocationException(
                        "membro " + member.getName() + " nao tem atribuicao de funcionario e nao pode ser alocado");
            }

            long activeAllocations = projectMemberRepository.countActiveAllocationsByMember(memberId);
            boolean alreadyOnThisProject = project.getAllocations().stream()
                    .anyMatch(a -> a.getMember().getId().equals(memberId));

            if (activeAllocations >= MAX_ACTIVE_PROJECTS_PER_MEMBER && !alreadyOnThisProject) {
                throw new MemberAllocationException(
                        "membro " + member.getName() + " ja esta alocado no limite de "
                                + MAX_ACTIVE_PROJECTS_PER_MEMBER + " projetos ativos simultaneos");
            }

            ProjectMember allocation = ProjectMember.builder()
                    .project(project)
                    .member(member)
                    .allocatedAt(LocalDateTime.now())
                    .build();

            project.getAllocations().add(allocation);
        }

        Project saved = projectRepository.save(project);
        return toResponseDTO(saved);
    }

    private Project getProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("projeto nao encontrado com id " + id));
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        RiskLevel risk = riskCalculatorService.calculate(
                project.getTotalBudget(), project.getStartDate(), project.getExpectedEndDate());

        List<MemberResponseDTO> members = project.getAllocations().stream()
                .map(a -> MemberResponseDTO.from(a.getMember()))
                .toList();

        return ProjectResponseDTO.from(project, risk, members);
    }

}
