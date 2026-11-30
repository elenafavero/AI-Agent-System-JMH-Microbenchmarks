package org.apache.logging.log4j.core.filter;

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
public class MarkerFilterFilter_WithLogevent {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"16", "256"})
        public int messageSize;

        @Param({"Parent", "Child"})
        public String configuredMarkerName;

        @Param({"GrandChild", "Sibling"})
        public String eventMarkerName;

        public org.apache.logging.log4j.core.filter.MarkerFilter filter;
        public org.apache.logging.log4j.core.LogEvent event;
        public String messageText;

        @Setup
        public void setup() {
            org.apache.logging.log4j.Marker parent = org.apache.logging.log4j.MarkerManager.getMarker("Parent");
            org.apache.logging.log4j.Marker child = org.apache.logging.log4j.MarkerManager.getMarker("Child").setParents(parent);
            org.apache.logging.log4j.Marker grandChild = org.apache.logging.log4j.MarkerManager.getMarker("GrandChild").setParents(child);
            org.apache.logging.log4j.Marker sibling = org.apache.logging.log4j.MarkerManager.getMarker("Sibling").setParents(parent);

            org.apache.logging.log4j.Marker selectedMarker;
            if ("GrandChild".equals(eventMarkerName)) {
                selectedMarker = grandChild;
            } else {
                selectedMarker = sibling;
            }

            StringBuilder builder = new StringBuilder();
            while (builder.length() < messageSize) {
                builder.append(configuredMarkerName).append('-').append(eventMarkerName).append('-');
            }
            messageText = builder.substring(0, messageSize);

            filter = org.apache.logging.log4j.core.filter.MarkerFilter.createFilter(
                    configuredMarkerName,
                    org.apache.logging.log4j.core.Filter.Result.NEUTRAL,
                    org.apache.logging.log4j.core.Filter.Result.DENY);
            filter.start();

            event = org.apache.logging.log4j.core.impl.Log4jLogEvent.newBuilder()
                    .setMarker(selectedMarker)
                    .setLevel(org.apache.logging.log4j.Level.DEBUG)
                    .setMessage(new org.apache.logging.log4j.message.SimpleMessage(messageText))
                    .build();
        }
    }

    @Benchmark
    public void filter(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        blackhole.consume(state.messageText);
        blackhole.consume(state.event);
        org.apache.logging.log4j.core.Filter.Result result = state.filter.filter(state.event);
        blackhole.consume(result);
    }
}