package com.rafalcaban.simpleshifts.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found for id: " + id);
    }
}
