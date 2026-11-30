package org.apache.logging.log4j.core.appender;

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
public class AsyncAppenderStart_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "4"})
        public int appenderCount;

        @Param({"16", "128"})
        public int bufferSize;

        @Param({"true", "false"})
        public boolean blocking;

        @Param({"true", "false"})
        public boolean includeLocation;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.config.AppenderRef[] appenderRefs;
        public org.apache.logging.log4j.core.Appender[] targetAppenders;
        public String appenderName;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            this.appenderName = "asyncAppender";
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.targetAppenders = new org.apache.logging.log4j.core.Appender[appenderCount];
            this.appenderRefs = new org.apache.logging.log4j.core.config.AppenderRef[appenderCount];
            for (int i = 0; i < appenderCount; i++) {
                final String targetAppenderName = "targetAppender" + i;
                final org.apache.logging.log4j.core.appender.NullAppender targetAppender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender(targetAppenderName);
                targetAppender.start();
                this.configuration.addAppender(targetAppender);
                this.targetAppenders[i] = targetAppender;
                this.appenderRefs[i] = org.apache.logging.log4j.core.config.AppenderRef.createAppenderRef(
                        targetAppenderName,
                        org.apache.logging.log4j.Level.INFO,
                        null);
            }
        }
    }

    @Benchmark
    public void start(
            final BenchmarkState state,
            final org.openjdk.jmh.infra.Blackhole blackhole) {
        final org.apache.logging.log4j.core.appender.AsyncAppender asyncAppender =
                org.apache.logging.log4j.core.appender.AsyncAppender.newBuilder()
                        .setName(state.appenderName)
                        .setAppenderRefs(state.appenderRefs)
                        .setConfiguration(state.configuration)
                        .setBufferSize(state.bufferSize)
                        .setBlocking(state.blocking)
                        .setIncludeLocation(state.includeLocation)
                        .setIgnoreExceptions(true)
                        .build();

        blackhole.consume(state.configuration);
        blackhole.consume(state.appenderRefs);
        blackhole.consume(state.targetAppenders);
        blackhole.consume(asyncAppender);

        asyncAppender.start();

        blackhole.consume(asyncAppender.isStarted());
        blackhole.consume(asyncAppender.getState());
        blackhole.consume(asyncAppender.getName());

        asyncAppender.stop();
        blackhole.consume(asyncAppender.isStopped());
        blackhole.consume(asyncAppender.getState());
    }
}