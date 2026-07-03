package com.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;

public record MemberRequestDTO(

        @NotBlank(message = "nome e obrigatorio")
        String name,

        @NotBlank(message = "atribuicao e obrigatoria")
        String assignment

) {
}
