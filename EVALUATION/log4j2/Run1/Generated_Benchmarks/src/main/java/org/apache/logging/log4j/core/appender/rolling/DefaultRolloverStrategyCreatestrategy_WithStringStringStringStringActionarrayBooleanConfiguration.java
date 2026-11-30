package org.apache.logging.log4j.core.appender.rolling;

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
public class DefaultRolloverStrategyCreatestrategy_WithStringStringStringStringActionarrayBooleanConfiguration {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"7"})
        public String max;

        @Param({"1"})
        public String min;

        @Param({"max", "min", "nomax"})
        public String fileIndex;

        @Param({"1", "5", "9"})
        public String compressionLevelStr;

        @Param({"true", "false"})
        public boolean stopCustomActionsOnError;

        @Param({"1"})
        public int actionCount;

        public org.apache.logging.log4j.core.appender.rolling.action.Action[] customActions;
        public org.apache.logging.log4j.core.config.Configuration config;

        @Setup(Level.Trial)
        public void setup() {
            this.config = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            this.customActions = new org.apache.logging.log4j.core.appender.rolling.action.Action[actionCount];
            for (int i = 0; i < actionCount; i++) {
                this.customActions[i] = new org.apache.logging.log4j.core.appender.rolling.action.Action() {
                    @Override
                    public boolean execute() {
                        return true;
                    }

                    @Override
                    public void run() {
                        execute();
                    }

                    @Override
                    public void close() {
                    }

                    @Override
                    public boolean isComplete() {
                        return true;
                    }
                };
            }
        }
    }

    @Benchmark
    public void benchmarkCreateStrategy(
            BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy result =
                org.apache.logging.log4j.core.appender.rolling.DefaultRolloverStrategy.createStrategy(
                        state.max,
                        state.min,
                        state.fileIndex,
                        state.compressionLevelStr,
                        state.customActions,
                        state.stopCustomActionsOnError,
                        state.config);
        blackhole.consume(state.customActions);
        blackhole.consume(state.config);
        blackhole.consume(result);
    }
}