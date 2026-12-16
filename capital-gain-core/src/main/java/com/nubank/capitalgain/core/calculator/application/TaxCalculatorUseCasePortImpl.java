package com.nubank.capitalgain.core.calculator.application;

import com.nubank.capitalgain.core.calculator.application.dto.ErrorDto;
import com.nubank.capitalgain.core.calculator.application.dto.OperationResultDto;
import com.nubank.capitalgain.core.calculator.application.dto.TaxDto;
import com.nubank.capitalgain.core.calculator.application.dto.TradeDto;
import com.nubank.capitalgain.core.calculator.domain.service.CapitalGainSimulation;
import com.nubank.capitalgain.core.calculator.domain.service.TaxPolicy;
import com.nubank.capitalgain.core.calculator.domain.model.OperationError;
import com.nubank.capitalgain.core.calculator.domain.model.OperationResult;
import com.nubank.capitalgain.core.calculator.domain.model.TaxResult;
import com.nubank.capitalgain.core.calculator.domain.model.Trade;
import java.util.List;
import java.util.Objects;

/**
 * Implementation of the TaxCalculatorUseCasePort: maps the DTOs and delegates to the simulation.
 */
public class TaxCalculatorUseCasePortImpl implements TaxCalculatorUseCasePort {

    private final CapitalGainSimulation simulation;

    /**
     * Wire the domain. The domain packages are not exported by the module, so the core builds its own objects.
     */
    public TaxCalculatorUseCasePortImpl() {
        this(new CapitalGainSimulation(new TaxPolicy()));
    }

    TaxCalculatorUseCasePortImpl(CapitalGainSimulation simulation) {
        this.simulation = Objects.requireNonNull(simulation, "Simulation must be informed!");
    }

    @Override
    public List<OperationResultDto> calculate(List<TradeDto> trades) {
        List<Trade> domainTrades = trades.stream()
            .map(this::toTrade)
            .toList();

        return simulation.run(domainTrades)
            .stream()
            .map(this::toDto)
            .toList();
    }

    private Trade toTrade(TradeDto dto) {
        return new Trade(dto.operationType(), dto.quantity(), dto.unitCost());
    }

    private OperationResultDto toDto(OperationResult result) {
        return switch (result) {
            case TaxResult taxResult -> new TaxDto(taxResult.tax().getValue());
            case OperationError error -> new ErrorDto(error.message());
        };
    }
}
