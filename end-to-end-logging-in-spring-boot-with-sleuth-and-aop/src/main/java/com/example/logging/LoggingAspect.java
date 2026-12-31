package com.example.logging;

import java.lang.reflect.Parameter;
import java.util.StringJoiner;
import java.util.concurrent.TimeUnit;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private final ObservationRegistry observations;
    private final LogValues logValues;

    public LoggingAspect(ObservationRegistry observations, LogValues logValues) {
        this.observations = observations;
        this.logValues = logValues;
    }

    @Pointcut("within(com.example..*) && ("
            + "@within(org.springframework.web.bind.annotation.RestController) || "
            + "@within(org.springframework.stereotype.Service))")
    void controllersAndServices() {
    }

    @Around("controllersAndServices()")
    public Object logCall(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String call = signature.getDeclaringType().getSimpleName() + "." + signature.getName();

        // Opens a child span, so every method gets its own span ID
        return Observation.createNotStarted("method.call", observations)
                .contextualName(call)
                .lowCardinalityKeyValue("method", call)
                .observeChecked(() -> proceedAndLog(joinPoint, signature, call));
    }

    private Object proceedAndLog(ProceedingJoinPoint joinPoint, MethodSignature signature, String call)
            throws Throwable {
        Logger log = LoggerFactory.getLogger(signature.getDeclaringType());
        if (log.isInfoEnabled()) {
            log.info("--> {}({})", call, describeArgs(signature, joinPoint.getArgs()));
        }
        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();
            if (log.isInfoEnabled()) {
                String shown = signature.getReturnType() == void.class ? "void" : logValues.describe(result);
                log.info("<-- {} returned {} in {} ms", call, shown, millisSince(start));
            }
            return result;
        } catch (Throwable ex) {
            // One line per layer. ApiErrors writes the stack trace, once.
            log.warn("<-- {} threw {} after {} ms", call, ex.getClass().getSimpleName(), millisSince(start));
            throw ex;
        }
    }

    private String describeArgs(MethodSignature signature, Object[] args) {
        Parameter[] parameters = signature.getMethod().getParameters();
        StringJoiner text = new StringJoiner(", ");
        for (int i = 0; i < args.length; i++) {
            boolean masked = parameters[i].isAnnotationPresent(Masked.class);
            text.add(parameters[i].getName() + "=" + (masked ? LogValues.MASK : logValues.describe(args[i])));
        }
        return text.toString();
    }

    private static long millisSince(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
