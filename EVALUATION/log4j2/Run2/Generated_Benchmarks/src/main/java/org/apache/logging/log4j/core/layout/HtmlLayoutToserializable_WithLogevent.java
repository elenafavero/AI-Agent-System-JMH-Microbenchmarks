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
public class HtmlLayoutToserializable_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "64"})
        public int messageRepeatCount;

        @Param({"2", "6"})
        public int contextEntryCount;

        @Param({"true", "false"})
        public boolean locationInfo;

        public org.apache.logging.log4j.core.layout.HtmlLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public String loggerName;
        public String threadName;
        public String messageText;
        public java.lang.Throwable throwable;
        public java.lang.StackTraceElement source;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger.html." + contextEntryCount;
            threadName = java.lang.Thread.currentThread().getName() + "-html-" + messageRepeatCount;
            messageText = buildMessage(messageRepeatCount);
            throwable = new java.lang.IllegalStateException("benchmark-throwable-" + messageRepeatCount);
            source = new java.lang.StackTraceElement(
                    "org.example.HtmlBenchmark" + contextEntryCount,
                    "renderEvent" + messageRepeatCount,
                    "HtmlBenchmark.java",
                    100 + contextEntryCount);

            layout = org.apache.logging.log4j.core.layout.HtmlLayout.newBuilder()
                    .withLocationInfo(locationInfo)
                    .build();

            org.apache.logging.log4j.util.SortedArrayStringMap contextData =
                    new org.apache.logging.log4j.util.SortedArrayStringMap();
            for (int i = 0; i < contextEntryCount; i++) {
                contextData.putValue("key" + i, "value<" + i + ">&" + messageRepeatCount);
            }

            java.util.List<String> stackValues = new java.util.ArrayList<String>(contextEntryCount);
            for (int i = 0; i < contextEntryCount; i++) {
                stackValues.add("ndc-" + i + "-value-" + messageRepeatCount);
            }
            org.apache.logging.log4j.ThreadContext.ContextStack contextStack =
                    new org.apache.logging.log4j.spi.MutableThreadContextStack(stackValues);

            event = new org.apache.logging.log4j.core.impl.Log4jLogEvent.Builder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(org.apache.logging.log4j.core.layout.HtmlLayout.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.ERROR)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setThreadName(threadName)
                    .setTimeMillis(java.lang.System.currentTimeMillis())
                    .setThrown(throwable)
                    .setContextData(contextData)
                    .setContextStack(contextStack)
                    .setSource(locationInfo ? source : null)
                    .build();
        }

        private String buildMessage(int repeats) {
            java.lang.StringBuilder builder = new java.lang.StringBuilder(repeats * 48);
            String chunk = "message <tag> & content with line\nsegment ";
            for (int i = 0; i < repeats; i++) {
                builder.append(chunk);
                builder.append(i);
                builder.append(' ');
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