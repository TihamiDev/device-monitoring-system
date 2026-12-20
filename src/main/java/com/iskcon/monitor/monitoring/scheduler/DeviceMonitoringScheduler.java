
package com.iskcon.monitor.monitoring.scheduler;

import com.iskcon.monitor.device.entity.Device;
import com.iskcon.monitor.monitoring.repository.DeviceCheckRepository;
import com.iskcon.monitor.monitoring.service.DeviceMonitoringService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Component
public class DeviceMonitoringScheduler {
    private static final Logger log =
            LoggerFactory.getLogger(DeviceMonitoringScheduler.class);
    private final DeviceCheckRepository deviceCheckRepository;
    private final DeviceMonitoringService monitoringService;

    public DeviceMonitoringScheduler(
            DeviceCheckRepository deviceCheckRepository,
            DeviceMonitoringService monitoringService) {
        this.deviceCheckRepository = deviceCheckRepository;
        this.monitoringService = monitoringService;
    }

    @Scheduled(fixedDelay = 10000)
    public void checkDueDevices() {

        List<Device> dueDevices =
                deviceCheckRepository.findDevicesDueForCheck();

        log.info("Found {} devices due for monitoring", dueDevices.size());

        for (Device device : dueDevices) {
            log.info("Checking device: {} ({})",
                    device.getName(), device.getIpAddress());

            monitoringService.checkDevice(device.getId());
        }
    }
}
