package com.nubank.capitalgain.core.calculator.application.dto;

/**
 * Result of one trade, as returned by the use case.
 */
public sealed interface OperationResultDto permits TaxDto, ErrorDto {

}
