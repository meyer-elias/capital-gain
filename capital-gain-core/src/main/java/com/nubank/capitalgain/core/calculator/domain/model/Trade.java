package com.nubank.capitalgain.core.calculator.domain.model;

import com.nubank.capitalgain.core.commons.Money;
import com.nubank.capitalgain.core.commons.Quantity;
import java.math.BigDecimal;

/**
 * Record that represents a trading operation.
 *
 * @param operationType Buy or sell
 * @param quantity      The quantity of the trade
 * @param unitCost      The unit cost of the trade
 */
public record Trade(OperationType operationType, Quantity quantity, Money unitCost) {

    public Trade(OperationType operationType, int quantity, BigDecimal unitCost) {
        this(operationType, new Quantity(quantity), new Money(unitCost));
    }

    /**
     * Calculate the capital gain.
     *
     * @return The total of the trade
     */
    public Money operationTotal() {
        return unitCost.multiply(quantity);
    }

    /**
     * Check if the trade is a buy operation.
     *
     * @return True if the trade is a buy operation, false otherwise
     */
    public boolean isBuy() {
        return operationType == OperationType.BUY;
    }

    /**
     * Check if the trade is a sell operation.
     *
     * @return True if the trade is a sell operation, false otherwise
     */
    public boolean isSell() {
        return operationType == OperationType.SELL;
    }
}
