package com.rafalcaban.simpleshifts.exception;

public class InactiveEmployeeException extends RuntimeException {

    public InactiveEmployeeException() {
        super("Inactive employee cannot get new shifts");
    }
}
