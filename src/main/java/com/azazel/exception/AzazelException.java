package com.azazel.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AzazelException extends RuntimeException {

    private final HttpStatus status;

    public AzazelException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public static AzazelException notFound(String message) {
        return new AzazelException(message, HttpStatus.NOT_FOUND);
    }

    public static AzazelException badRequest(String message) {
        return new AzazelException(message, HttpStatus.BAD_REQUEST);
    }

    public static AzazelException forbidden(String message) {
        return new AzazelException(message, HttpStatus.FORBIDDEN);
    }

    public static AzazelException conflict(String message) {
        return new AzazelException(message, HttpStatus.CONFLICT);
    }
}
