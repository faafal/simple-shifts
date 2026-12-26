package com.rafalcaban.simpleshifts.exception;

public class ShiftOverlapException extends RuntimeException {

    public ShiftOverlapException() {
        super("Employee already has a shift in this time range");
    }
}
