package ra.demo.aop;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class PerformanceLoggingAspect {
    private static final Logger PERFORMANCE_LOGGER = LoggerFactory.getLogger("ra.demo.performance");

    @Around("execution(* ra.demo.controller..*(..)) || execution(* ra.demo.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getDeclaringType().getSimpleName() + "." + signature.getName();
        String requestInfo = getRequestInfo();

        try {
            Object result = joinPoint.proceed();
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            PERFORMANCE_LOGGER.info("[PERF] {}{} completed in {} ms", methodName, requestInfo, durationMs);
            return result;
        } catch (Throwable ex) {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            PERFORMANCE_LOGGER.warn("[PERF] {}{} failed in {} ms. reason={}", methodName, requestInfo, durationMs, ex.getMessage());
            throw ex;
        }
    }

    private String getRequestInfo() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return "";
        }
        HttpServletRequest request = attributes.getRequest();
        return " [" + request.getMethod() + " " + request.getRequestURI() + "]";
    }
}
