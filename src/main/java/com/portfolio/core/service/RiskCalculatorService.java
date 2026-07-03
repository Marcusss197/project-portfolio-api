package com.portfolio.core.service;

import com.portfolio.core.model.RiskLevel;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class RiskCalculatorService {

    private static final BigDecimal LOW_BUDGET_LIMIT = new BigDecimal("100000");
    private static final BigDecimal HIGH_BUDGET_LIMIT = new BigDecimal("500000");

    public RiskLevel calculate(BigDecimal totalBudget, LocalDate startDate, LocalDate expectedEndDate) {
        long months = ChronoUnit.MONTHS.between(startDate, expectedEndDate);

        boolean highBudget = totalBudget.compareTo(HIGH_BUDGET_LIMIT) > 0;
        boolean longDuration = months > 6;

        if (highBudget || longDuration) {
            return RiskLevel.ALTO;
        }

        boolean lowBudget = totalBudget.compareTo(LOW_BUDGET_LIMIT) <= 0;
        boolean shortDuration = months <= 3;

        if (lowBudget && shortDuration) {
            return RiskLevel.BAIXO;
        }

        return RiskLevel.MEDIO;
    }

}
