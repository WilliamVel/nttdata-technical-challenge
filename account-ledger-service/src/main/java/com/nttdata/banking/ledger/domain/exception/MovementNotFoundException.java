package com.nttdata.banking.ledger.domain.exception;

public class MovementNotFoundException extends RuntimeException {

    public MovementNotFoundException(Long id) {
        super("Movement not found with id: " + id);
    }
}
