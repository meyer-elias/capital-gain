package com.nubank.capitalgain.core.calculator.domain.model;

import com.nubank.capitalgain.core.calculator.domain.exception.IllegalOperationStockException;
import com.nubank.capitalgain.core.commons.Money;
import com.nubank.capitalgain.core.commons.Quantity;

/**
 * State of one simulation: the stock position, its weighted average price and the loss still to be deducted from
 * future profits.
 */
public final class Portfolio {

    private Quantity position = Quantity.ZERO;

    private Money averagePrice = Money.ZERO;

    private Money accumulatedLoss = Money.ZERO;

    /**
     * Add the bought stocks to the position and recalculate the weighted average price.
     *
     * @param trade buy trade
     */
    public void buy(Trade trade) {
        Quantity newPosition = position.sum(trade.quantity());
        Money totalCost = averagePrice.multiply(position).sum(trade.operationTotal());

        this.averagePrice = totalCost.divide(newPosition);
        this.position = newPosition;
    }

    /**
     * Check if the position covers the quantity.
     *
     * @param quantity quantity to sell
     * @return true if there are enough stocks; otherwise false
     */
    public boolean canSell(Quantity quantity) {
        return !quantity.greaterThan(position);
    }

    /**
     * Remove the sold stocks from the position and return the profit left after deducting the accumulated loss.
     * A loss is kept to be deducted from the next profits.
     *
     * @param trade sell trade
     * @return taxable profit; zero when there is no profit left
     * @throws IllegalOperationStockException if the quantity is greater than the position
     */
    public Money sell(Trade trade) {
        if (!canSell(trade.quantity())) {
            throw new IllegalOperationStockException("The quantity of the order is greater than the position.");
        }

        Money gain = trade.operationTotal().subtract(averagePrice.multiply(trade.quantity()));
        this.position = position.subtract(trade.quantity());

        return deductLoss(gain);
    }

    private Money deductLoss(Money gain) {
        Money taxableProfit = gain.subtract(accumulatedLoss);

        if (taxableProfit.isNegative()) {
            this.accumulatedLoss = accumulatedLoss.subtract(gain);
            return Money.ZERO;
        }

        this.accumulatedLoss = Money.ZERO;
        return taxableProfit;
    }
}
