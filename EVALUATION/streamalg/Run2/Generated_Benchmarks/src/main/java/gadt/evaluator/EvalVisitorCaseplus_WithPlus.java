package gadt.evaluator;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class EvalVisitorCaseplus_WithPlus {
    @State(Scope.Thread)
    public static class BenchmarkState {
        //@Param({"10", "1000"})
        @Param({"10"})
        public int itemCount;

        public EvalVisitor visitor;
        public Plus[] expressions;
        public int baseLeft;
        public int baseRight;

        @Setup(Level.Trial)
        public void setup() {
            visitor = new EvalVisitor();
            baseLeft = 37;
            baseRight = 73;
            expressions = new Plus[itemCount];
            for (int i = 0; i < itemCount; i++) {
                expressions[i] = new Plus(
                        new IntLit(baseLeft + i),
                        new Plus(
                                new IntLit(baseRight + i),
                                new IntLit(baseLeft + baseRight + i)
                        )
                );
            }
        }
    }

    @Benchmark
    public void casePlus(BenchmarkState state, Blackhole blackhole) {
        for (int i = 0; i < state.itemCount; i++) {
            blackhole.consume(state.visitor.casePlus(state.expressions[i]));
        }
    }
}