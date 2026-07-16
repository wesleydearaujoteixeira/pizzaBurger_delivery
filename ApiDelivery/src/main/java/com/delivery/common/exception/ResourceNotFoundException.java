package com.delivery.common.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource) {
        super(resource + " nao encontrado(a)", HttpStatus.NOT_FOUND);
    }
}
