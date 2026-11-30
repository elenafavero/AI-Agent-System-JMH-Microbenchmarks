package org.apache.logging.log4j.message;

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
public class ReusableMessageFactoryNewmessage_WithStringObjectarray {

    @Param({"2", "8"})
    public int paramCount;

    public org.apache.logging.log4j.message.ReusableMessageFactory factory;
    public java.lang.String messagePattern;
    public java.lang.Object[] params;

    @Setup(Level.Trial)
    public void setup() {
        factory = new org.apache.logging.log4j.message.ReusableMessageFactory();
        messagePattern = createPattern(paramCount);
        params = createParams(paramCount);
    }

    @Benchmark
    public void newMessage(org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String localMessagePattern = messagePattern;
        java.lang.Object[] localParams = params;
        blackhole.consume(localMessagePattern);
        blackhole.consume(localParams);
        for (java.lang.Object param : localParams) {
            blackhole.consume(param);
        }
        org.apache.logging.log4j.message.Message result = factory.newMessage(localMessagePattern, localParams);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getFormat());
        blackhole.consume(result.getParameters());
    }

    private java.lang.String createPattern(int count) {
        java.lang.StringBuilder builder = new java.lang.StringBuilder();
        builder.append("benchmark");
        for (int i = 0; i < count; i++) {
            builder.append(" {}");
        }
        return builder.toString();
    }

    private java.lang.Object[] createParams(int count) {
        java.lang.Object[] values = new java.lang.Object[count];
        for (int i = 0; i < count; i++) {
            values[i] = java.lang.Integer.valueOf(1000 + i);
        }
        return values;
    }
}