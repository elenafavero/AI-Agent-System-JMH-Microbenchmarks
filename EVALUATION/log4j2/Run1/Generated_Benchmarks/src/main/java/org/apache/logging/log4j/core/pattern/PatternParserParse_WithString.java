package org.apache.logging.log4j.core.pattern;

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
public class PatternParserParse_WithString {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({
                "%d{ISO8601} [%t] %-5level %logger{36} - %msg%n",
                "%r [%thread] %highlight{%p} %c{1.}.%M:%L %marker %X{userId} %enc{%m}{JSON}%n%throwable"
        })
        public String pattern;

        public String converterKey;
        public org.apache.logging.log4j.core.pattern.PatternParser parser;

        @Setup(Level.Trial)
        public void setup() {
            converterKey = org.apache.logging.log4j.core.layout.PatternLayout.KEY;
            parser = new org.apache.logging.log4j.core.pattern.PatternParser(converterKey);
        }
    }

    @Benchmark
    public void parse(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        java.util.List<org.apache.logging.log4j.core.pattern.PatternFormatter> result = state.parser.parse(state.pattern);
        blackhole.consume(state.parser);
        blackhole.consume(state.pattern);
        blackhole.consume(result);
        for (org.apache.logging.log4j.core.pattern.PatternFormatter formatter : result) {
            blackhole.consume(formatter);
        }
    }
}