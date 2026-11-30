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
import org.openjdk.jmh.infra.Blackhole;

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AbstractTDigestAdd_WithTdigest {
    @Param({"100", "1000"})
    public int itemCount;

    public double compression;
    public double baseValue;
    public double step;
    public com.tdunning.math.stats.TDigest source;
    public com.tdunning.math.stats.TDigest target;

    @Setup(Level.Trial)
    public void setupTrial() {
        compression = 100.0d;
        baseValue = 1.0d;
        step = 0.5d;
        source = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
        for (int i = 0; i < itemCount; i++) {
            source.add(baseValue + (i * step));
        }
    }

    @Setup(Level.Invocation)
    public void setupInvocation() {
        target = com.tdunning.math.stats.TDigest.createMergingDigest(compression);
        for (int i = 0; i < itemCount; i++) {
            target.add(baseValue + ((i + itemCount) * step));
        }
    }

    @Benchmark
    public void add(Blackhole blackhole) {
        target.add(source);
        blackhole.consume(target.size());
    }
}