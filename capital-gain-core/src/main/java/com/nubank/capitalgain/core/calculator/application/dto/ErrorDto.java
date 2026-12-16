package com.nubank.capitalgain.core.calculator.application.dto;

/**
 * Business error of one trade.
 *
 * @param error error message
 */
public record ErrorDto(String error) implements OperationResultDto {

}
