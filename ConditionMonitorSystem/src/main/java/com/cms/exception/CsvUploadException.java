package com.cms.exception;

import java.util.List;

public class CsvUploadException extends RuntimeException {

    private final List<String> errors;

    public CsvUploadException(String message, List<String> errors) {
        super(message);
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
