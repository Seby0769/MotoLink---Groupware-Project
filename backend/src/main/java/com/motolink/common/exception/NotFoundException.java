package com.motolink.common.exception;

// Resursa ceruta nu exista (ex. user cu id inexistent) -> raspuns 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
