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

    @Around("execution(* io.reactivex.rxjava3.core.Flowable.buffer(int, int))")
    //@Around("execution(* io.reactivex.rxjava3.core.Observable.flatMap(io.reactivex.rxjava3.functions.Function))")
    //@Around("execution(* io.reactivex.rxjava3.core.Completable.fromCallable(..))")
    public Object injectSlowdown(ProceedingJoinPoint pjp) throws Throwable {
        if (TOKENS > 0) {
            Blackhole.consumeCPU(TOKENS);
        }
        return pjp.proceed();
    }
}