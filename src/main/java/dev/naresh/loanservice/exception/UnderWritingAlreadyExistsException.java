package dev.naresh.loanservice.exception;

public class UnderWritingAlreadyExistsException extends RuntimeException{
    public UnderWritingAlreadyExistsException(String message) {
        super(message);
    }
}
