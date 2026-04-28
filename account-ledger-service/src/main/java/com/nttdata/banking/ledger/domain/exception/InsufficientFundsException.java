package com.nttdata.banking.ledger.domain.exception;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException() {
        super("Saldo no disponible");
    }
}
