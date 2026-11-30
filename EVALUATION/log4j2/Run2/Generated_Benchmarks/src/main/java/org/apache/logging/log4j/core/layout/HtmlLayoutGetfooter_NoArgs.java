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

@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class HtmlLayoutGetfooter_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"UTF-8", "UTF-16"})
        public String charsetName;

        @Param({"Log4j Log Messages", "Application Benchmark Footer Title"})
        public String title;

        @Param({"arial,sans-serif", "Monaco,monospace"})
        public String fontName;

        public org.apache.logging.log4j.core.layout.HtmlLayout layout;

        @Setup(Level.Trial)
        public void setup() {
            layout = org.apache.logging.log4j.core.layout.HtmlLayout.newBuilder()
                    .withCharset(java.nio.charset.Charset.forName(charsetName))
                    .withTitle(title)
                    .withFontName(fontName)
                    .build();
        }
    }

    @Benchmark
    public void getFooter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        byte[] footer = state.layout.getFooter();
        blackhole.consume(footer);
        blackhole.consume(footer.length);
    }
}