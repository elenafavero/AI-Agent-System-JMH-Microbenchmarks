package org.apache.logging.log4j.core.pattern;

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
public class PatternParserParse_WithStringListListBooleanBooleanBoolean {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({
                "%m%n",
                "%d [%t] %-5level %logger{36} - %msg%n%throwable",
                "%style{%d{ISO8601} [%t] %-5p %c{1.}:%L - %m%n}{cyan}"
        })
        public String pattern;

        @Param({"true", "false"})
        public boolean disableAnsi;

        @Param({"true", "false"})
        public boolean noConsoleNoAnsi;

        @Param({"true", "false"})
        public boolean convertBackslashes;

        public String converterKey;
        public org.apache.logging.log4j.core.pattern.PatternParser parser;
        public java.util.List<org.apache.logging.log4j.core.pattern.PatternConverter> patternConverters;
        public java.util.List<org.apache.logging.log4j.core.pattern.FormattingInfo> formattingInfos;

        @Setup
        public void setup() {
            this.converterKey = "Converter";
            this.parser = new org.apache.logging.log4j.core.pattern.PatternParser(this.converterKey);
            this.patternConverters = new java.util.ArrayList<org.apache.logging.log4j.core.pattern.PatternConverter>();
            this.formattingInfos = new java.util.ArrayList<org.apache.logging.log4j.core.pattern.FormattingInfo>();
        }
    }

    @Benchmark
    public void parse(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.patternConverters.clear();
        state.formattingInfos.clear();
        blackhole.consume(state.pattern);
        blackhole.consume(state.disableAnsi);
        blackhole.consume(state.noConsoleNoAnsi);
        blackhole.consume(state.convertBackslashes);
        blackhole.consume(state.patternConverters);
        blackhole.consume(state.formattingInfos);
        state.parser.parse(
                state.pattern,
                state.patternConverters,
                state.formattingInfos,
                state.disableAnsi,
                state.noConsoleNoAnsi,
                state.convertBackslashes);
        blackhole.consume(state.parser);
        blackhole.consume(state.patternConverters.size());
        blackhole.consume(state.formattingInfos.size());
        for (org.apache.logging.log4j.core.pattern.PatternConverter patternConverter : state.patternConverters) {
            blackhole.consume(patternConverter);
        }
        for (org.apache.logging.log4j.core.pattern.FormattingInfo formattingInfo : state.formattingInfos) {
            blackhole.consume(formattingInfo);
        }
    }
}