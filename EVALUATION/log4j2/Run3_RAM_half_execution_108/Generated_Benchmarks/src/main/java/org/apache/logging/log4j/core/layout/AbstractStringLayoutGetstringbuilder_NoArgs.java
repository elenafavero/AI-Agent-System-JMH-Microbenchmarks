package org.apache.logging.log4j.core.layout;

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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractStringLayoutGetstringbuilder_NoArgs {

    @Param({"1", "32", "256"})
    int callsPerInvocation;

    private int capacityAccumulatorSeed;
    private int lengthAccumulatorSeed;

    @Setup(Level.Trial)
    public void setup() {
        capacityAccumulatorSeed = 1;
        lengthAccumulatorSeed = 1;
    }

    @Benchmark
    public void getStringBuilder(org.openjdk.jmh.infra.Blackhole blackhole) {
        int capacityAccumulator = capacityAccumulatorSeed;
        int lengthAccumulator = lengthAccumulatorSeed;

        for (int i = 0; i < callsPerInvocation; i++) {
            java.lang.StringBuilder stringBuilder = AbstractStringLayout.getStringBuilder();
            blackhole.consume(stringBuilder);

            int capacity = stringBuilder.capacity();
            int length = stringBuilder.length();

            capacityAccumulator = 31 * capacityAccumulator + capacity;
            lengthAccumulator = 31 * lengthAccumulator + length;

            blackhole.consume(capacity);
            blackhole.consume(length);
            blackhole.consume(capacityAccumulator);
            blackhole.consume(lengthAccumulator);
        }

        blackhole.consume(capacityAccumulator);
        blackhole.consume(lengthAccumulator);
    }
}