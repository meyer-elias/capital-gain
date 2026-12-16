package com.nubank.capitalgain.adapter.cli.in;

import static org.assertj.core.api.Assertions.assertThat;

import com.nubank.capitalgain.core.calculator.application.TaxCalculatorUseCasePortImpl;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("TaxCalculatorAdapterCli")
class TaxCalculatorAdapterCliTest {

    private final TaxCalculatorAdapterCli cli = new TaxCalculatorAdapterCli(new TaxCalculatorUseCasePortImpl());

    @Test
    @DisplayName("Prints only one JSON list per line, each line being an independent simulation")
    void shouldPrintOnlyTheResultsOfEachLine() {
        String input = """
            [{"operation":"buy", "unit-cost":10.00, "quantity": 100},{"operation":"sell", "unit-cost":15.00, "quantity": 50},{"operation":"sell", "unit-cost":15.00, "quantity": 50}]
            [{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000},{"operation":"sell", "unit-cost":5.00, "quantity": 5000}]

            """;

        assertThat(run(input)).isEqualTo("""
            [{"tax":0.00},{"tax":0.00},{"tax":0.00}]
            [{"tax":0.00},{"tax":10000.00},{"tax":0.00}]
            """);
    }

    @Test
    @DisplayName("Prints the error of a sell above the position in its place")
    void shouldPrintTheErrorOfASellAboveThePosition() {
        String input = """
            [{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 11000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000}]

            """;

        assertThat(run(input)).isEqualTo("""
            [{"tax":0.00},{"error":"Can't sell more stocks than you have"},{"tax":10000.00}]
            """);
    }

    @Test
    @DisplayName("Stops at the first blank line")
    void shouldStopAtTheFirstBlankLine() {
        String input = """
            [{"operation":"buy", "unit-cost":10.00, "quantity": 100}]

            [{"operation":"buy", "unit-cost":10.00, "quantity": 100}]
            """;

        assertThat(run(input)).isEqualTo("""
            [{"tax":0.00}]
            """);
    }

    private String run(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        cli.run(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
            new PrintStream(output, true, StandardCharsets.UTF_8));
        return output.toString(StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
    }
}
