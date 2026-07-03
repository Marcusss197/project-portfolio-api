package com.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjectRequestDTO(

        @NotBlank(message = "nome e obrigatorio")
        String name,

        @NotNull(message = "data de inicio e obrigatoria")
        LocalDate startDate,

        @NotNull(message = "previsao de termino e obrigatoria")
        LocalDate expectedEndDate,

        LocalDate actualEndDate,

        @NotNull(message = "orcamento e obrigatorio")
        @Positive(message = "orcamento precisa ser maior que zero")
        BigDecimal totalBudget,

        String description,

        @NotNull(message = "gerente responsavel e obrigatorio")
        Long managerId

) {
}
