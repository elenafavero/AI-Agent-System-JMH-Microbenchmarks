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
public class FormattedMessageGetformattedmessage_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public java.util.Locale locale;
        public java.lang.String messagePattern;
        public java.lang.Object[] arguments;
        public org.apache.logging.log4j.message.FormattedMessage formattedMessage;

        @Setup(Level.Trial)
        public void setup() {
            this.locale = java.util.Locale.US;
            java.lang.StringBuilder builder = new java.lang.StringBuilder();
            java.util.List<java.lang.Object> args = new java.util.ArrayList<java.lang.Object>(itemCount);
            for (int i = 0; i < itemCount; i++) {
                if (i > 0) {
                    builder.append(' ');
                }
                builder.append("value{").append(i).append('}');
                args.add(java.lang.Integer.valueOf(i + itemCount));
            }
            this.messagePattern = builder.toString();
            this.arguments = args.toArray(new java.lang.Object[0]);
            this.formattedMessage = new org.apache.logging.log4j.message.FormattedMessage(this.locale, this.messagePattern, this.arguments);
        }
    }

    @Benchmark
    public void getFormattedMessage(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.formattedMessage);
        java.lang.String result = state.formattedMessage.getFormattedMessage();
        blackhole.consume(result);
    }
}