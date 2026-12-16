package com.nubank.capitalgain.core.calculator.model;

/**
 * Result of processing one trade.
 */
public sealed interface OperationResult permits TaxResult, OperationError {

}
