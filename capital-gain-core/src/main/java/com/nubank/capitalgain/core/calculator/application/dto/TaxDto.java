package com.nubank.capitalgain.core.calculator.application.dto;

import java.math.BigDecimal;

/**
 * Tax paid on one trade.
 *
 * @param tax tax value
 */
public record TaxDto(BigDecimal tax) implements OperationResultDto {

    public TaxDto(String tax) {
        this(new BigDecimal(tax));
    }
}
