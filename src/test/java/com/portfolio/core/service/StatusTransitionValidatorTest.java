package com.portfolio.core.service;

import com.portfolio.core.exception.InvalidStatusTransitionException;
import com.portfolio.core.model.ProjectStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StatusTransitionValidatorTest {

    private final StatusTransitionValidator validator = new StatusTransitionValidator();

    @Test
    void devePermitirTransicaoParaOProximoStatusDaSequencia() {
        assertDoesNotThrow(() -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.ANALISE_REALIZADA));
        assertDoesNotThrow(() -> validator.validate(ProjectStatus.INICIADO, ProjectStatus.PLANEJADO));
    }

    @Test
    void deveBloquearPuloDeEtapas() {
        assertThrows(InvalidStatusTransitionException.class,
                () -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.INICIADO));
    }

    @Test
    void devePermitirCancelamentoAPartirDeQualquerStatusAtivo() {
        assertDoesNotThrow(() -> validator.validate(ProjectStatus.EM_ANDAMENTO, ProjectStatus.CANCELADO));
        assertDoesNotThrow(() -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.CANCELADO));
    }

    @Test
    void naoDevePermitirMudarStatusDeProjetoJaEncerrado() {
        assertThrows(InvalidStatusTransitionException.class,
                () -> validator.validate(ProjectStatus.ENCERRADO, ProjectStatus.CANCELADO));
    }

    @Test
    void naoDevePermitirMudarStatusDeProjetoJaCancelado() {
        assertThrows(InvalidStatusTransitionException.class,
                () -> validator.validate(ProjectStatus.CANCELADO, ProjectStatus.EM_ANALISE));
    }

}
