package com.parkjunhyung.IryeokFitAi.global.monitoring;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.SQLException;

import static net.logstash.logback.argument.StructuredArguments.kv;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResourceMetricsLogger {
    private final DataSource dataSource;

    @Scheduled(fixedRateString = "${monitoring.resource-metrics.interval-ms:30000}")
    public void logConnectionPoolMetrics() throws SQLException {
        HikariDataSource hikariDataSource = dataSource.unwrap(HikariDataSource.class);
        HikariPoolMXBean pool = hikariDataSource.getHikariPoolMXBean();
        if (pool == null) return;

        log.info(
                "HikariCP resource metrics: {}, {}, {}, {}, {}",
                kv("metricType", "resource"),
                kv("hikariActive", pool.getActiveConnections()), // 사용중 Connection 수
                kv("hikariIdle", pool.getIdleConnections()), // Pool 대기중 Connection 수
                kv("hikariPending", pool.getThreadsAwaitingConnection()), // Connection 획득 대기중 Thread 수
                kv("hikariTotal", pool.getTotalConnections()) // 전체 Connection 수
        );
    }
}
