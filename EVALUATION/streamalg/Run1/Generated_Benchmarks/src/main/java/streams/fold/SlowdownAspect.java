package streams.fold;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import java.util.concurrent.TimeUnit;

@Aspect
public class SlowdownAspect {
    private static final long TOKENS = Long.getLong("slowdownTokens", 0L);

    // @Around("execution(* streams.fold.Stream.map(..))")
    @Around("execution(* streams.fold.Stream.filter(..))")
    public Object injectSlowdown(ProceedingJoinPoint pjp) throws Throwable {
        if (TOKENS > 0) {
            Blackhole.consumeCPU(TOKENS);
        }
        return pjp.proceed();
    }
}