package com.iskcon.monitor.device.dto;

import com.iskcon.monitor.device.entity.DeviceType;
import java.time.LocalDateTime;

public record DeviceResponse(
        Long id,
        String name,
        String ipAddress,
        DeviceType deviceType,
        String location,
        boolean monitoringEnabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Integer checkIntervalSeconds
) {
}