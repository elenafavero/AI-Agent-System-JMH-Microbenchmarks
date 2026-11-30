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

    @State(Scope.Benchmark)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int itemCount;

        public org.apache.logging.log4j.core.layout.Rfc5424Layout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public long timeMillis;

        @Setup(Level.Trial)
        public void setup() {
            this.loggerName = "benchmark.logger.rfc5424";
            this.threadName = "benchmark-thread";
            this.timeMillis = System.currentTimeMillis();

            org.apache.logging.log4j.message.StructuredDataMessage message =
                    new org.apache.logging.log4j.message.StructuredDataMessage(
                            "Audit@18060",
                            buildMessageBody(itemCount),
                            "audit");

            for (int i = 0; i < itemCount; i++) {
                message.put("key" + i, "value-" + i + "-segment-" + itemCount);
            }

            org.apache.logging.log4j.ThreadContext.clearMap();
            for (int i = 0; i < itemCount; i++) {
                org.apache.logging.log4j.ThreadContext.put("mdcKey" + i, "mdcValue" + i);
            }

            this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(this.loggerName)
                    .setLoggerFqcn(org.apache.logging.log4j.core.layout.Rfc5424LayoutToserializable_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setThreadName(this.threadName)
                    .setTimeMillis(this.timeMillis)
                    .setMessage(message)
                    .build();

            this.layout = org.apache.logging.log4j.core.layout.Rfc5424Layout.newBuilder()
                    .setAppName("benchmark-app")
                    .setEnterpriseNumber(18060)
                    .setFacility(org.apache.logging.log4j.core.net.Facility.LOCAL0)
                    .setId("benchmark-id")
                    .setIncludeMDC(true)
                    .setMdcId("mdc")
                    .setCharset(java.nio.charset.StandardCharsets.UTF_8)
                    .build();
        }

        private String buildMessageBody(int size) {
            StringBuilder builder = new StringBuilder(size * 16);
            for (int i = 0; i < size; i++) {
                builder.append("payload").append(i).append('-').append(size).append(' ');
            }
            return builder.toString();
        }
    }

    @Benchmark
    public void toSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        String result = state.layout.toSerializable(state.event);
        blackhole.consume(result);
    }
}