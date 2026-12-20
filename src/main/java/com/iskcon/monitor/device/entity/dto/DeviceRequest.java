package com.iskcon.monitor.device.dto;

import com.iskcon.monitor.device.entity.DeviceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeviceRequest(

        @NotBlank(message = "Device name is required")
        @Size(max = 100, message = "Device name cannot exceed 100 characters")
        String name,

        @NotBlank(message = "IP address is required")
        @Pattern(
                regexp = "^(?:(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$",
                message = "Invalid IPv4 address"
        )
        String ipAddress,

        @NotNull(message = "Device type is required")
        DeviceType deviceType,

        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        boolean monitoringEnabled,

        @Min(value = 30, message = "Check interval must be at least 30 seconds")
        Integer checkIntervalSeconds

) {
}