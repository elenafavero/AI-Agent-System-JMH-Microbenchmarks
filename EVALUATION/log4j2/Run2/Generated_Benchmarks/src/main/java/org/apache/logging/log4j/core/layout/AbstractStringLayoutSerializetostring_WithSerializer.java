package org.apache.logging.log4j.core.layout;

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
public class AbstractStringLayoutSerializetostring_WithSerializer {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"16", "128"})
        public int messageSize;

        @Param({"2", "8"})
        public int contextEntries;

        public TestLayout layout;
        public AbstractStringLayout.Serializer serializer;
        public String payload;
        public String[] contextKeys;
        public String[] contextValues;

        @Setup
        public void setup() {
            final char[] chars = new char[messageSize];
            java.util.Arrays.fill(chars, 'a');
            payload = new String(chars);

            contextKeys = new String[contextEntries];
            contextValues = new String[contextEntries];
            for (int i = 0; i < contextEntries; i++) {
                contextKeys[i] = "key" + i;
                contextValues[i] = payload + i;
            }

            layout = new TestLayout(java.nio.charset.StandardCharsets.UTF_8);
            serializer = new AbstractStringLayout.Serializer() {
                @Override
                public String toSerializable(final org.apache.logging.log4j.core.LogEvent event) {
                    final String loggerName = event.getLoggerName();
                    final org.apache.logging.log4j.Level level = event.getLevel();
                    final StringBuilder sb = new StringBuilder(
                            loggerName.length() + level.name().length() + payload.length() + (contextEntries * 16) + 32);
                    sb.append(loggerName);
                    sb.append('|');
                    sb.append(level.name());
                    sb.append('|');
                    sb.append(payload);
                    for (int i = 0; i < contextEntries; i++) {
                        sb.append('|');
                        sb.append(contextKeys[i]);
                        sb.append('=');
                        sb.append(contextValues[i]);
                    }
                    return sb.toString();
                }
            };
        }
    }

    @Benchmark
    public void serializeToString(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        final String result = state.layout.serializeToString(state.serializer);
        blackhole.consume(result);
        blackhole.consume(state.layout);
        blackhole.consume(state.serializer);
        blackhole.consume(state.payload);
        blackhole.consume(state.contextKeys);
        blackhole.consume(state.contextValues);
    }

    static final class TestLayout extends AbstractStringLayout {
        TestLayout(final java.nio.charset.Charset charset) {
            super(charset);
        }

        @Override
        public String toSerializable(final org.apache.logging.log4j.core.LogEvent event) {
            return event.getMessage() == null ? "" : event.getMessage().getFormattedMessage();
        }
    }
}