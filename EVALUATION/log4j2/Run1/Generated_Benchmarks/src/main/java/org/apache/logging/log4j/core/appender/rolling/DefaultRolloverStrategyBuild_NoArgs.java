package org.apache.logging.log4j.core.appender.rolling;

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
public class DefaultRolloverStrategyBuild_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"max", "nomax"})
        public String fileIndex;

        @Param({"1", "7"})
        public String min;

        @Param({"10", "100"})
        public String max;

        @Param({"-1", "6"})
        public String compressionLevelStr;

        @Param({"true", "false"})
        public boolean stopCustomActionsOnError;

        public DefaultRolloverStrategy.Builder builder;
        public org.apache.logging.log4j.core.appender.rolling.action.Action[] customActions;
        public String tempCompressedFilePattern;

        @Setup
        public void setup() {
            customActions = new org.apache.logging.log4j.core.appender.rolling.action.Action[1];
            tempCompressedFilePattern = "logs/archive-" + max + "-" + compressionLevelStr + ".tmp.gz";
            builder = DefaultRolloverStrategy.newBuilder()
                    .withFileIndex(fileIndex)
                    .withMin(min)
                    .withMax(max)
                    .withCompressionLevelStr(compressionLevelStr)
                    .withCustomActions(customActions)
                    .withStopCustomActionsOnError(stopCustomActionsOnError)
                    .withTempCompressedFilePattern(tempCompressedFilePattern)
                    .withConfig(null);
        }
    }

    @Benchmark
    public void build(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.builder);
        blackhole.consume(state.fileIndex);
        blackhole.consume(state.min);
        blackhole.consume(state.max);
        blackhole.consume(state.compressionLevelStr);
        blackhole.consume(state.customActions);
        blackhole.consume(state.stopCustomActionsOnError);
        blackhole.consume(state.tempCompressedFilePattern);

        DefaultRolloverStrategy result = state.builder.build();

        blackhole.consume(result);
        blackhole.consume(result.getMinIndex());
        blackhole.consume(result.getMaxIndex());
        blackhole.consume(result.getCompressionLevel());
        blackhole.consume(result.isUseMax());
        blackhole.consume(result.isStopCustomActionsOnError());
        blackhole.consume(result.getCustomActions());
        blackhole.consume(result.getTempCompressedFilePattern());
    }
}