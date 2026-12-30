package com.example.catalog_performance_lab.infraestructure.monitoring;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.zaxxer.hikari.HikariDataSource;

@Component
public class ThreadDumpMonitor {

    private static final Logger log = LoggerFactory.getLogger(ThreadDumpMonitor.class);
    private final HikariDataSource dataSource;
    private Instant lastDump = Instant.EPOCH;

    public ThreadDumpMonitor(HikariDataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Scheduled(fixedDelay = 5000)
    public void check() {
        var pool = dataSource.getHikariPoolMXBean();
        if (pool == null)
            return;

        int waiting = pool.getThreadsAwaitingConnection();
        boolean recentDump = Instant.now().isBefore(lastDump.plusSeconds(60));
        if (waiting < 20 || recentDump)
            return;

        lastDump = Instant.now();
        var dump = new StringBuilder("Threads waiting connection: " + waiting + "\n");

        for (ThreadInfo thread : ManagementFactory.getThreadMXBean().dumpAllThreads(false, false)) {
            dump.append('\n').append(thread.getThreadName())
                    .append(' ').append(thread.getThreadState()).append('\n');
            for (StackTraceElement line : thread.getStackTrace()) {
                dump.append("    at ").append(line).append('\n');
            }
        }
        log.warn(dump.toString());
    }

}
