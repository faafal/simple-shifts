package com.rafalcaban.simpleshifts.openapi;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(
        responseCode = "400",
        description = "Invalid request data",
        content = @Content(
                mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                schema = @Schema(implementation = ProblemDetail.class),
                examples = @ExampleObject(value = """
                        {
                          "title": "Bad Request",
                          "status": 400,
                          "detail": "Validation failed",
                          "instance": "/api/v1/employees",
                          "timestamp": "2026-01-15T10:00:00Z",
                          "errors": {
                            "firstName": "First name must not be blank",
                            "lastName": "Last name must not be blank"
                          }
                        }
                        """)))
public @interface BadRequestResponse {
}
