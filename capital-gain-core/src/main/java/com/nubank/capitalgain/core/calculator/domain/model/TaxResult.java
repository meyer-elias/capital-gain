package com.nubank.capitalgain.core.calculator.domain.model;

import com.nubank.capitalgain.core.commons.Money;
import java.util.Objects;

/**
 * Tax paid on one trade.
 *
 * @param tax tax value
 */
public record TaxResult(Money tax) implements OperationResult {

    /**
     * Result of a trade that pays no tax.
     */
    public static final TaxResult NONE = new TaxResult(Money.ZERO);

    public TaxResult {
        Objects.requireNonNull(tax, "Tax must be informed!");
    }
}
