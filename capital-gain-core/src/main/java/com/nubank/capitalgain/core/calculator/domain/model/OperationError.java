package com.nubank.capitalgain.core.calculator.domain.model;

/**
 * Business error of one trade. The trade is rejected and does not change the portfolio.
 */
public enum OperationError implements OperationResult {

    INSUFFICIENT_STOCK("Can't sell more stocks than you have");

    private final String message;

    OperationError(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
