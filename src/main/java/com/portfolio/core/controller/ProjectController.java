package com.portfolio.core.controller;

import com.portfolio.core.dto.*;
import com.portfolio.core.model.ProjectStatus;
import com.portfolio.core.service.ProjectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Tag(name = "Projetos", description = "Gerenciamento do ciclo de vida dos projetos do portfolio")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> create(@Valid @RequestBody ProjectRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ProjectRequestDTO dto) {
        return ResponseEntity.ok(projectService.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProjectResponseDTO>> findAll(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) String name,
            Pageable pageable) {
        return ResponseEntity.ok(projectService.findAll(status, name, pageable));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProjectResponseDTO> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeDTO dto) {
        return ResponseEntity.ok(projectService.changeStatus(id, dto.newStatus()));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ProjectResponseDTO> allocateMembers(@PathVariable Long id, @Valid @RequestBody AllocateMembersDTO dto) {
        return ResponseEntity.ok(projectService.allocateMembers(id, dto.memberIds()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
