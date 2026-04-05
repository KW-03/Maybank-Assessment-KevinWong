package com.example.maybank.assessment.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object logRequestResponse(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // Log request
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.info("========== REQUEST START ==========");
            log.info("Method      : {}", request.getMethod());
            log.info("URI         : {}", request.getRequestURI());
            log.info("Query Params: {}", request.getQueryString());
            log.info("Controller  : {}", joinPoint.getSignature().getDeclaringTypeName());
            log.info("Action      : {}", joinPoint.getSignature().getName());
            log.info("Arguments   : {}", Arrays.toString(joinPoint.getArgs()));
        }

        Object result;
        try {
            result = joinPoint.proceed();

            long duration = System.currentTimeMillis() - startTime;
            log.info("========== RESPONSE START ==========");
            log.info("Status      : SUCCESS");
            log.info("Duration    : {} ms", duration);
            log.info("Response    : {}", result);
            log.info("====================================");

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("========== RESPONSE ERROR ==========");
            log.error("Status      : FAILED");
            log.error("Duration    : {} ms", duration);
            log.error("Exception   : {}", e.getMessage());
            log.error("====================================");
            throw e;
        }

        return result;
    }
}
