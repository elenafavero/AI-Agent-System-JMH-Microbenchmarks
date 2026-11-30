package org.apache.logging.log4j.core.filter;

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
public class StringMatchFilterFilter_WithLoggerLevelMarkerStringObjectarray {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int messageSize;

        @Param({"2", "8"})
        public int paramCount;

        @Param({"match", "nomatch"})
        public String scenario;

        public org.apache.logging.log4j.core.filter.StringMatchFilter filter;
        public org.apache.logging.log4j.core.Logger logger;
        public org.apache.logging.log4j.Level level;
        public org.apache.logging.log4j.Marker marker;
        public String text;
        public String messagePattern;
        public Object[] params;

        @Setup
        public void setup() {
            this.text = createText(messageSize);
            this.messagePattern = createMessagePattern(text, scenario, paramCount);
            this.params = createParams(paramCount, text, scenario);
            this.filter = org.apache.logging.log4j.core.filter.StringMatchFilter.newBuilder()
                    .setText(text)
                    .setOnMatch(org.apache.logging.log4j.core.Filter.Result.ACCEPT)
                    .setOnMismatch(org.apache.logging.log4j.core.Filter.Result.DENY)
                    .build();
            this.logger = org.apache.logging.log4j.core.LoggerContext.getContext(false).getLogger("benchmarkLogger");
            this.level = org.apache.logging.log4j.Level.INFO;
            this.marker = org.apache.logging.log4j.MarkerManager.getMarker("BENCHMARK");
        }

        private String createText(int size) {
            StringBuilder builder = new StringBuilder(size + 8);
            while (builder.length() < size) {
                builder.append("needle");
            }
            return builder.substring(0, size);
        }

        private String createMessagePattern(String matchText, String mode, int count) {
            StringBuilder builder = new StringBuilder(matchText.length() + count * 8 + 32);
            builder.append("prefix-{}-");
            if ("match".equals(mode)) {
                builder.append(matchText);
            } else {
                builder.append("absent-token");
            }
            for (int i = 1; i < count; i++) {
                builder.append("-{}");
            }
            builder.append("-suffix");
            return builder.toString();
        }

        private Object[] createParams(int count, String matchText, String mode) {
            Object[] values = new Object[count];
            for (int i = 0; i < count; i++) {
                if (i == 0) {
                    values[i] = "match".equals(mode) ? Integer.valueOf(matchText.length()) : Integer.valueOf(matchText.length() + 1);
                } else {
                    values[i] = "value" + i + '-' + mode;
                }
            }
            return values;
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.logger);
        blackhole.consume(state.level);
        blackhole.consume(state.marker);
        blackhole.consume(state.messagePattern);
        blackhole.consume(state.params);
        org.apache.logging.log4j.core.Filter.Result result =
                state.filter.filter(state.logger, state.level, state.marker, state.messagePattern, state.params);
        blackhole.consume(result);
    }
}