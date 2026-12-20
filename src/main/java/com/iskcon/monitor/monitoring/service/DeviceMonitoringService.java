package com.iskcon.monitor.monitoring.service;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import com.iskcon.monitor.monitoring.dto.DeviceCheckResponse;
import com.iskcon.monitor.device.entity.Device;
import com.iskcon.monitor.device.repository.DeviceRepository;
import com.iskcon.monitor.monitoring.PingChecker;
import com.iskcon.monitor.monitoring.PingResult;
import com.iskcon.monitor.monitoring.entity.DeviceCheck;
import com.iskcon.monitor.monitoring.repository.DeviceCheckRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeviceMonitoringService {

    private final DeviceRepository deviceRepository;
    private final DeviceCheckRepository deviceCheckRepository;
    private final PingChecker pingChecker;

    public DeviceMonitoringService(
            DeviceRepository deviceRepository,
            DeviceCheckRepository deviceCheckRepository,
            PingChecker pingChecker
    ) {
        this.deviceRepository = deviceRepository;
        this.deviceCheckRepository = deviceCheckRepository;
        this.pingChecker = pingChecker;
    }

    @Transactional
    public DeviceCheck checkDevice(Long deviceId) {

        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Device not found with ID: " + deviceId
                        )
                );

        PingResult result = pingChecker.check(device.getIpAddress());

        DeviceCheck deviceCheck = new DeviceCheck(
                device,
                result.reachable(),
                result.responseTimeMs(),
                result.reachable() ? null : "Device unreachable"
        );

        return deviceCheckRepository.save(deviceCheck);
    }

    @Transactional(readOnly = true)
    public List<DeviceCheckResponse> getDeviceHistory(Long deviceId) {

        if (!deviceRepository.existsById(deviceId)) {
            throw new IllegalArgumentException(
                    "Device not found with ID: " + deviceId
            );
        }

        return deviceCheckRepository
                .findByDeviceIdOrderByCheckedAtDesc(
                        deviceId,
                        PageRequest.of(0, 50)
                )
                .stream()
                .map(check -> new DeviceCheckResponse(
                        check.getId(),
                        check.getDevice().getId(),
                        check.getCheckedAt(),
                        check.isReachable(),
                        check.getResponseTimeMs(),
                        check.getErrorMessage()
                ))
                .toList();
    }
}