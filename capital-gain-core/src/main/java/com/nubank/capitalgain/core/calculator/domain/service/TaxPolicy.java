package com.nubank.capitalgain.core.calculator.domain.service;

import com.nubank.capitalgain.core.calculator.domain.model.Trade;
import com.nubank.capitalgain.core.commons.Money;
import com.nubank.capitalgain.core.commons.Percentage;

/**
 * Tax rule for a sell: 20% of the taxable profit, exempt when the operation total is up to 20000.00.
 */
public final class TaxPolicy {

    private static final Money EXEMPTION_LIMIT = new Money("20000.00");

    private static final Percentage TAX_RATE = new Percentage("0.20");

    /**
     * Calculate the tax of a sell.
     *
     * @param trade         sell trade; its total decides the exemption
     * @param taxableProfit profit left after deducting past losses
     * @return tax to be paid; zero when exempt or without profit
     */
    public Money taxFor(Trade trade, Money taxableProfit) {
        if (isExempt(trade) || !taxableProfit.isPositive()) {
            return Money.ZERO;
        }
        return taxableProfit.multiply(TAX_RATE);
    }

    private boolean isExempt(Trade trade) {
        return !trade.operationTotal().greaterThan(EXEMPTION_LIMIT);
    }
}
