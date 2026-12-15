package com.glop.fidelity.in.restapi.exception;

import com.glop.fidelity.domain.exception.points.InvalidPointsOperationException;
import com.glop.fidelity.domain.exception.NoFidelityAccountException;
import com.glop.fidelity.domain.exception.points.NotEnoughPointsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(NoFidelityAccountException.class)
    public ErrorResponse handleNoFidelityAccount(NoFidelityAccountException ex){
        return ErrorResponse.builder(ex, ProblemDetail.forStatus(404)).
                build();
    }

    @ExceptionHandler(NotEnoughPointsException.class)
    public ErrorResponse handleNotEnoughPoints(NotEnoughPointsException ex) {
        return ErrorResponse.builder(ex, HttpStatus.CONFLICT, ex.getMessage()).build();
    }

    @ExceptionHandler(InvalidPointsOperationException.class)
    public ErrorResponse handleInvalidPointsOperation(InvalidPointsOperationException ex) {
        return ErrorResponse.builder(ex, HttpStatus.BAD_REQUEST, ex.getMessage()).build();
    }
}
