package org.apache.logging.log4j.core.filter;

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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
@State(Scope.Benchmark)
public class ThresholdFilterCreatefilter_WithLevelResultResult {
    @Param({"ERROR", "WARN", "INFO"})
    public String levelName;

    @Param({"ACCEPT", "NEUTRAL"})
    public String matchName;

    @Param({"DENY", "NEUTRAL"})
    public String mismatchName;

    public org.apache.logging.log4j.Level levelValue;
    public org.apache.logging.log4j.core.Filter.Result matchValue;
    public org.apache.logging.log4j.core.Filter.Result mismatchValue;

    @Setup(Level.Trial)
    public void setup() {
        levelValue = org.apache.logging.log4j.Level.valueOf(levelName);
        matchValue = org.apache.logging.log4j.core.Filter.Result.valueOf(matchName);
        mismatchValue = org.apache.logging.log4j.core.Filter.Result.valueOf(mismatchName);
    }

    @Benchmark
    public void createFilter(org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.Filter filter =
                ThresholdFilter.createFilter(levelValue, matchValue, mismatchValue);
        blackhole.consume(levelValue);
        blackhole.consume(matchValue);
        blackhole.consume(mismatchValue);
        blackhole.consume(filter);
    }
}