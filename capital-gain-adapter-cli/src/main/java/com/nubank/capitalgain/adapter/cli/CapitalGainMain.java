package com.nubank.capitalgain.adapter.cli;

import com.nubank.capitalgain.adapter.cli.in.TaxCalculatorAdapterCli;
import com.nubank.capitalgain.core.calculator.application.TaxCalculatorUseCasePortImpl;

public class CapitalGainMain {

    public static void main(String[] args) {
        TaxCalculatorAdapterCli taxCalculatorAdapterCli = new TaxCalculatorAdapterCli(new TaxCalculatorUseCasePortImpl());
        taxCalculatorAdapterCli.run(System.in, System.out);
    }
}
