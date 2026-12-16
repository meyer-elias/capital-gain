package com.nubank.capitalgain.core.calculator.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.nubank.capitalgain.core.calculator.domain.model.Trade;
import com.nubank.capitalgain.core.calculator.domain.model.OperationType;
import com.nubank.capitalgain.core.commons.Money;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TaxPolicy")
class TaxPolicyTest {

    private final TaxPolicy taxPolicy = new TaxPolicy();

    @Test
    @DisplayName("Charges 20% of the profit when the operation total is above 20000.00")
    void shouldChargeTwentyPercentAboveTheExemptionLimit() {
        Trade trade = sell("20.00", 5000);  // total 100000.00

        assertThat(taxPolicy.taxFor(trade, new Money("50000.00"))).isEqualTo(new Money("10000.00"));
    }

    @Test
    @DisplayName("Charges tax when the operation total is just above 20000.00")
    void shouldChargeTaxJustAboveTheExemptionLimit() {
        Trade trade = sell("20000.01", 1);

        assertThat(taxPolicy.taxFor(trade, new Money("10000.00"))).isEqualTo(new Money("2000.00"));
    }

    @Test
    @DisplayName("Is exempt when the operation total is exactly 20000.00")
    void shouldBeExemptAtTheExemptionLimit() {
        Trade trade = sell("20.00", 1000);  // total 20000.00

        assertThat(taxPolicy.taxFor(trade, new Money("10000.00"))).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("Is exempt when the operation total is below 20000.00")
    void shouldBeExemptBelowTheExemptionLimit() {
        Trade trade = sell("15.00", 50);  // total 750.00

        assertThat(taxPolicy.taxFor(trade, new Money("250.00"))).isEqualTo(Money.ZERO);
    }

    @Test
    @DisplayName("Charges nothing when there is no taxable profit")
    void shouldChargeNothingWithoutTaxableProfit() {
        Trade trade = sell("15.00", 10000);  // total 150000.00

        assertThat(taxPolicy.taxFor(trade, Money.ZERO)).isEqualTo(Money.ZERO);
    }

    private static Trade sell(String unitCost, int quantity) {
        return new Trade(OperationType.SELL, quantity, new BigDecimal(unitCost));
    }
}
