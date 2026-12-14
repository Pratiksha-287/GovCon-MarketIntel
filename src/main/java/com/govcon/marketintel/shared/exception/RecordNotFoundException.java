package com.govcon.marketintel.shared.exception;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String label, Long id) {
        super(label + " not found: " + id);
    }
}
