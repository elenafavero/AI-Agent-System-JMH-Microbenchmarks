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
public class StringMatchFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int messageSize;

        @Param({"match", "nomatch"})
        public String scenario;

        public org.apache.logging.log4j.core.filter.StringMatchFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String matchText;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            matchText = createMatchText(messageSize);
            messageText = "match".equals(scenario) ? createMatchingMessage(matchText, messageSize) : createNonMatchingMessage(messageSize);
            filter = org.apache.logging.log4j.core.filter.StringMatchFilter.newBuilder()
                    .setText(matchText)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName("benchmarkLogger")
                    .setLoggerFqcn(StringMatchFilterFilter_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }

        private static String createMatchText(int size) {
            StringBuilder builder = new StringBuilder(size + 8);
            while (builder.length() < size) {
                builder.append("needle");
            }
            return builder.substring(0, size);
        }

        private static String createMatchingMessage(String match, int size) {
            StringBuilder builder = new StringBuilder(size * 2 + match.length() + 8);
            builder.append("prefix-");
            while (builder.length() < size) {
                builder.append("abc");
            }
            builder.append(match);
            builder.append("-suffix");
            return builder.toString();
        }

        private static String createNonMatchingMessage(int size) {
            StringBuilder builder = new StringBuilder(size + 16);
            builder.append("prefix-");
            while (builder.length() < size + 8) {
                builder.append("xyz");
            }
            builder.append("-suffix");
            return builder.toString();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.matchText);
        blackhole.consume(state.messageText);
        blackhole.consume(state.event);
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(state.event);
        blackhole.consume(result);
    }
}