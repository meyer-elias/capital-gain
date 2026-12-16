package com.nubank.capitalgain.core.calculator.domain.model;

/**
 * Result of processing one trade.
 */
public sealed interface OperationResult permits TaxResult, OperationError {

}
