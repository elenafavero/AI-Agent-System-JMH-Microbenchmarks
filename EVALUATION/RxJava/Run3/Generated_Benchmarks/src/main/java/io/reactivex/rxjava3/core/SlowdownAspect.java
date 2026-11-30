package io.reactivex.rxjava3.core;


import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;

@Aspect
public class SlowdownAspect {

    private static final long TOKENS = Long.getLong("slowdownTokens", 0L);

    @Around("execution(* io.reactivex.rxjava3.core.Observable.groupBy(io.reactivex.rxjava3.functions.Function))")
    public Object injectSlowdown(ProceedingJoinPoint pjp) throws Throwable {
        if (TOKENS > 0) {
            Blackhole.consumeCPU(TOKENS);
        }
        return pjp.proceed();
    }
}

