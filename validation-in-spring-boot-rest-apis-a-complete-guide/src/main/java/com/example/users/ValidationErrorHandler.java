package com.example.users;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ValidationErrorHandler extends ResponseEntityExceptionHandler {

    public record InvalidField(String field, String message) {
    }

    // One @Valid @RequestBody object failed
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<InvalidField> errors = new ArrayList<>();
        ex.getFieldErrors().forEach(error ->
                errors.add(new InvalidField(error.getField(), error.getDefaultMessage())));
        return respond(ex, ex.getBody(), errors, headers, status, request);
    }

    // A constraint on a parameter failed: path variable, query param or List body
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<InvalidField> errors = new ArrayList<>();
        ex.getParameterValidationResults().forEach(result -> {
            String index = result.getContainerIndex() == null ? "" : "[" + result.getContainerIndex() + "]";
            if (result instanceof ParameterErrors bean) {
                String prefix = index.isEmpty() ? "" : index + ".";
                bean.getFieldErrors().forEach(error -> errors.add(
                        new InvalidField(prefix + error.getField(), error.getDefaultMessage())));
            } else {
                String name = result.getMethodParameter().getParameterName();
                result.getResolvableErrors().forEach(error -> errors.add(
                        new InvalidField(name + index, error.getDefaultMessage())));
            }
        });
        return respond(ex, ex.getBody(), errors, headers, status, request);
    }

    private ResponseEntity<Object> respond(Exception ex, ProblemDetail problem, List<InvalidField> errors,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        errors.sort(Comparator.comparing(InvalidField::field).thenComparing(InvalidField::message));
        problem.setDetail("Request validation failed");
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }
}
