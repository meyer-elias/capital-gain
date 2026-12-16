package com.nubank.capitalgain.core.calculator.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.nubank.capitalgain.core.calculator.domain.model.OperationError;
import com.nubank.capitalgain.core.calculator.domain.model.OperationResult;
import com.nubank.capitalgain.core.calculator.domain.model.TaxResult;
import com.nubank.capitalgain.core.calculator.domain.model.Trade;
import com.nubank.capitalgain.core.calculator.domain.model.OperationType;
import com.nubank.capitalgain.core.commons.Money;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("CapitalGainSimulation")
class CapitalGainSimulationTest {

    private static final TaxResult NO_TAX = TaxResult.NONE;

    private final CapitalGainSimulation simulation = new CapitalGainSimulation(new TaxPolicy());

    @ParameterizedTest(name = "{0}")
    @MethodSource("challengeCases")
    @DisplayName("Reproduces the cases of the challenge")
    void shouldReproduceTheChallengeCases(String name, List<Trade> trades, List<OperationResult> expected) {
        assertThat(simulation.run(trades)).containsExactlyElementsOf(expected);
    }

    @Test
    @DisplayName("Each run starts from an empty portfolio")
    void shouldNotShareStateBetweenRuns() {
        // leaves 5000 stocks and a loss of 25000 behind
        simulation.run(List.of(buy("10.00", 10000), sell("5.00", 5000)));

        List<OperationResult> results = simulation.run(List.of(buy("10.00", 10000), sell("20.00", 5000)));

        assertThat(results).containsExactly(NO_TAX, tax("10000.00"));
    }

    @Test
    @DisplayName("Returns an error for a sell above the position and goes on with the next trades")
    void shouldReturnErrorWhenSellingMoreThanThePosition() {
        List<OperationResult> results = simulation.run(List.of(
            buy("10.00", 10000),
            sell("20.00", 11000),
            sell("20.00", 5000)));

        assertThat(results).containsExactly(NO_TAX, OperationError.INSUFFICIENT_STOCK, tax("10000.00"));
    }

    @Test
    @DisplayName("A rejected sell does not change the position, the average price nor the loss")
    void shouldNotChangeStateWhenSellIsRejected() {
        List<OperationResult> results = simulation.run(List.of(
            buy("10.00", 10000),
            sell("5.00", 5000),       // loss 25000, 5000 stocks left
            sell("1.00", 5001),       // rejected
            sell("20.00", 5000)));    // profit 50000 - loss 25000 = 25000 -> tax 5000

        assertThat(results).containsExactly(NO_TAX, NO_TAX, OperationError.INSUFFICIENT_STOCK, tax("5000.00"));
    }

    @Test
    @DisplayName("A sell without any stock returns an error")
    void shouldReturnErrorWhenSellingWithoutStock() {
        List<OperationResult> results = simulation.run(List.of(sell("20.00", 1), buy("10.00", 100)));

        assertThat(results).containsExactly(OperationError.INSUFFICIENT_STOCK, NO_TAX);
    }

    static Stream<Arguments> challengeCases() {
        return Stream.of(
            Arguments.of("Case #1",
                List.of(buy("10.00", 100), sell("15.00", 50), sell("15.00", 50)),
                List.of(NO_TAX, NO_TAX, NO_TAX)),
            Arguments.of("Case #2",
                List.of(buy("10.00", 10000), sell("20.00", 5000), sell("5.00", 5000)),
                List.of(NO_TAX, tax("10000.00"), NO_TAX)),
            Arguments.of("Case #3",
                List.of(buy("10.00", 10000), sell("5.00", 5000), sell("20.00", 3000)),
                List.of(NO_TAX, NO_TAX, tax("1000.00"))),
            Arguments.of("Case #4",
                List.of(buy("10.00", 10000), buy("25.00", 5000), sell("15.00", 10000)),
                List.of(NO_TAX, NO_TAX, NO_TAX)),
            Arguments.of("Case #5",
                List.of(buy("10.00", 10000), buy("25.00", 5000), sell("15.00", 10000), sell("25.00", 5000)),
                List.of(NO_TAX, NO_TAX, NO_TAX, tax("10000.00"))),
            Arguments.of("Case #6",
                List.of(buy("10.00", 10000), sell("2.00", 5000), sell("20.00", 2000), sell("20.00", 2000),
                    sell("25.00", 1000)),
                List.of(NO_TAX, NO_TAX, NO_TAX, NO_TAX, tax("3000.00"))),
            Arguments.of("Case #7",
                List.of(buy("10.00", 10000), sell("2.00", 5000), sell("20.00", 2000), sell("20.00", 2000),
                    sell("25.00", 1000), buy("20.00", 10000), sell("15.00", 5000), sell("30.00", 4350),
                    sell("30.00", 650)),
                List.of(NO_TAX, NO_TAX, NO_TAX, NO_TAX, tax("3000.00"), NO_TAX, NO_TAX, tax("3700.00"), NO_TAX)),
            Arguments.of("Case #8",
                List.of(buy("10.00", 10000), sell("50.00", 10000), buy("20.00", 10000), sell("50.00", 10000)),
                List.of(NO_TAX, tax("80000.00"), NO_TAX, tax("60000.00")))
        );
    }

    private static Trade buy(String unitCost, int quantity) {
        return new Trade(OperationType.BUY, quantity, new BigDecimal(unitCost));
    }

    private static Trade sell(String unitCost, int quantity) {
        return new Trade(OperationType.SELL, quantity, new BigDecimal(unitCost));
    }

    private static TaxResult tax(String value) {
        return new TaxResult(new Money(value));
    }
}
