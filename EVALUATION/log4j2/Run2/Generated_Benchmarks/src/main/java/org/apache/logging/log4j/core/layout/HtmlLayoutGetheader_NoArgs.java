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
@Fork(3)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Threads(1)
public class HtmlLayoutGetheader_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"true", "false"})
        public boolean locationInfo;

        @Param({"UTF-8", "UTF-16"})
        public String charsetName;

        @Param({"Log4j Log Messages", "Application Benchmark Session"})
        public String title;

        @Param({"arial,sans-serif", "Courier New"})
        public String font;

        @Param({"SMALL", "LARGE"})
        public String headerSizeName;

        public org.apache.logging.log4j.core.layout.HtmlLayout layout;
        public org.apache.logging.log4j.core.layout.HtmlLayout.FontSize headerSize;

        @Setup
        public void setUp() {
            this.headerSize = org.apache.logging.log4j.core.layout.HtmlLayout.FontSize.valueOf(headerSizeName);
            this.layout = org.apache.logging.log4j.core.layout.HtmlLayout.newBuilder()
                    .withLocationInfo(locationInfo)
                    .withCharset(java.nio.charset.Charset.forName(charsetName))
                    .withTitle(title)
                    .withFontName(font)
                    .withFontSize(headerSize)
                    .build();
        }
    }

    @Benchmark
    public void getHeader(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        byte[] header = state.layout.getHeader();
        blackhole.consume(header);
        blackhole.consume(header.length);
    }
}