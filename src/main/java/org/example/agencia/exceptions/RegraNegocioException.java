package org.example.agencia.exceptions;

public abstract class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String message) {
        super(message);
    }
}
