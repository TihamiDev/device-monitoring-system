package com.iskcon.monitor.monitoring.controller;

import com.iskcon.monitor.monitoring.dto.DeviceCheckResponse;
import com.iskcon.monitor.monitoring.entity.DeviceCheck;
import com.iskcon.monitor.monitoring.service.DeviceMonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final DeviceMonitoringService monitoringService;

    public MonitoringController(DeviceMonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @PostMapping("/devices/{deviceId}/check")
    public ResponseEntity<CheckResponse> checkDevice(
            @PathVariable Long deviceId
    ) {
        DeviceCheck result = monitoringService.checkDevice(deviceId);

        CheckResponse response = new CheckResponse(
                result.getId(),
                deviceId,
                result.isReachable(),
                result.getResponseTimeMs(),
                result.getCheckedAt()
        );

        return ResponseEntity.ok(response);
    }

    public record CheckResponse(
            Long checkId,
            Long deviceId,
            boolean reachable,
            Long responseTimeMs,
            LocalDateTime checkedAt
    ) {}

    @GetMapping("/devices/{deviceId}/history")
    public ResponseEntity<List<DeviceCheckResponse>> getDeviceHistory(
            @PathVariable Long deviceId) {

        return ResponseEntity.ok(
                monitoringService.getDeviceHistory(deviceId)
        );
    }
}