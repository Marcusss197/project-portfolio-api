package com.portfolio.core.dto;

import com.portfolio.core.model.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeDTO(
        @NotNull(message = "novo status e obrigatorio")
        ProjectStatus newStatus
) {
}
