package com.motolink.common.exception;

// Datele trimise nu sunt acceptate (ex. fisier care nu e imagine JPEG/PNG) -> raspuns 400
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
