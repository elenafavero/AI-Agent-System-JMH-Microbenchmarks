package org.apache.logging.log4j.io;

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
public class LoggerReaderRead_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"128", "1024"})
        public int contentSize;

        public String content;
        public java.io.Reader reader;
        public int checksum;
        public int charsRead;

        @Setup(Level.Trial)
        public void setupContent() {
            StringBuilder builder = new StringBuilder(contentSize);
            while (builder.length() < contentSize) {
                builder.append("line-").append(builder.length()).append('-').append("payload").append('\n');
            }
            content = builder.substring(0, contentSize);
        }

        @Setup(Level.Invocation)
        public void setupReader() {
            reader = new java.io.StringReader(content);
            checksum = 0;
            charsRead = 0;
        }
    }

    @Benchmark
    public void read(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) throws java.io.IOException {
        int value;
        while ((value = state.reader.read()) != -1) {
            state.checksum += value;
            state.charsRead++;
            blackhole.consume(value);
        }
        blackhole.consume(state.charsRead);
        blackhole.consume(state.checksum);
        blackhole.consume(state.reader);
    }
}