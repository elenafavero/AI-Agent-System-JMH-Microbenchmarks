package org.apache.logging.log4j.core.config;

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
public class AbstractConfigurationAddappender_WithAppender {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100", "1000"})
        public int appenderCount;

        public org.apache.logging.log4j.core.Appender[] existingAppenders;
        public org.apache.logging.log4j.core.Appender appenderToAdd;
        public org.apache.logging.log4j.core.config.NullConfiguration configuration;
        public int expectedSize;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            existingAppenders = new org.apache.logging.log4j.core.Appender[appenderCount];
            for (int i = 0; i < appenderCount; i++) {
                org.apache.logging.log4j.core.Appender existingAppender =
                        new MinimalAppender("benchmark-existing-appender-" + i);
                existingAppender.start();
                existingAppenders[i] = existingAppender;
            }
            appenderToAdd = new MinimalAppender("benchmark-new-appender-" + appenderCount);
            appenderToAdd.start();
            expectedSize = appenderCount + 1;
        }

        @Setup(org.openjdk.jmh.annotations.Level.Invocation)
        public void setupInvocation() {
            configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            for (int i = 0; i < existingAppenders.length; i++) {
                configuration.addAppender(existingAppenders[i]);
            }
        }
    }

    public static final class MinimalAppender extends org.apache.logging.log4j.core.appender.AbstractAppender {

        protected MinimalAppender(final java.lang.String name) {
            super(name, null, null, false, org.apache.logging.log4j.core.config.Property.EMPTY_ARRAY);
        }

        @Override
        public void append(final org.apache.logging.log4j.core.LogEvent event) {
        }
    }

    @Benchmark
    public void addAppender(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.config.NullConfiguration configuration = state.configuration;
        org.apache.logging.log4j.core.Appender appenderToAdd = state.appenderToAdd;

        blackhole.consume(configuration);
        blackhole.consume(appenderToAdd);

        configuration.addAppender(appenderToAdd);

        java.util.Map<java.lang.String, org.apache.logging.log4j.core.Appender> appenders = configuration.getAppenders();
        org.apache.logging.log4j.core.Appender added = appenders.get(appenderToAdd.getName());
        int size = appenders.size();
        boolean present = added == appenderToAdd;
        boolean sizeMatches = size == state.expectedSize;

        blackhole.consume(appenders);
        blackhole.consume(added);
        blackhole.consume(size);
        blackhole.consume(present);
        blackhole.consume(sizeMatches);
    }
}