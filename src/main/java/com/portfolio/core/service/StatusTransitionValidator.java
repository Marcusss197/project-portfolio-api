package com.portfolio.core.service;

import com.portfolio.core.exception.InvalidStatusTransitionException;
import com.portfolio.core.model.ProjectStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StatusTransitionValidator {

    // ordem obrigatoria da sequencia. CANCELADO fica fora, tratado a parte
    private static final List<ProjectStatus> SEQUENCE = List.of(
            ProjectStatus.EM_ANALISE,
            ProjectStatus.ANALISE_REALIZADA,
            ProjectStatus.ANALISE_APROVADA,
            ProjectStatus.INICIADO,
            ProjectStatus.PLANEJADO,
            ProjectStatus.EM_ANDAMENTO,
            ProjectStatus.ENCERRADO
    );

    public void validate(ProjectStatus current, ProjectStatus target) {
        if (current == ProjectStatus.ENCERRADO || current == ProjectStatus.CANCELADO) {
            throw new InvalidStatusTransitionException(
                    "projeto em " + current + " nao pode mais mudar de status");
        }

        if (target == ProjectStatus.CANCELADO) {
            return;
        }

        int currentIndex = SEQUENCE.indexOf(current);
        int targetIndex = SEQUENCE.indexOf(target);

        if (targetIndex != currentIndex + 1) {
            throw new InvalidStatusTransitionException(
                    "nao e possivel ir de " + current + " para " + target + ", a sequencia nao pode ser pulada");
        }
    }

}
