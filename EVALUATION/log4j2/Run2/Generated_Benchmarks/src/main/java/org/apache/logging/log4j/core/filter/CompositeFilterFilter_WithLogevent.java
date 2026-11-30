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
        public String loggerName;
        public String messageText;
        public org.apache.logging.log4j.Level level;

        @Setup(Level.Trial)
        public void setup() {
            loggerName = "benchmark.logger";
            messageText = "CompositeFilter benchmark message";
            level = org.apache.logging.log4j.Level.INFO;

            org.apache.logging.log4j.core.Filter[] filters = new org.apache.logging.log4j.core.Filter[filterCount];
            for (int i = 0; i < filterCount; i++) {
                filters[i] = new NeutralFilter();
            }
            compositeFilter = org.apache.logging.log4j.core.filter.CompositeFilter.createFilters(filters);
            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setLoggerName(loggerName)
                    .setLoggerFqcn(CompositeFilterFilter_WithLogevent.class.getName())
                    .setLevel(level)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.event);
        blackhole.consume(state.compositeFilter);
        org.apache.logging.log4j.core.Filter.Result result = state.compositeFilter.filter(state.event);
        blackhole.consume(result);
    }

    public static class NeutralFilter extends org.apache.logging.log4j.core.filter.AbstractFilter {
        @Override
        public org.apache.logging.log4j.core.Filter.Result filter(final org.apache.logging.log4j.core.LogEvent event) {
            return org.apache.logging.log4j.core.Filter.Result.NEUTRAL;
        }
    }
}