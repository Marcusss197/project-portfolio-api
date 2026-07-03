package com.portfolio.core.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record AllocateMembersDTO(

        @NotEmpty(message = "informe pelo menos um membro")
        List<Long> memberIds

) {
}
