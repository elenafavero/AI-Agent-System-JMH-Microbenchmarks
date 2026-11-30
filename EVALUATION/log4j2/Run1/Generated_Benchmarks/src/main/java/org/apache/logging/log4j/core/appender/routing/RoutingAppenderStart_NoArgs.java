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

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 2, timeUnit = TimeUnit.SECONDS)
@Fork(3)
@Threads(1)
public class RoutingAppenderStart_NoArgs {

    @State(Scope.Thread)
    public static class BenchmarkState {

        @Param({"10", "100"})
        public int routeCount;

        public String appenderNamePrefix;
        public String routingAppenderNamePrefix;
        public String routesPattern;
        public org.apache.logging.log4j.core.config.NullConfiguration configuration;
        public org.apache.logging.log4j.core.Appender[] appenders;
        public org.apache.logging.log4j.core.appender.routing.Route[] routesArray;
        public org.apache.logging.log4j.core.appender.routing.Routes routes;
        public int invocationSequence;

        @Setup(org.openjdk.jmh.annotations.Level.Trial)
        public void setup() {
            this.appenderNamePrefix = "benchmark-null-appender-";
            this.routingAppenderNamePrefix = "benchmark-routing-appender-";
            this.routesPattern = "$${ctx:routeKey}";
            this.configuration = new org.apache.logging.log4j.core.config.NullConfiguration();
            this.appenders = new org.apache.logging.log4j.core.Appender[this.routeCount];
            this.routesArray = new org.apache.logging.log4j.core.appender.routing.Route[this.routeCount];
            this.invocationSequence = 0;

            for (int i = 0; i < this.routeCount; i++) {
                String appenderName = this.appenderNamePrefix + this.routeCount + "-" + i;
                org.apache.logging.log4j.core.appender.NullAppender appender =
                        org.apache.logging.log4j.core.appender.NullAppender.createAppender(appenderName);
                appender.start();
                this.appenders[i] = appender;
                this.configuration.addAppender(appender);
                this.routesArray[i] = org.apache.logging.log4j.core.appender.routing.Route.createRoute(
                        appenderName,
                        "route-" + i,
                        null);
            }

            this.routes = org.apache.logging.log4j.core.appender.routing.Routes.newBuilder()
                    .withConfiguration(this.configuration)
                    .withPattern(this.routesPattern)
                    .withRoutes(this.routesArray)
                    .build();
        }

        public org.apache.logging.log4j.core.appender.routing.RoutingAppender newRoutingAppender() {
            int sequence = invocationSequence++;
            return org.apache.logging.log4j.core.appender.routing.RoutingAppender.newBuilder()
                    .withName(this.routingAppenderNamePrefix + this.routeCount + "-" + sequence)
                    .withConfiguration(this.configuration)
                    .withRoutes(this.routes)
                    .build();
        }
    }

    @Benchmark
    public void start(BenchmarkState state, org.openjdk.jmh.infra.Blackhole blackhole) {
        org.apache.logging.log4j.core.appender.routing.RoutingAppender appender = state.newRoutingAppender();
        blackhole.consume(appender);
        blackhole.consume(state.configuration);
        blackhole.consume(state.routes);
        blackhole.consume(state.routesArray);
        blackhole.consume(state.appenders);
        appender.start();
        blackhole.consume(appender.isStarted());
    }
}