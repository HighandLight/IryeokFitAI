package com.parkjunhyung.IryeokFitAi.global.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

// @Transactional 메서드 실행 시간 측정용 로그
@Slf4j
@Aspect
@Component
//@Profile("loadtest")  // 실제 개발 서버 prod 레벨의 OpenAI 호출 TS 시간 측정 위해 비활성화
public class TransactionTimingAspect {

    @Around("@annotation(jakarta.transaction.Transactional)")
    public Object measure(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000; // (ns -> ms)
            Signature signature = joinPoint.getSignature();
            String args = Arrays.stream(joinPoint.getArgs()).map(String::valueOf).collect(Collectors.joining(", "));
            log.info(
                    "[PERF-TS] {}.{}({}) - {}ms - thread={}",
                    signature.getDeclaringType().getSimpleName(), signature.getName(), args, elapsedMs, Thread.currentThread().getName()
            );
        }
    }
}
