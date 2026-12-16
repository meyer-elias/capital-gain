package com.nubank.capitalgain.core.calculator.application.dto;

import com.nubank.capitalgain.core.calculator.domain.model.OperationType;
import java.math.BigDecimal;

public record TradeDto(OperationType operationType, BigDecimal unitCost, int quantity) {

    public TradeDto(OperationType operationType, String unitCost, int quantity) {
        this(operationType, new BigDecimal(unitCost), quantity);
    }

    public TradeDto(String operationType, String unitCost, int quantity) {
        this(OperationType.valueOf(operationType.toUpperCase()), new BigDecimal(unitCost), quantity);
    }
}
