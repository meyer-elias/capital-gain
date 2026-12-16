package com.nubank.capitalgain.adapter.cli.in;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.assertj.core.api.Assertions.assertThat;

import com.nubank.capitalgain.adapter.cli.in.request.TradeRequest;
import com.nubank.capitalgain.core.calculator.application.dto.ErrorDto;
import com.nubank.capitalgain.core.calculator.application.dto.OperationResultDto;
import com.nubank.capitalgain.core.calculator.application.dto.TaxDto;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test Case Json Serializer | Deserializar")
class JsonMapperTest {

    private final JsonMapper jsonMapper = new JsonMapper();

    @Test
    @DisplayName("Unserializable Test transform object ")
    void shouldTestSuccessfullyReadString() {
        final String json = """
            [{"operation":"buy","quantity":10000,"unit-cost":10.00},
            {"operation":"sell","quantity":5000,"unit-cost":20.00},
            {"operation":"sell","quantity":5000,"unit-cost":5.00}]}
            """;

        List<TradeRequest> tradesArray = Arrays.asList((TradeRequest[]) jsonMapper.readValue(json, TradeRequest[].class));

        assertThat(tradesArray)
            .hasSize(3)
            .filteredOn(t -> t.typeOperation().equalsIgnoreCase("BUY"))
            .hasSize(1);

        assertThat(tradesArray)
            .filteredOn(t -> t.typeOperation().equalsIgnoreCase("SELL"))
            .hasSize(2);
    }

    @Test
    void shoultTestSuccessfullyWriteString() {
        final List<OperationResultDto> fees = Arrays.asList(
            new TaxDto("0.00"),
            new TaxDto("10000.00"),
            new TaxDto("0.00"));

        final String json = jsonMapper.writeValuesAsString(fees);

        assertThatJson(json)
            .isArray()
            .hasSize(3)
            .isEqualTo("[{tax:0.00},{tax:10000.00},{tax:0.00}]");
    }

    @Test
    @DisplayName("Serializes a list with taxes and errors")
    void shouldWriteTaxesAndErrors() {
        final List<OperationResultDto> results = List.of(
            new TaxDto("0.00"),
            new ErrorDto("Can't sell more stocks than you have"),
            new TaxDto("10000.00"));

        final String json = jsonMapper.writeValuesAsString(results);

        assertThatJson(json)
            .isEqualTo("[{tax:0.00},{error:\"Can't sell more stocks than you have\"},{tax:10000.00}]");
    }
}
