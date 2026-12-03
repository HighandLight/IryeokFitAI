package com.parkjunhyung.IryeokFitAi.global.monitoring;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.boot.web.embedded.tomcat.TomcatWebServer;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import static net.logstash.logback.argument.StructuredArguments.kv;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResourceMetricsLogger {
    private final DataSource dataSource;

    // 요청 스레드 풀. 커넥션을 AI 호출 중 반납한 뒤(③)에는 이쪽이 먼저 고갈되므로 함께 기록한다.
    // Tomcat 10.1의 ThreadPoolExecutor(org.apache.tomcat.util.threads)는 JDK 것과 별개 타입이라 둘 다 받는다.
    private volatile org.apache.tomcat.util.threads.ThreadPoolExecutor tomcatThreadPool;
    private volatile ThreadPoolExecutor tomcatExecutor;

    @EventListener
    public void captureTomcatExecutor(WebServerInitializedEvent event) {
        if (!(event.getWebServer() instanceof TomcatWebServer tomcat)) return;
        Executor executor = tomcat.getTomcat().getConnector().getProtocolHandler().getExecutor();
        if (executor instanceof org.apache.tomcat.util.threads.ThreadPoolExecutor tc) {
            tomcatThreadPool = tc;
        } else if (executor instanceof ThreadPoolExecutor jdk) {
            tomcatExecutor = jdk;
        }
    }

    @Scheduled(fixedRateString = "${monitoring.resource-metrics.interval-ms:30000}")
    public void logConnectionPoolMetrics() throws SQLException {
        HikariDataSource hikariDataSource = dataSource.unwrap(HikariDataSource.class);
        HikariPoolMXBean pool = hikariDataSource.getHikariPoolMXBean();
        if (pool == null) return;

        int[] threads = tomcatThreads();
        log.info(
                "HikariCP resource metrics: {}, {}, {}, {}, {}, {}, {}, {}",
                kv("metricType", "resource"),
                kv("hikariActive", pool.getActiveConnections()), // 사용중 Connection 수
                kv("hikariIdle", pool.getIdleConnections()), // Pool 대기중 Connection 수
                kv("hikariPending", pool.getThreadsAwaitingConnection()), // Connection 획득 대기중 Thread 수
                kv("hikariTotal", pool.getTotalConnections()), // 전체 Connection 수
                kv("tomcatBusy", threads[0]), // 요청 처리 중인 스레드 수 (최대 max-threads)
                kv("tomcatPoolSize", threads[1]), // 현재 생성된 요청 스레드 수
                kv("tomcatQueued", threads[2]) // 스레드를 못 받고 큐에서 기다리는 요청 수
        );
    }

    // {busy, poolSize, queued}, 웹 서버가 없으면(테스트 등) -1
    private int[] tomcatThreads() {
        org.apache.tomcat.util.threads.ThreadPoolExecutor tc = tomcatThreadPool;
        if (tc != null) return new int[]{tc.getActiveCount(), tc.getPoolSize(), tc.getQueue().size()};
        ThreadPoolExecutor jdk = tomcatExecutor;
        if (jdk != null) return new int[]{jdk.getActiveCount(), jdk.getPoolSize(), jdk.getQueue().size()};
        return new int[]{-1, -1, -1};
    }
}
