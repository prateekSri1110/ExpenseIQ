package com.expense.ExpenseIQ.Config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ApplicationLifecycleAspect {

    @Around("execution(* com.expense.ExpenseIQ.Config.TestingStartup.appStart(..))"
            + " || execution(* com.expense.ExpenseIQ.Config.TestingStartup.appShutdown(..))")
    public Object logLifecycle(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        log.info("Starting application lifecycle method: {}", methodName);
        try {
            Object result = joinPoint.proceed();
            log.info("Completed application lifecycle method: {}", methodName);
            return result;
        } catch (Throwable exception) {
            log.error("Application lifecycle method failed: {}", methodName, exception);
            throw exception;
        }
    }
}
