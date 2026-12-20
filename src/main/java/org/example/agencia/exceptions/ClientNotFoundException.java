package org.example.agencia.exceptions;

public class ClientNotFoundException extends NaoEncontradoException {
    public ClientNotFoundException(String message) {
        super(message);
    }
}
