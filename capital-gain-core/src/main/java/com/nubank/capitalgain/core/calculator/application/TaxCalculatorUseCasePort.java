package com.nubank.capitalgain.core.calculator.application;

import com.nubank.capitalgain.core.calculator.application.dto.OperationResultDto;
import com.nubank.capitalgain.core.calculator.application.dto.TradeDto;
import java.util.List;

/**
 * Use case port to calculate the tax.
 */
public interface TaxCalculatorUseCasePort {

    /**
     * Calculate the result of each trade of one simulation.
     *
     * @param trades trades in the order they happened
     * @return one result per trade, in the same order
     */
    List<OperationResultDto> calculate(List<TradeDto> trades);
}
