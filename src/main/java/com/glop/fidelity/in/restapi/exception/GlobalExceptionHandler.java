package com.glop.fidelity.in.restapi.exception;

import com.glop.fidelity.domain.exception.NoFidelityAccountException;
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
}
