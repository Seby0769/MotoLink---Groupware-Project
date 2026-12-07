package com.motolink.common.exception;

// Operatia intra in conflict cu date existente (ex. username deja folosit) -> raspuns 409
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
