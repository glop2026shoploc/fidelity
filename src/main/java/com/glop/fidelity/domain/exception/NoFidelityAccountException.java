package com.glop.fidelity.domain.exception;

public class NoFidelityAccountException extends RuntimeException {
    public NoFidelityAccountException(String message) {
        super(message);
    }
    public NoFidelityAccountException() {
        super("Pas de compte fidélité.");
    }
}
