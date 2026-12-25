package com.rafalcaban.simpleshifts.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ResourceType {

    EMPLOYEE("Employee"),
    SHIFT("Shift");

    private final String displayName;
}
