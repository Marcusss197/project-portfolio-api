package com.portfolio.core.service;

import com.portfolio.core.model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskCalculatorServiceTest {

    private final RiskCalculatorService service = new RiskCalculatorService();

    @Test
    void deveRetornarBaixoRiscoParaOrcamentoEPrazoPequenos() {
        RiskLevel risk = service.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 1)
        );

        assertEquals(RiskLevel.BAIXO, risk);
    }

    @Test
    void deveRetornarMedioRiscoQuandoOrcamentoEstaNaFaixaIntermediaria() {
        RiskLevel risk = service.calculate(
                new BigDecimal("250000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 3, 1)
        );

        assertEquals(RiskLevel.MEDIO, risk);
    }

    @Test
    void deveRetornarMedioRiscoQuandoPrazoEstaEntreTresESeisMeses() {
        RiskLevel risk = service.calculate(
                new BigDecimal("50000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 5, 1)
        );

        assertEquals(RiskLevel.MEDIO, risk);
    }

    @Test
    void deveRetornarAltoRiscoQuandoOrcamentoUltrapassaQuinhentosMil() {
        RiskLevel risk = service.calculate(
                new BigDecimal("600000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 2, 1)
        );

        assertEquals(RiskLevel.ALTO, risk);
    }

    @Test
    void deveRetornarAltoRiscoQuandoPrazoUltrapassaSeisMeses() {
        RiskLevel risk = service.calculate(
                new BigDecimal("10000"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 9, 1)
        );

        assertEquals(RiskLevel.ALTO, risk);
    }

}
