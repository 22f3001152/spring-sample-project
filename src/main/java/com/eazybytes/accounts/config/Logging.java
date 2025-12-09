package com.eazybytes.accounts.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class Logging {

    private static final Logger logger = LoggerFactory.getLogger(Logging.class);

    // pointcut for all controllers
    @Pointcut("within(com.eazybytes.accounts.controller..*)")
    public void controllers() {}

    // pointcut for all services
    @Pointcut("within(com.eazybytes.accounts.services..*)")
    public void services() {}

    @Around("controllers() || services()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        String signature = pjp.getSignature().toShortString();
        Object[] args = pjp.getArgs();
        logger.info("Enter: {} with arguments={}", signature, Arrays.toString(args));
        long start = System.currentTimeMillis();
        try {
            Object result = pjp.proceed();
            long elapsed = System.currentTimeMillis() - start;
            logger.info("Exit: {} returned={} ({} ms)", signature, result, elapsed);
            return result;
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - start;
            logger.error("Exception in {} after {} ms", signature, elapsed, ex);
            throw ex;
        }
    }
}
