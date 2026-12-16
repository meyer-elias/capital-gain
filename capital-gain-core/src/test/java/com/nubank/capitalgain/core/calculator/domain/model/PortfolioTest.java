package com.nubank.capitalgain.core.calculator.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nubank.capitalgain.core.calculator.domain.exception.IllegalOperationStockException;
import com.nubank.capitalgain.core.commons.Money;
import com.nubank.capitalgain.core.commons.Quantity;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Portfolio")
class PortfolioTest {

    private final Portfolio portfolio = new Portfolio();

    @Test
    @DisplayName("Recalculates the weighted average price on each buy")
    void shouldRecalculateWeightedAveragePriceOnBuy() {
        portfolio.buy(buy("20.00", 10));
        portfolio.sell(sell("20.00", 5));
        portfolio.buy(buy("10.00", 5));

        // average = ((5 x 20.00) + (5 x 10.00)) / 10 = 15.00
        assertThat(portfolio.sell(sell("16.00", 10))).isEqualTo(new Money("10.00"));
    }

    @Test
    @DisplayName("Returns the profit when selling above the average price")
    void shouldReturnProfitWhenSellingAboveAveragePrice() {
        portfolio.buy(buy("10.00", 10000));

        assertThat(portfolio.sell(sell("20.00", 5000))).isEqualTo(new Money("50000.00"));
    }

    @Test
    @DisplayName("Returns zero and keeps the loss to deduct from the next profit")
    void shouldAccumulateLossAndDeductFromNextProfit() {
        portfolio.buy(buy("10.00", 10000));

        assertThat(portfolio.sell(sell("5.00", 5000))).isEqualTo(Money.ZERO);
        // profit 30000 - loss 25000
        assertThat(portfolio.sell(sell("20.00", 3000))).isEqualTo(new Money("5000.00"));
    }

    @Test
    @DisplayName("Deducts the loss across several profits until it is used up")
    void shouldDeductLossAcrossSeveralProfits() {
        portfolio.buy(buy("10.00", 10000));

        assertThat(portfolio.sell(sell("2.00", 5000))).isEqualTo(Money.ZERO);   // loss 40000
        assertThat(portfolio.sell(sell("20.00", 2000))).isEqualTo(Money.ZERO);  // loss left 20000
        assertThat(portfolio.sell(sell("20.00", 2000))).isEqualTo(Money.ZERO);  // loss left 0
        assertThat(portfolio.sell(sell("25.00", 1000))).isEqualTo(new Money("15000.00"));
    }

    @Test
    @DisplayName("A buy does not reset the accumulated loss")
    void shouldKeepAccumulatedLossAfterBuy() {
        portfolio.buy(buy("10.00", 10000));
        portfolio.sell(sell("5.00", 5000));     // loss 25000
        portfolio.buy(buy("10.00", 5000));      // average stays 10.00

        // profit 50000 - loss 25000
        assertThat(portfolio.sell(sell("20.00", 5000))).isEqualTo(new Money("25000.00"));
    }

    @Test
    @DisplayName("Can sell up to the current position, never more")
    void shouldAllowSellingUpToThePosition() {
        portfolio.buy(buy("10.00", 100));

        assertThat(portfolio.canSell(new Quantity(100))).isTrue();
        assertThat(portfolio.canSell(new Quantity(101))).isFalse();

        portfolio.sell(sell("10.00", 100));

        assertThat(portfolio.canSell(new Quantity(1))).isFalse();
    }

    @Test
    @DisplayName("Selling more than the position throws")
    void shouldThrowWhenSellingMoreThanThePosition() {
        portfolio.buy(buy("10.00", 100));

        assertThatThrownBy(() -> portfolio.sell(sell("10.00", 101)))
            .isInstanceOf(IllegalOperationStockException.class);
    }

    @Test
    @DisplayName("A rejected sell does not change the state")
    void shouldNotChangeStateWhenSellIsRejected() {
        portfolio.buy(buy("10.00", 100));

        assertThatThrownBy(() -> portfolio.sell(sell("20.00", 150)))
            .isInstanceOf(IllegalOperationStockException.class);

        assertThat(portfolio.canSell(new Quantity(100))).isTrue();
        assertThat(portfolio.sell(sell("20.00", 100))).isEqualTo(new Money("1000.00"));
    }

    private static Trade buy(String unitCost, int quantity) {
        return new Trade(OperationType.BUY, quantity, new BigDecimal(unitCost));
    }

    private static Trade sell(String unitCost, int quantity) {
        return new Trade(OperationType.SELL, quantity, new BigDecimal(unitCost));
    }
}
