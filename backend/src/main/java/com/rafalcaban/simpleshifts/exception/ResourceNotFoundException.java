package com.rafalcaban.simpleshifts.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(ResourceType resourceType, Long id) {
        super(resourceType.getDisplayName() + " not found for id: " + id);
    }
}
