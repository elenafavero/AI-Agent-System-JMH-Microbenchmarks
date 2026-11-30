package org.apache.logging.log4j.core.appender.routing;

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
public class RoutingAppenderBuild_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"10", "100"})
        public int routeCount;

        public java.lang.String appenderNamePrefix;
        public java.lang.String routeKeyPrefix;
        public org.apache.logging.log4j.core.config.Configuration configuration;
        public org.apache.logging.log4j.core.appender.routing.Route[] routesArray;
        public org.apache.logging.log4j.core.appender.routing.Routes routes;
        public java.lang.String routingPattern;
        public java.lang.String appenderName;

        @Setup
        public void setup() {
            this.appenderNamePrefix = "routingAppender";
            this.routeKeyPrefix = "routeKey";
            this.routingPattern = "$${ctx:key}";
            this.appenderName = this.appenderNamePrefix + this.routeCount;
            this.configuration = new org.apache.logging.log4j.core.config.DefaultConfiguration();
            this.routesArray = new org.apache.logging.log4j.core.appender.routing.Route[this.routeCount];
            for (int i = 0; i < this.routeCount; i++) {
                this.routesArray[i] = org.apache.logging.log4j.core.appender.routing.Route.createRoute(
                        this.appenderNamePrefix + i,
                        this.routeKeyPrefix + i,
                        null);
            }
            this.routes = org.apache.logging.log4j.core.appender.routing.Routes.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern(this.routingPattern)
                    .withRoutes(this.routesArray)
                    .build();
        }
    }

    @Benchmark
    public void build(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.routing.RoutingAppender.Builder<?> builder =
                org.apache.logging.log4j.core.appender.routing.RoutingAppender.newBuilder();
        blackhole.consume(builder);

        builder.setName(state.appenderName);
        blackhole.consume(state.appenderName);

        builder.setConfiguration(state.configuration);
        blackhole.consume(state.configuration);

        builder.withRoutes(state.routes);
        blackhole.consume(state.routes);

        blackhole.consume(state.routesArray);
        blackhole.consume(state.routingPattern);

        org.apache.logging.log4j.core.appender.routing.RoutingAppender routingAppender = builder.build();
        blackhole.consume(routingAppender);
    }
}