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
public class ReusableMessageFactoryNewmessage_WithStringObjectObject {

    @Param({"16", "128"})
    public int messageSize;

    public org.apache.logging.log4j.message.ReusableMessageFactory factory;
    public String message;
    public Object p0;
    public Object p1;

    @Setup(Level.Trial)
    public void setup() {
        factory = new org.apache.logging.log4j.message.ReusableMessageFactory();
    }

    @Setup(Level.Iteration)
    public void setupInputs() {
        StringBuilder builder = new StringBuilder();
        while (builder.length() < messageSize) {
            builder.append("value={} next={} ");
        }
        message = builder.substring(0, messageSize);
        p0 = Integer.valueOf(messageSize);
        p1 = "payload-" + messageSize;
    }

    @Benchmark
    public void benchmark(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(message);
        blackhole.consume(p0);
        blackhole.consume(p1);
        org.apache.logging.log4j.message.Message result = factory.newMessage(message, p0, p1);
        blackhole.consume(result);
        blackhole.consume(result.getFormattedMessage());
        blackhole.consume(result.getFormat());
        blackhole.consume(result.getParameters());
    }
}