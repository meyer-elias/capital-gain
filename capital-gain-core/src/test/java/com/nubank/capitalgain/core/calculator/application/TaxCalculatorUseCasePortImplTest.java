package com.nubank.capitalgain.core.calculator.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.nubank.capitalgain.core.calculator.application.dto.ErrorDto;
import com.nubank.capitalgain.core.calculator.application.dto.OperationResultDto;
import com.nubank.capitalgain.core.calculator.application.dto.TaxDto;
import com.nubank.capitalgain.core.calculator.application.dto.TradeDto;
import com.nubank.capitalgain.core.calculator.domain.model.OperationType;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The tax rules are covered by the domain tests; here only the mapping and the wiring are checked.
 */
@DisplayName("TaxCalculatorUseCasePortImpl")
class TaxCalculatorUseCasePortImplTest {

    private static final TaxDto NO_TAX = new TaxDto("0.00");

    private final TaxCalculatorUseCasePort useCase = new TaxCalculatorUseCasePortImpl();

    @Test
    @DisplayName("Maps the trades and returns one result per trade, in order")
    void shouldReturnOneResultPerTradeInOrder() {
        List<OperationResultDto> results = useCase.calculate(List.of(
            new TradeDto(OperationType.BUY, "10.00", 10000),
            new TradeDto(OperationType.SELL, "20.00", 5000),
            new TradeDto(OperationType.SELL, "5.00", 5000)));

        assertThat(results).containsExactly(NO_TAX, new TaxDto("10000.00"), NO_TAX);
    }

    @Test
    @DisplayName("Each call is an independent simulation")
    void shouldNotShareStateBetweenCalls() {
        // leaves 2000 stocks behind
        useCase.calculate(List.of(
            new TradeDto(OperationType.BUY, "10.00", 10000),
            new TradeDto(OperationType.SELL, "5.00", 5000),
            new TradeDto(OperationType.SELL, "20.00", 3000)));

        List<OperationResultDto> results = useCase.calculate(List.of(
            new TradeDto(OperationType.BUY, "10.00", 10000),
            new TradeDto(OperationType.BUY, "25.00", 5000),
            new TradeDto(OperationType.SELL, "15.00", 10000)));

        assertThat(results).containsExactly(NO_TAX, NO_TAX, NO_TAX);
    }

    @Test
    @DisplayName("Maps an insufficient stock error to its message")
    void shouldMapInsufficientStockError() {
        List<OperationResultDto> results = useCase.calculate(List.of(
            new TradeDto(OperationType.BUY, "10.00", 100),
            new TradeDto(OperationType.SELL, "10.00", 101)));

        assertThat(results).containsExactly(NO_TAX, new ErrorDto("Can't sell more stocks than you have"));
    }
}
