package com.glop.fidelity.domain.exception.points;

public class NotEnoughPointsException extends RuntimeException {

    public NotEnoughPointsException(int balance, int points) {
        super("Solde insuffisant : vous avez " + balance + " pts sur les " + points + " pts nécessaires.");
    }
}
