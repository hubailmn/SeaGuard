package edu.uqu.seaguard.scheduler;
import edu.uqu.seaguard.service.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
@Component @ConditionalOnProperty(name="seaguard.monitor.enabled",havingValue="true",matchIfMissing=true)
public class OverdueMonitor {
    private final MonitoringService monitoring;
    public OverdueMonitor(MonitoringService monitoring){this.monitoring=monitoring;}
    @Scheduled(fixedDelayString="${seaguard.monitor.interval-ms:5000}") public void check(){monitoring.detectOverdue(PermitService.now());}
}
