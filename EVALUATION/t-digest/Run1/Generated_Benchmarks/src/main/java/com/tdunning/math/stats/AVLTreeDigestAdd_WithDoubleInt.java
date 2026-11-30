package com.tdunning.math.stats;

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
public class AVLTreeDigestAdd_WithDoubleInt {
    //@Param({"100", "1000"})
    @Param({"100"})
    int itemCount;

    //@Param({"50.0", "100.0"})
    @Param({"50.0"})
    double compression;

    //@Param({"0.1", "1.0"})
    @Param({"0.1"})
    double valueStep;

    //@Param({"1", "4"})
    @Param({"1"})
    int weight;

    com.tdunning.math.stats.AVLTreeDigest digest;
    double[] values;
    int inputWeight;

    @Setup(Level.Iteration)
    public void setup() {
        digest = new com.tdunning.math.stats.AVLTreeDigest(compression);
        values = new double[itemCount];
        double current = valueStep;
        for (int i = 0; i < itemCount; i++) {
            values[i] = current;
            current += valueStep;
        }
        inputWeight = weight;
    }

    @Benchmark
    public void add(org.openjdk.jmh.infra.Blackhole blackhole) {
        com.tdunning.math.stats.AVLTreeDigest localDigest = digest;
        blackhole.consume(localDigest);
        double[] localValues = values;
        blackhole.consume(localValues);
        int localWeight = inputWeight;
        blackhole.consume(localWeight);
        for (int i = 0; i < itemCount; i++) {
            double x = localValues[i];
            blackhole.consume(x);
            localDigest.add(x, localWeight);
        }
        blackhole.consume(localDigest);
    }
}