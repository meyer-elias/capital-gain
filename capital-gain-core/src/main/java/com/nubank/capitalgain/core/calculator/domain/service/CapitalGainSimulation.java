package com.nubank.capitalgain.core.calculator.domain.service;

import com.nubank.capitalgain.core.calculator.domain.model.OperationError;
import com.nubank.capitalgain.core.calculator.domain.model.OperationResult;
import com.nubank.capitalgain.core.calculator.domain.model.Portfolio;
import com.nubank.capitalgain.core.calculator.domain.model.TaxResult;
import com.nubank.capitalgain.core.calculator.domain.model.Trade;
import com.nubank.capitalgain.core.commons.Money;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Processes the trades of one simulation, in order, and returns one result per trade. A sell above the position is
 * rejected with an error and does not change the portfolio.
 */
public final class CapitalGainSimulation {

    private final TaxPolicy taxPolicy;

    public CapitalGainSimulation(TaxPolicy taxPolicy) {
        this.taxPolicy = Objects.requireNonNull(taxPolicy, "Tax policy must be informed!");
    }

    /**
     * Run a simulation. Each run starts from an empty portfolio, so runs never share state.
     *
     * @param trades trades in the order they happened
     * @return one result per trade, in the same order
     */
    public List<OperationResult> run(List<Trade> trades) {
        Portfolio portfolio = new Portfolio();
        List<OperationResult> results = new ArrayList<>(trades.size());
        for (Trade trade : trades) {
            results.add(process(trade, portfolio));
        }
        return results;
    }

    private OperationResult process(Trade trade, Portfolio portfolio) {
        if (trade.isBuy()) {
            portfolio.buy(trade);
            return TaxResult.NONE;
        }
        if (!portfolio.canSell(trade.quantity())) {
            return OperationError.INSUFFICIENT_STOCK;
        }
        Money taxableProfit = portfolio.sell(trade);
        return new TaxResult(taxPolicy.taxFor(trade, taxableProfit));
    }
}
