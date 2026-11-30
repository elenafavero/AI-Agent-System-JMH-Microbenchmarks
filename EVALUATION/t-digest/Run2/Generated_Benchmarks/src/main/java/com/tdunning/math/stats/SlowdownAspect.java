package com.tdunning.math.stats;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;

@Aspect
public class SlowdownAspect {

    private static final long TOKENS = Long.getLong("slowdownTokens", 0L);

    //"execution(* com.tdunning.math.stats.AVLTreeDigest.compress())")
    //@Around("execution(* com.tdunning.math.stats.Sort.sort(int[], double[]))")
    @Around("execution(* com.tdunning.math.stats.AVLTreeDigest.compress())")
    public Object injectSlowdown(ProceedingJoinPoint pjp) throws Throwable {
        if (TOKENS > 0) {
            Blackhole.consumeCPU(TOKENS);
        }
        return pjp.proceed();
    }
}