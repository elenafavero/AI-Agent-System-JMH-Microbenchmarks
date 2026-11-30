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
public class CompositeFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int filterCount;

        public org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter;
        public org.apache.logging.log4j.core.LogEvent event;
        public org.apache.logging.log4j.core.Filter.Result neutralResult;
        public String loggerName;
        public String messageText;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmarkLogger";
            messageText = "benchmark message payload";
            neutralResult = org.apache.logging.log4j.core.Filter.Result.NEUTRAL;

            org.apache.logging.log4j.core.Filter[] filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new NeutralFilter(neutralResult);
            }
            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filters);

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(CompositeFilterFilter_WithLogevent.class.getName())
                    .setLevel(org.apache.logging.log4j.Level.INFO)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .setTimeMillis(System.currentTimeMillis())
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.LogEvent event = state.event;
        org.apache.logging.log4j.core.filter.CompositeFilter compositeFilter = state.compositeFilter;
        blackhole.consume(event);
        blackhole.consume(compositeFilter);
        org.apache.logging.log4j.core.Filter.Result result = compositeFilter.filter(event);
        blackhole.consume(result);
    }

    private static final class NeutralFilter extends org.apache.logging.log4j.core.filter.AbstractFilter {
        private final org.apache.logging.log4j.core.Filter.Result result;

        private NeutralFilter(org.apache.logging.log4j.core.Filter.Result result) {
            this.result = result;
        }

        @Override
        public org.apache.logging.log4j.core.Filter.Result filter(org.apache.logging.log4j.core.LogEvent event) {
            return result;
        }
    }
}