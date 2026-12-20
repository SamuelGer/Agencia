package org.example.agencia.exceptions;

public class SenhasNaoCoincidemException extends RegraNegocioException{
    public SenhasNaoCoincidemException(String message){
        super(message);
    }
}
