package com.example.sesmail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sesv2.model.TooManyRequestsException;

@RestControllerAdvice
public class EmailErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(EmailErrorHandler.class);

    @ExceptionHandler(TooManyRequestsException.class)
    public ProblemDetail throttled(TooManyRequestsException e) {
        log.warn("SES is throttling us: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Too many emails right now, try again later");
    }

    // MessageRejected, missing credentials, timeouts and everything else from the SDK
    @ExceptionHandler(SdkException.class)
    public ProblemDetail notConfirmed(SdkException e) {
        log.error("SES did not confirm the email", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "The email provider did not confirm the email");
    }
}
