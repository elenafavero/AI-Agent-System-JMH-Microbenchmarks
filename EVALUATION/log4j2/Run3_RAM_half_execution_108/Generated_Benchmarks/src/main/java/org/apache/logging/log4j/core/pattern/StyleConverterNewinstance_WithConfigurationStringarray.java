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
@State(Scope.Benchmark)
public class StyleConverterNewinstance_WithConfigurationStringarray {

    @Param({"%m %p %c", "%d{HH:mm:ss} [%t] %-5level %logger - %msg%n"})
    public String pattern;

    @Param({"red,bold", "blue,underline"})
    public String styleAttributes;

    @Param({"disableAnsi=true", "noConsoleNoAnsi=true"})
    public String ansiOption;

    public org.apache.logging.log4j.core.config.Configuration configuration;
    public String[] options;
    public org.apache.logging.log4j.core.LogEvent event;
    public StringBuilder reusableBuffer;
    public String loggerName;
    public String loggerFqcn;
    public String threadName;
    public String messageText;

    @Setup(Level.Trial)
    public void setup() {
        this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
        this.options = new String[] {this.pattern, this.styleAttributes, this.ansiOption};
        this.loggerName = "benchmark.logger.StyleConverter";
        this.loggerFqcn = StyleConverterNewinstance_WithConfigurationStringarray.class.getName();
        this.threadName = java.lang.Thread.currentThread().getName();
        this.messageText = "style-converter-message-" + this.styleAttributes + "-" + this.ansiOption;

        this.event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                .setLoggerName(this.loggerName)
                .setLoggerFqcn(this.loggerFqcn)
                .setLevel(org.apache.logging.log4j.Level.INFO)
                .setMessage(new org.apache.logging.log4j.message.SimpleMessage(this.messageText))
                .setThreadName(this.threadName)
                .setTimeMillis(java.lang.System.currentTimeMillis())
                .build();

        this.reusableBuffer = new StringBuilder(256);
    }

    @Benchmark
    public void benchmark(org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.pattern.StyleConverter result =
                org.apache.logging.log4j.core.pattern.StyleConverter.newInstance(this.configuration, this.options);
        blackhole.consume(result);

        this.reusableBuffer.setLength(0);
        result.format(this.event, this.reusableBuffer);

        blackhole.consume(this.event);
        blackhole.consume(this.reusableBuffer);
        blackhole.consume(this.reusableBuffer.toString());
    }
}