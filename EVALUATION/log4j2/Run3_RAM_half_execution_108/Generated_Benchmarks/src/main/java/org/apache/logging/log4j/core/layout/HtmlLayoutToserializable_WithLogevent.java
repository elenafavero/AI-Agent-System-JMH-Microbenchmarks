package org.apache.logging.log4j.core.layout;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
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

        @Param({"64", "512"})
        public int messageSize;

        @Param({"true", "false"})
        public boolean includeThrowable;

        @Param({"true", "false"})
        public boolean includeLocation;

        public org.apache.logging.log4j.core.layout.HtmlLayout layout;
        public org.apache.logging.log4j.core.LogEvent event;
        public java.lang.String loggerName;
        public java.lang.String threadName;
        public java.lang.String messageText;
        public long timeMillis;
        public java.lang.Throwable throwable;
        public org.apache.logging.log4j.util.SortedArrayStringMap contextData;
        public org.apache.logging.log4j.ThreadContext.ContextStack contextStack;
        public java.lang.StackTraceElement source;

        @Setup
        public void setup() {
            loggerName = "benchmark.logger.html";
            threadName = java.lang.Thread.currentThread().getName() + "-html-layout";
            timeMillis = java.lang.System.currentTimeMillis();
            messageText = buildMessage(messageSize);
            throwable = includeThrowable ? createThrowable(messageSize) : null;

            contextData = new org.apache.logging.log4j.util.SortedArrayStringMap();
            contextData.putValue("userId", "user-" + messageSize);
            contextData.putValue("requestId", "request-" + (messageSize * 17));
            contextData.putValue("region", "region-" + (messageSize % 7));

            org.apache.logging.log4j.CloseableThreadContext.Instance ignored =
                    org.apache.logging.log4j.CloseableThreadContext.push("transaction-" + messageSize)
                            .push("operation-" + (messageSize / 2));
            try {
                contextStack = org.apache.logging.log4j.ThreadContext.cloneStack();
            } finally {
                ignored.close();
            }

            source = new java.lang.StackTraceElement(
                    HtmlLayoutToserializable_WithLogevent.class.getName(),
                    "benchmarkMethod",
                    "HtmlLayoutToserializable_WithLogevent.java",
                    100 + messageSize);

            layout = org.apache.logging.log4j.core.layout.HtmlLayout.newBuilder()
                    .withLocationInfo(includeLocation)
                    .build();

            org.apache.logging.log4j.message.Message message =
                    new org.apache.logging.log4j.message.SimpleMessage(messageText);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(HtmlLayoutToserializable_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.ERROR)
                    .setMessage(message)
                    .setThreadName(threadName)
                    .setTimeMillis(timeMillis)
                    .setThrown(throwable)
                    .setContextData(contextData)
                    .setContextStack(contextStack)
                    .setIncludeLocation(includeLocation)
                    .setSource(includeLocation ? source : null)
                    .build();
        }

        private java.lang.String buildMessage(int size) {
            java.lang.String seed = "Message <html> & payload line1\nline2 with details ";
            java.lang.StringBuilder sb = new java.lang.StringBuilder(size + seed.length());
            while (sb.length() < size) {
                sb.append(seed).append(size).append(' ');
            }
            return sb.toString();
        }

        private java.lang.Throwable createThrowable(int size) {
            java.lang.IllegalStateException exception =
                    new java.lang.IllegalStateException("failure-" + size + " <tag> & data");
            exception.setStackTrace(new java.lang.StackTraceElement[] {
                    new java.lang.StackTraceElement(
                            "benchmark.ExceptionSource",
                            "run",
                            "ExceptionSource.java",
                            10 + size),
                    new java.lang.StackTraceElement(
                            "benchmark.ExceptionSource",
                            "invoke",
                            "ExceptionSource.java",
                            20 + size)
            });
            return exception;
        }
    }

    @Benchmark
    public void toSerializable(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.lang.String result = state.layout.toSerializable(state.event);
        blackhole.consume(state.layout);
        blackhole.consume(state.event);
        blackhole.consume(result);
    }
}