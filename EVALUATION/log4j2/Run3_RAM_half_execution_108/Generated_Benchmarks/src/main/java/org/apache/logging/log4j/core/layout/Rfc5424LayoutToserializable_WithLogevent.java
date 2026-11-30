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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class Rfc5424LayoutToserializable_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"8", "32"})
        public int entryCount;

        public org.apache.logging.log4j.core.layout.Rfc5424Layout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public long timeMillis;
        public int threadPriority;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger.rfc5424";
            this.threadName = "benchmark-thread";
            this.timeMillis = System.currentTimeMillis();
            this.threadPriority = Thread.NORM_PRIORITY;

            org.apache.logging.log4j.message.StructuredDataMessage message =
                    new org.apache.logging.log4j.message.StructuredDataMessage(
                            "Audit@18060",
                            buildText(entryCount),
                            "audit");

            for (int i = 0; i < entryCount; i++) {
                message.put("key" + i, "value" + i + '-' + buildText((i % 7) + 8));
            }

            this.layout = org.apache.logging.log4j.core.layout.Rfc5424Layout.newBuilder().build();

            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(Rfc5424LayoutToserializable_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(message)
                    .setThreadName(this.threadName)
                    .setThreadPriority(this.threadPriority)
                    .setTimeMillis(this.timeMillis)
                    .build();
        }

        private static String buildText(int size) {
            StringBuilder builder = new StringBuilder(size * 12);
            for (int i = 0; i < size; i++) {
                builder.append("segment").append(i).append('_');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void toSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(state.loggerName);
        blackhole.consume(state.threadName);
        blackhole.consume(state.timeMillis);
        blackhole.consume(state.threadPriority);
        String result = state.layout.toSerializable(state.event);
        blackhole.consume(result);
    }
}