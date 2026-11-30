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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class FormattedMessageGetmessage_WithStringObjectarrayThrowable {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"4", "16"})
        public int argumentCount;

        @Param({
                "User {} processed {} items in {} ms with status {}",
                "Request {} from {} completed in {} ms using {}"
        })
        public String messagePattern;

        public java.lang.Object[] args;
        public java.lang.Throwable throwable;
        public FormattedMessage formattedMessage;

        @Setup(Level.Trial)
        public void setup() {
            args = new java.lang.Object[argumentCount];
            for (int i = 0; i < argumentCount; i++) {
                if ((i & 1) == 0) {
                    args[i] = "value-" + i;
                } else {
                    args[i] = i * 17;
                }
            }
            throwable = new java.lang.IllegalStateException("benchmark-exception-" + argumentCount);
            formattedMessage = new FormattedMessage(java.util.Locale.US, messagePattern, args, throwable);
        }
    }

    @Benchmark
    public void getMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.Object[] localArgs = state.args;
        java.lang.Throwable localThrowable = state.throwable;
        java.lang.String localPattern = state.messagePattern;
        FormattedMessage localFormattedMessage = state.formattedMessage;
        blackhole.consume(localArgs);
        blackhole.consume(localThrowable);
        blackhole.consume(localPattern);
        blackhole.consume(localFormattedMessage);
        Message message = localFormattedMessage.getMessage(localPattern, localArgs, localThrowable);
        blackhole.consume(message);
        blackhole.consume(message.getFormattedMessage());
        blackhole.consume(message.getParameters());
        blackhole.consume(message.getThrowable());
    }
}