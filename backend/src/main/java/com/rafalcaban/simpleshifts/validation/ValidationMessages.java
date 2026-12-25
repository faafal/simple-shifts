package com.rafalcaban.simpleshifts.validation;

public final class ValidationMessages {

    public static final String FIRST_NAME_BLANK = "First name must not be blank";
    public static final String LAST_NAME_BLANK = "Last name must not be blank";
    public static final String DISPLAY_NAME_BLANK = "Display name must not be blank";
    public static final String EMPLOYEE_NULL = "Employee must not be null";
    public static final String EMPLOYEE_ID_NULL = "Employee id must not be null";
    public static final String EMPLOYEE_ID_MISMATCH = "Employee id does not match the request";
    public static final String STARTS_AT_NULL = "Start time must not be null";
    public static final String ENDS_AT_NULL = "End time must not be null";
    public static final String INVALID_TIME_RANGE = "End time must be after start time";

    private ValidationMessages() {
    }
}
