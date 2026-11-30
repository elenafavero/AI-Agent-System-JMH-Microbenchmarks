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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class AsyncAppenderStart_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"1", "4"})
        public int appenderCount;

        @Param({"128", "1024"})
        public int bufferSize;

        @Param({"true", "false"})
        public boolean blocking;

        @Param({"true", "false"})
        public boolean includeLocation;

        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.config.AppenderRef[] appenderRefs;
        public java.lang.String asyncAppenderNameBase;
        public int sequence;
        public org.apache.logging.log4j.core.appender.AsyncAppender asyncAppender;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            this.asyncAppenderNameBase = "asyncAppender";
            this.sequence = 0;
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.appenderRefs = new org.apache.logging.log4j.core.config.AppenderRef[this.appenderCount];
            for (int i = 0; i < this.appenderCount; i++) {
                java.lang.String targetAppenderName = "targetAppender" + i;
                org.apache.logging.log4j.core.appender.NullAppender targetAppender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender(targetAppenderName);
                targetAppender.start();
                this.configuration.addAppender(targetAppender);
                this.appenderRefs[i] = org.apache.logging.log4j.core.config.AppenderRef.createAppenderRef(
                        targetAppenderName,
                        org.apache.logging.log4j.Level.INFO,
                        null);
            }
        }

        @Setup(org.openjdk.jmh.annotations.Level.Invocation)
        public void setupInvocation() {
            int currentSequence = this.sequence++;
            org.apache.logging.log4j.core.appender.AsyncAppender.Builder builder =
                    org.apache.logging.log4j.core.appender.AsyncAppender.newBuilder();
            this.asyncAppender = builder
                    .setName(this.asyncAppenderNameBase + currentSequence)
                    .setConfiguration(this.configuration)
                    .setAppenderRefs(this.appenderRefs)
                    .setBufferSize(this.bufferSize)
                    .setBlocking(this.blocking)
                    .setIncludeLocation(this.includeLocation)
                    .build();
        }
    }

    @Benchmark
    public void start(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        state.asyncAppender.start();
        blackhole.consume(state.asyncAppender);
        blackhole.consume(state.asyncAppender.getName());
        blackhole.consume(state.asyncAppender.getState());
        blackhole.consume(state.asyncAppender.isStarted());
        state.asyncAppender.stop();
        blackhole.consume(state.asyncAppender.getState());
        blackhole.consume(state.asyncAppender.isStopped());
    }
}