package com.nubank.capitalgain.adapter.cli.in;

import com.nubank.capitalgain.adapter.cli.in.request.TradeRequest;
import com.nubank.capitalgain.core.calculator.application.TaxCalculatorUseCasePort;
import com.nubank.capitalgain.core.calculator.application.dto.TradeDto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class TaxCalculatorAdapterCli {

    private final TaxCalculatorUseCasePort taxCalculateUseCase;

    private final JsonMapper jsonMapper = new JsonMapper();

    public TaxCalculatorAdapterCli(TaxCalculatorUseCasePort taxCalculateUseCase) {
        this.taxCalculateUseCase = Objects.requireNonNull(taxCalculateUseCase, "Use case must be informed!");
    }

    public void calculate() {
        System.out.println("..::Tax calculator | Capital Gain:::..\n");
        Scanner scanner = new Scanner(System.in);
        List<List<TradeDto>> simulations = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank()) {
                break;
            }
            List<TradeRequest> tradesArray = Arrays.asList((TradeRequest[]) jsonMapper.readValue(line, TradeRequest[].class));

            simulations.add(tradesArray
                .stream()
                .map(this::mapperFrom)
                .toList());
        }
        scanner.close();
        simulations.forEach(trades -> System.out.println(jsonMapper.writeValuesAsString(taxCalculateUseCase.calculate(trades))));
    }

    private TradeDto mapperFrom(TradeRequest tradeRequest) {
        return new TradeDto(tradeRequest.typeOperation(), tradeRequest.unitCost(), tradeRequest.quantity());
    }
}
