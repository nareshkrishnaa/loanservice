package dev.naresh.loanservice.exception;

public class UnderwritingNotFoundException extends RuntimeException{
    public UnderwritingNotFoundException(String message) {
        super(message);
    }
}
