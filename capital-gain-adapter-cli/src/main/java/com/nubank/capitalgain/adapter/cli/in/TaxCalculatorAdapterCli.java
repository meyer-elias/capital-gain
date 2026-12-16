package com.nubank.capitalgain.adapter.cli.in;

import com.nubank.capitalgain.adapter.cli.in.request.TradeRequest;
import com.nubank.capitalgain.core.calculator.application.TaxCalculatorUseCasePort;
import com.nubank.capitalgain.core.calculator.application.dto.TradeDto;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * CLI adapter: reads one simulation per line until a blank line and prints one JSON result list per simulation.
 * Only the results go to the output, so it can be piped to other programs.
 */
public class TaxCalculatorAdapterCli {

    private final TaxCalculatorUseCasePort taxCalculateUseCase;

    private final JsonMapper jsonMapper = new JsonMapper();

    public TaxCalculatorAdapterCli(TaxCalculatorUseCasePort taxCalculateUseCase) {
        this.taxCalculateUseCase = Objects.requireNonNull(taxCalculateUseCase, "Use case must be informed!");
    }

    /**
     * Process every simulation of the input.
     *
     * @param input  one JSON list of trades per line, ended by a blank line
     * @param output receives one JSON list of results per simulation
     */
    public void run(InputStream input, PrintStream output) {
        Scanner scanner = new Scanner(input);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank()) {
                break;
            }
            output.println(jsonMapper.writeValuesAsString(taxCalculateUseCase.calculate(toTrades(line))));
        }
    }

    private List<TradeDto> toTrades(String line) {
        return Arrays.stream(jsonMapper.readValue(line, TradeRequest[].class))
            .map(this::toTrade)
            .toList();
    }

    private TradeDto toTrade(TradeRequest tradeRequest) {
        return new TradeDto(tradeRequest.operationType(), tradeRequest.unitCost(), tradeRequest.quantity());
    }
}
