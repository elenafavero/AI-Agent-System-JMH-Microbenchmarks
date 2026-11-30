package streams.fold;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public class SlowdownAspect {

    private static final long SLOWDOWN_NS = Long.getLong("slowdownNanos", 0L);

    @Around("execution(* streams.fold.Stream.flatMap(..))")
    public Object injectSlowdown(ProceedingJoinPoint pjp) throws Throwable {

        // 1. busy-spin PRIMA dell'esecuzione del metodo target
        if (SLOWDOWN_NS > 0) {
            long deadline = System.nanoTime() + SLOWDOWN_NS;
            while (System.nanoTime() < deadline) {
                Thread.onSpinWait();
            }
        }

        // 2. esegui il metodo originale
        return pjp.proceed();
    }
}