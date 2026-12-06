package com.yubi.bondpricing.exception;

public class BondAlreadyExistsException extends RuntimeException {

    public BondAlreadyExistsException(String bondId) {
        super("Bond already exists: " + bondId);
    }
}