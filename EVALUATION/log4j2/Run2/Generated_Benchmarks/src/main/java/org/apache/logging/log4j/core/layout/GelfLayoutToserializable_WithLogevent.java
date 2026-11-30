package org.apache.logging.log4j.core.layout;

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

@State(Scope.Thread)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class GelfLayoutToserializable_WithLogevent {

    @Param({"16", "128"})
    public int messageRepeatCount;

    @Param({"2", "6"})
    public int contextEntryCount;

    private org.apache.logging.log4j.core.layout.GelfLayout layout;
    private org.apache.logging.log4j.core.LogEvent event;
    private String messageText;

    @Setup(Level.Trial)
    public void setup() {
        this.messageText = createMessage(messageRepeatCount);

        final org.apache.logging.log4j.core.util.KeyValuePair[] additionalFields =
                new org.apache.logging.log4j.core.util.KeyValuePair[contextEntryCount];
        for (int i = 0; i < contextEntryCount; i++) {
            additionalFields[i] = new org.apache.logging.log4j.core.util.KeyValuePair(
                    "field" + i,
                    "value" + i + "-" + messageRepeatCount);
        }

        this.layout = org.apache.logging.log4j.core.layout.GelfLayout.newBuilder()
                .setConfiguration(new org.apache.logging.log4j.core.config.DefaultConfiguration())
                .setHost("benchmark-host-" + contextEntryCount)
                .setCompressionType(org.apache.logging.log4j.core.layout.GelfLayout.CompressionType.OFF)
                .setIncludeStacktrace(true)
                .setIncludeThreadContext(true)
                .setIncludeNullDelimiter(false)
                .setIncludeNewLineDelimiter(false)
                .setAdditionalFields(additionalFields)
                .build();

        final org.apache.logging.log4j.util.SortedArrayStringMap contextData =
                new org.apache.logging.log4j.util.SortedArrayStringMap();
        for (int i = 0; i < contextEntryCount; i++) {
            contextData.putValue("ctx" + i, "data" + i + "-" + messageRepeatCount);
        }

        this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                .setLoggerName("benchmark.logger." + contextEntryCount)
                .setLoggerFqcn("benchmark.Fqcn." + messageRepeatCount)
                .setLevel(org.apache.logging.log4j.Level.INFO)
                .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                .setContextData(contextData)
                .setThreadName(java.lang.Thread.currentThread().getName())
                .setTimeMillis(System.currentTimeMillis())
                .build();
    }

    @Benchmark
    public void toSerializable(org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(layout);
        blackhole.consume(event);
        final String result = layout.toSerializable(event);
        blackhole.consume(result);
    }

    private String createMessage(int repeatCount) {
        final String base = "Structured GELF benchmark message segment";
        final StringBuilder builder = new StringBuilder(base.length() * repeatCount + repeatCount);
        for (int i = 0; i < repeatCount; i++) {
            builder.append(base).append('-').append(i).append(' ');
        }
        return builder.toString();
    }
}